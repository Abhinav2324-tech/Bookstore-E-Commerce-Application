package com.bridgelabz.bookstore.controller;

import com.bridgelabz.bookstore.dto.CustomerPayloads.AddressRequest;
import com.bridgelabz.bookstore.dto.CustomerPayloads.UpdateDetailsRequest;
import com.bridgelabz.bookstore.dto.UserPayloads.UserResponse;
import com.bridgelabz.bookstore.service.CustomerService;
import com.bridgelabz.bookstore.service.CustomerService.AddressView;
import com.bridgelabz.bookstore.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes authenticated customer contact and saved delivery address operations.
 * Account ownership always comes from the validated JWT subject.
 * Address endpoints support editing, selecting a default, and safe removal.
 * Other customer records cannot be read or changed through supplied IDs.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final UserService users;
    private final CustomerService customers;

    public CustomerController(UserService users, CustomerService customers) {
        this.users = users;
        this.customers = customers;
    }

    @GetMapping("/details")
    public UserResponse details(@AuthenticationPrincipal Jwt jwt) {
        // Profile data is scoped to the signed-in customer, not a request parameter.
        return users.profile(userId(jwt));
    }

    @PutMapping("/details")
    public UserResponse updateDetails(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody UpdateDetailsRequest request) {
        // Save contact and delivery preferences only for the token owner.
        return users.updateCustomerDetails(userId(jwt), request.name(), request.phoneNumber(),
                request.deliveryPreference());
    }

    @GetMapping("/addresses")
    public List<AddressView> addresses(@AuthenticationPrincipal Jwt jwt) {
        // The service scopes every returned destination to this customer's ID.
        return customers.addresses(userId(jwt));
    }

    @PostMapping("/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    public AddressView addAddress(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddressRequest request) {
        // The first saved address becomes the default unless the caller selects another.
        return customers.addAddress(userId(jwt), request);
    }

    @PutMapping("/addresses/{id}")
    public AddressView updateAddress(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                     @Valid @RequestBody AddressRequest request) {
        // Updating an address cannot transfer it to a different customer.
        return customers.updateAddress(userId(jwt), id, request);
    }

    @PutMapping("/addresses/{id}/default")
    public AddressView makeDefault(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        // Default selection is atomic with clearing the customer's previous default.
        return customers.makeDefault(userId(jwt), id);
    }

    @DeleteMapping("/addresses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAddress(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        // If the default is removed, the service promotes the next saved destination.
        customers.removeAddress(userId(jwt), id);
    }

    private static long userId(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}
