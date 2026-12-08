package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.dto.CustomerPayloads.AddressRequest;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.model.CustomerAddress;
import com.bridgelabz.bookstore.repository.CustomerAddressRepository;
import com.bridgelabz.bookstore.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Manages a customer's contact details and saved delivery destinations.
 * Every address query is scoped to the authenticated account ID.
 * A customer row lock serializes changes that choose or replace the default address.
 * Removing a default address promotes the next saved address when one remains.
 */
@Service
public class CustomerService {
    private final UserRepository users;
    private final CustomerAddressRepository addresses;

    public CustomerService(UserRepository users, CustomerAddressRepository addresses) {
        this.users = users;
        this.addresses = addresses;
    }

    @Transactional(readOnly = true)
    public List<AddressView> addresses(long userId) {
        requireAccount(userId);
        // Return only this account's saved destinations in stable insertion order.
        return addresses.findAllByUser_IdOrderByIdAsc(userId).stream().map(AddressView::from).toList();
    }

    @Transactional
    public AddressView addAddress(long userId, AddressRequest request) {
        BookstoreUser user = lockAccount(userId);
        boolean makeDefault = Boolean.TRUE.equals(request.isDefault()) || addresses.countByUser_Id(userId) == 0;
        if (makeDefault) {
            // The first saved destination becomes the checkout default automatically.
            addresses.clearDefault(userId);
        }
        CustomerAddress address = new CustomerAddress(user, clean(request.label()), clean(request.recipientName()),
                clean(request.phoneNumber()), clean(request.addressLine1()), cleanOptional(request.addressLine2()),
                clean(request.city()), clean(request.stateOrRegion()), clean(request.postalCode()),
                clean(request.country()), cleanOptional(request.deliveryInstructions()), makeDefault);
        return AddressView.from(addresses.save(address));
    }

    @Transactional
    public AddressView updateAddress(long userId, long addressId, AddressRequest request) {
        lockAccount(userId);
        CustomerAddress address = requireAddress(userId, addressId);
        boolean makeDefault = Boolean.TRUE.equals(request.isDefault());
        if (makeDefault) {
            addresses.clearDefault(userId);
        }
        address.update(clean(request.label()), clean(request.recipientName()), clean(request.phoneNumber()),
                clean(request.addressLine1()), cleanOptional(request.addressLine2()), clean(request.city()),
                clean(request.stateOrRegion()), clean(request.postalCode()), clean(request.country()),
                cleanOptional(request.deliveryInstructions()));
        // A false or omitted flag cannot leave the customer without any default address.
        if (makeDefault) {
            address.markDefault(true);
        }
        return AddressView.from(addresses.save(address));
    }

    @Transactional
    public AddressView makeDefault(long userId, long addressId) {
        lockAccount(userId);
        CustomerAddress address = requireAddress(userId, addressId);
        // Clear existing defaults and select the requested address as one database transaction.
        addresses.clearDefault(userId);
        address.markDefault(true);
        return AddressView.from(addresses.save(address));
    }

    @Transactional
    public void removeAddress(long userId, long addressId) {
        lockAccount(userId);
        CustomerAddress address = requireAddress(userId, addressId);
        boolean wasDefault = address.isDefault();
        addresses.delete(address);
        addresses.flush();
        if (wasDefault) {
            // Keep a usable default whenever another destination remains saved.
            addresses.findFirstByUser_IdOrderByIdAsc(userId).ifPresent(next -> {
                next.markDefault(true);
                addresses.save(next);
            });
        }
    }

    private BookstoreUser lockAccount(long userId) {
        // Serialize default selection for one customer while allowing unrelated accounts to proceed.
        return users.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is unavailable."));
    }

    private void requireAccount(long userId) {
        // A deleted account cannot use a still-valid token to enumerate saved addresses.
        if (!users.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is unavailable.");
        }
    }

    private CustomerAddress requireAddress(long userId, long addressId) {
        // Treat another customer's address the same as a missing address.
        return addresses.findByIdAndUser_Id(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found."));
    }

    private static String clean(String value) {
        return value.strip();
    }

    private static String cleanOptional(String value) {
        // Persist blank optional values consistently as null.
        return value == null || value.isBlank() ? null : value.strip();
    }

    public record AddressView(long id, String label, String recipientName, String phoneNumber,
                              String addressLine1, String addressLine2, String city, String stateOrRegion,
                              String postalCode, String country, String deliveryInstructions, boolean isDefault) {
        public static AddressView from(CustomerAddress address) {
            return new AddressView(address.getId(), address.getLabel(), address.getRecipientName(),
                    address.getPhoneNumber(), address.getAddressLine1(), address.getAddressLine2(),
                    address.getCity(), address.getStateOrRegion(), address.getPostalCode(), address.getCountry(),
                    address.getDeliveryInstructions(), address.isDefault());
        }
    }
}
