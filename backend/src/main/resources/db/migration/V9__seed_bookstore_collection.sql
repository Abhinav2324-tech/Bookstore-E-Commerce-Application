-- Add the original bookstore demo collection with cover, back and preview art.

-- Resolve category IDs by name so existing local and shared databases can migrate.

-- Preserve the original Ink and Tide record by matching its seeded demo ISBN.

-- Keep existing inventory values and editorial edits when a record is already present.

INSERT INTO categories (name)
SELECT 'Fiction' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Fiction');

INSERT INTO categories (name)
SELECT 'Mystery' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Mystery');

INSERT INTO categories (name)
SELECT 'Science & Nature' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Science & Nature');

INSERT INTO categories (name)
SELECT 'Food & Living' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Food & Living');

INSERT INTO categories (name)
SELECT 'History' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'History');

INSERT INTO categories (name)
SELECT 'Design & Ideas' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Design & Ideas');

INSERT INTO categories (name)
SELECT 'Adventure' WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Adventure');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Ink and Tide', 'Mira Sen', '9780000000002', 549.00, 10, id, '/book-art/ink-and-tide/front.webp',
       'An archivist returns to her coastal hometown to
catalogue letters recovered from a lighthouse
sealed after a winter storm.

The envelopes are dated a week apart, yet each
describes the same morning and names the same
missing keeper.

A retired boatbuilder helps her trace the
letters through tide charts, engine logs, and
the memories of families still living near the
harbor.

As a spring tide approaches, the town must
decide which parts of its shared past belong in
the public archive. The book lingers on the
traces water leaves behind and the care involved
in preserving a memory someone else would prefer
to forget.', '/book-art/ink-and-tide/back.webp', '/book-art/ink-and-tide/preview.webp'
FROM categories WHERE name = 'Fiction' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = '9780000000002');

UPDATE books SET image_url = COALESCE(image_url, '/book-art/ink-and-tide/front.webp'),
    description = COALESCE(description, 'An archivist returns to her coastal hometown to
catalogue letters recovered from a lighthouse
sealed after a winter storm.

The envelopes are dated a week apart, yet each
describes the same morning and names the same
missing keeper.

A retired boatbuilder helps her trace the
letters through tide charts, engine logs, and
the memories of families still living near the
harbor.

As a spring tide approaches, the town must
decide which parts of its shared past belong in
the public archive. The book lingers on the
traces water leaves behind and the care involved
in preserving a memory someone else would prefer
to forget.'),
    back_image_url = COALESCE(back_image_url, '/book-art/ink-and-tide/back.webp'), preview_image_url = COALESCE(preview_image_url, '/book-art/ink-and-tide/preview.webp')
WHERE isbn = '9780000000002';

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Orchard of Borrowed Names', 'Ria Menon', 'DEMO-0002', 382.00, 15, id, '/book-art/the-orchard-of-borrowed-names/front.webp',
       'A translator inherits an orchard where every
tree carries a handwritten name instead of a
botanical label.

Her cousin wants to sell the land, while a
retired postmaster insists the labels document
people erased from the village register.

During the harvest they discover that the trees
preserve routes taken by families who left
during a drought.

The translator has one season to find the people
behind the names and decide whether inheritance
means keeping the orchard intact. The siblings''
negotiations over water rights and the village''s
handwritten labels give their search a tangible
sense of place.', '/book-art/the-orchard-of-borrowed-names/back.webp', '/book-art/the-orchard-of-borrowed-names/preview.webp'
FROM categories WHERE name = 'Fiction' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0002');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'A Window Facing West', 'Ishan Rao', 'DEMO-0003', 435.00, 22, id, '/book-art/a-window-facing-west/front.webp',
       'A night-shift baker begins exchanging paper
notes with a neighbor whose kitchen window
aligns with his own.

The notes start as recipes and become an
unofficial account of an apartment block
preparing for demolition.

When an engineering survey contradicts the
notice on the lobby wall, the neighbors
compare the promises made to each
household.

Their small collaboration changes what both
of them are willing to call home. The
alternating notes capture the intimacy of
two people who recognize each other''s
habits before they ever meet in person.', '/book-art/a-window-facing-west/back.webp', '/book-art/a-window-facing-west/preview.webp'
FROM categories WHERE name = 'Fiction' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0003');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Last Table on Larch Street', 'Nila Desai', 'DEMO-0004', 488.00, 29, id, '/book-art/the-last-table-on-larch-street/front.webp',
       'A small city cafe is due to close when its
owner loses the lease.

The regulars arrange one final dinner and
bring an object connected to a meal they
remember sharing there.

A student records their stories while the
cook uses the remaining ingredients to make
dishes from the cafe''s earliest menu.

Over the course of the evening private
memories reveal the ways a public place
quietly cared for its neighborhood. The
dinner unfolds alongside the familiar
rhythms of service as different guests
discover the work that made them feel like
regulars.', '/book-art/the-last-table-on-larch-street/back.webp', '/book-art/the-last-table-on-larch-street/preview.webp'
FROM categories WHERE name = 'Fiction' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0004');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'What the Rain Left Behind', 'Devika Shah', 'DEMO-0005', 541.00, 9, id, '/book-art/what-the-rain-left-behind/front.webp',
       'Two sisters return to a flood-damaged
family house to decide what can still be
salvaged.

Inside a warped cabinet they find six
versions of a letter their father never
sent.

Each drives a different account of the
family southward to a town they were taught
to avoid.

As workers dry the house room by room, the
sisters confront the price of repeating a
story simply because it is familiar. The
novel uses the physical work of sorting
damaged possessions to show why remembering
a family in full takes patience.', '/book-art/what-the-rain-left-behind/back.webp', '/book-art/what-the-rain-left-behind/preview.webp'
FROM categories WHERE name = 'Fiction' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0005');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Common Room', 'Aarav Kale', 'DEMO-0006', 594.00, 16, id, '/book-art/the-common-room/front.webp',
       'Seven tenants share an unused room in a housing
cooperative and disagree over who should hold
the only key.

A new tenant starts documenting the
disagreements as notes beside a building
timetable.

Weeks of improvised arrangements reveal that
residents with jobs at night have been excluded
from decisions made at dinner.

The experiment invites everyone to decide how
much of their daily lives they are willing to
make visible to each other. The meetings are
funny, uneasy, and recognizably small,
particularly when seemingly harmless habits turn
into unwritten rules.', '/book-art/the-common-room/back.webp', '/book-art/the-common-room/preview.webp'
FROM categories WHERE name = 'Fiction' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0006');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Boatmaker''s Daughter', 'Leena Paul', 'DEMO-0007', 647.00, 23, id, '/book-art/the-boatmakers-daughter/front.webp',
       'An apprentice boatmaker discovers that
her mother''s workshop will be auctioned
before she can finish her first
commission.

She borrows a slipway and works after
hours alongside a mechanic whose own
apprenticeship ended early.

The customer keeps changing the design
for a journey nobody is willing to
explain.

Completing the boat means distinguishing
the lessons she wants to inherit from the
mistakes she is free to leave behind.
Scenes in the workshop show the precision
and patience of the trade while giving
the launch a quiet urgency.', '/book-art/the-boatmakers-daughter/back.webp', '/book-art/the-boatmakers-daughter/preview.webp'
FROM categories WHERE name = 'Fiction' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0007');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Room for Monday', 'Rohan Das', 'DEMO-0008', 700.00, 30, id, '/book-art/room-for-monday/front.webp',
       'A substitute teacher spends every Monday in a
different classroom while applying for a
permanent post.

A set of student notebooks follows him between
schools because the children are swapping their
own short stories.

He learns to read the clues in what the
children leave unfinished and discovers a
friendship the school district accidentally
interrupted.

His last placement forces him to choose between
a predictable routine and the responsibility he
has stumbled into. Handwritten drafts and
classroom exchanges give the children room to
shape the story through choices of their own.', '/book-art/room-for-monday/back.webp', '/book-art/room-for-monday/preview.webp'
FROM categories WHERE name = 'Fiction' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0008');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Unsigned Manifest', 'Asha Nair', 'DEMO-0009', 753.00, 10, id, '/book-art/the-unsigned-manifest/front.webp',
       'A shipping clerk finds an extra crate listed
on a port manifest that has already been
closed for the night.

The only signature on the amended sheet
belongs to a colleague who has been away for
months.

With the morning transfer approaching, she
follows the crate through a chain of missing
inventory tags and contradictory receipts.

The evidence suggests that the paperwork is
concealing a second cargo whose value depends
on remaining unnamed. The night clerk''s narrow
window for identifying the shipment gives
everyday port routines a steady sense of
tension.', '/book-art/the-unsigned-manifest/back.webp', '/book-art/the-unsigned-manifest/preview.webp'
FROM categories WHERE name = 'Mystery' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0009');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Clock in Room Eleven', 'Kabir Mehta', 'DEMO-0010', 806.00, 17, id, '/book-art/the-clock-in-room-eleven/front.webp',
       'A restoration crew finds a hotel clock that
stopped on three different dates according to
three surviving photographs.

The building''s former porter thinks the dial was
replaced to disguise a gap in the night
register.

A volunteer researcher checks room keys and
local headlines before asking the remaining
guests what they heard.

The truth hinges on why someone preferred a
public dispute about time to a private question
about a room. The restoration work provides the
physical clues as the novel asks who had enough
access to keep an earlier version of the clock
hidden.', '/book-art/the-clock-in-room-eleven/back.webp', '/book-art/the-clock-in-room-eleven/preview.webp'
FROM categories WHERE name = 'Mystery' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0010');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Rookery Map', 'Neel Thomas', 'DEMO-0011', 332.00, 24, id, '/book-art/the-rookery-map/front.webp',
       'A wildlife surveyor buys a used map with a row
of tiny crosses outside the boundary of a
protected wetland.

An old school record ties the points to a nature
club that stopped holding meetings without an
explanation.

She compares flood levels and photographs with a
caretaker who remembers the markings appearing
one by one.

The case comes down to whether the crosses
record something buried or something the
children were asked to keep safe. Observations
made in a changing landscape help the
investigator distinguish an unlikely coincidence
from a recurring pattern.', '/book-art/the-rookery-map/back.webp', '/book-art/the-rookery-map/preview.webp'
FROM categories WHERE name = 'Mystery' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0011');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'A Parcel for Nobody', 'Anika Gill', 'DEMO-0012', 385.00, 31, id, '/book-art/a-parcel-for-nobody/front.webp',
       'A delivery cyclist is asked to return a
parcel addressed to a demolished shop.

Two people arrive claiming it, and both
can describe the contents without knowing
what name appears on the label.

Tracing a handwritten route through the
old market brings the cyclist into a
dispute over an unclaimed workshop.

The package matters less for what it
holds than for what its arrival proves
about the day the shop closed. The plot
turns on the informal ways neighborhood
shopkeepers remember deliveries long
after their printed receipts have
disappeared.', '/book-art/a-parcel-for-nobody/back.webp', '/book-art/a-parcel-for-nobody/preview.webp'
FROM categories WHERE name = 'Mystery' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0012');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Fourth Bell', 'Sid Roy', 'DEMO-0013', 438.00, 11, id, '/book-art/the-fourth-bell/front.webp',
       'A tram enthusiast records a fourth bell at a
crossing whose warning system is supposed to
ring exactly three times.

The recording also catches a name familiar from
a lawsuit the transit authority settled years
earlier.

He works with a maintenance apprentice to trace
a disconnected loop hidden inside a newer
installation.

Interpreting the extra signal reveals how
someone has used the crowded station to pass
information in plain sight. The sound recording
anchors the clues and leaves the reader with a
sharp picture of a station everyone visits and
few people listen to.', '/book-art/the-fourth-bell/back.webp', '/book-art/the-fourth-bell/preview.webp'
FROM categories WHERE name = 'Mystery' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0013');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Unlit Platform', 'Tara John', 'DEMO-0014', 491.00, 18, id, '/book-art/the-unlit-platform/front.webp',
       'The attendant at a rural station finds a
reserved seat ticket for a service cancelled a
decade ago.

A group of former passengers insists that a
train stopped that night despite the closure
notice.

The attendant compares maintenance reports with
ticket serial numbers and a series of
photographs taken from a nearby footbridge.

The railway''s most ordinary records point to a
decision someone hoped nobody would ever have
reason to question. Fading schedules and
fragments of testimony provide just enough
evidence to see why the cancelled service
mattered to the passengers.', '/book-art/the-unlit-platform/back.webp', '/book-art/the-unlit-platform/preview.webp'
FROM categories WHERE name = 'Mystery' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0014');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Empty Gallery', 'Veer Sethi', 'DEMO-0015', 544.00, 25, id, '/book-art/the-empty-gallery/front.webp',
       'A community gallery opens after a
renovation and discovers one of its
paintings has been replaced by a near-
perfect copy.

The copy shows an extra window in a
building that once stood across the street.

An installer follows clues in delivery
labels and frames to identify who had
access to the gallery during its closure.

The picture leads back to a dispute over
the artist''s model rather than to the
expected market for stolen art. The
investigation asks how an apparently minor
detail can retain evidence of a place long
after the surrounding streets have changed.', '/book-art/the-empty-gallery/back.webp', '/book-art/the-empty-gallery/preview.webp'
FROM categories WHERE name = 'Mystery' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0015');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'A Record of Snow', 'Meera Ghosh', 'DEMO-0016', 597.00, 32, id, '/book-art/a-record-of-snow/front.webp',
       'A records technician digitizing mountain weather
logs finds the same snow measurement entered for
thirteen consecutive days.

The observer''s photographs show uneven ground
conditions, but the dates on their prints have
been cut off.

The technician visits the abandoned observation
hut and interviews the neighbors who supplied
fuel through the winter.

The decision to flatten the weather record turns
out to have kept a larger event out of the
town''s official memory. Weather reports and
modest acts of assistance give this
investigation its pace as the technician pieces
together a winter no one recorded clearly.', '/book-art/a-record-of-snow/back.webp', '/book-art/a-record-of-snow/preview.webp'
FROM categories WHERE name = 'Mystery' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0016');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Atlas of Quiet Planets', 'Sana Bose', 'DEMO-0017', 650.00, 12, id, '/book-art/atlas-of-quiet-planets/front.webp',
       'This illustrated field guide explains how
astronomers study planets that are too dim to
photograph directly.

It follows signals including a wobbling star,
patterns in a transit, and differences between
the colors of filtered starlight.

Analogies based on shadows and vibrating strings
help readers see where an observation ends and
an inference begins.

A closing chapter examines why a promising
signal sometimes disappears when another
telescope looks for it. An accessible
introduction to uncertainty runs through the
examples, including how astronomers decide
whether an unexpected pattern deserves another
year of observations.', '/book-art/atlas-of-quiet-planets/back.webp', '/book-art/atlas-of-quiet-planets/preview.webp'
FROM categories WHERE name = 'Science & Nature' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0017');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Forest Between Seasons', 'Kiran Kulkarni', 'DEMO-0018', 703.00, 19, id, '/book-art/the-forest-between-seasons/front.webp',
       'A field naturalist revisits the same woodland
path every week for a year.

The observations follow leaf litter, fungi,
insects, and birds as the canopy gradually
changes how light reaches the ground.

Simple activities show how to take repeatable
notes without collecting specimens or
disturbing vulnerable habitats.

The resulting book makes a close study of
seasonal timing and the surprises that emerge
when familiar places receive repeated
attention. Sidebars compare the sequence of
familiar seasonal events and suggest what
differences a second year of notes might help
explain.', '/book-art/the-forest-between-seasons/back.webp', '/book-art/the-forest-between-seasons/preview.webp'
FROM categories WHERE name = 'Science & Nature' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0018');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Memory of Rivers', 'Veda Raman', 'DEMO-0019', 756.00, 26, id, '/book-art/the-memory-of-rivers/front.webp',
       'A geomorphologist explains how slow changes
and sudden floods shape the routes taken by
rivers.

The chapters follow a watershed from headwater
seepage through eroding banks and into an
estuary.

Field diagrams clarify why a straightened
channel can shift flood risk downstream and
why older maps still matter.

Concluding exercises invite readers to
recognize terraces, culverts, and former
meanders on walks near their own homes.
Readers can follow the movement of water from
their own street and recognize how structures
built far upstream change its path.', '/book-art/the-memory-of-rivers/back.webp', '/book-art/the-memory-of-rivers/preview.webp'
FROM categories WHERE name = 'Science & Nature' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0019');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Flight Before Dawn', 'Omar Khan', 'DEMO-0020', 809.00, 33, id, '/book-art/flight-before-dawn/front.webp',
       'A group of birdwatchers gathers before sunrise
to identify migrants from calls heard over a
sleeping city.

The opening chapters explain what makes some
birds travel by night and how weather changes
their route.

Later chapters follow careful attempts to
separate bird calls from insect noise using
ordinary recording equipment.

The book closes with tips for joining a local
count and a discussion of where observations can
make conservation more effective. The quiet
intervals between calls reveal as much about
observation as the excitement of identifying a
difficult recording in a noisy place.', '/book-art/flight-before-dawn/back.webp', '/book-art/flight-before-dawn/preview.webp'
FROM categories WHERE name = 'Science & Nature' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0020');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'A Manual of Small Weather', 'Diya Suresh', 'DEMO-0021', 335.00, 13, id, '/book-art/a-manual-of-small-weather/front.webp',
       'This practical introduction brings weather
science down to the size of a balcony,
schoolyard, or bus stop.

Readers compare shade, reflected heat, wind
corridors, and mist as influences on the
conditions of a single street.

Photographs and simple observations make it
possible to test weather assumptions without a
laboratory.

The later chapters connect neighborhood
measurements to decisions about tree cover and
where cities put their shelters. A series of
ordinary temperature and shadow comparisons
helps explain why nearby blocks can feel
different on the same afternoon.', '/book-art/a-manual-of-small-weather/back.webp', '/book-art/a-manual-of-small-weather/preview.webp'
FROM categories WHERE name = 'Science & Nature' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0021');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Signals from the Soil', 'Ayush Pillai', 'DEMO-0022', 388.00, 20, id, '/book-art/signals-from-the-soil/front.webp',
       'A soil researcher examines what healthy ground
can reveal through its texture, color, and
ability to hold water.

The book compares a compost bed, an old farm
track, and a roadside verge using
straightforward observation methods.

In each setting it traces how organisms and the
seasons influence what happens beneath the
surface.

A final section offers sample field notes for
revisiting the same piece of ground over several
months. The comparisons also explain how changes
in foot traffic and the amount of plant cover
can affect soil observations made only metres
apart.', '/book-art/signals-from-the-soil/back.webp', '/book-art/signals-from-the-soil/preview.webp'
FROM categories WHERE name = 'Science & Nature' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0022');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'When the Reef Goes Quiet', 'Ira George', 'DEMO-0023', 441.00, 27, id, '/book-art/when-the-reef-goes-quiet/front.webp',
       'A marine researcher listens to coral reefs at
different stages of recovery after a
heatwave.

The chapters explain how snapping shrimp,
fish, boats, and wind become distinguishable
parts of an underwater recording.

Examples explore what sound can reveal about
a site and where divers and temperature
records are still essential.

The account follows a community monitoring
team building enough evidence to compare a
damaged reef with nearby protected areas. The
field notes acknowledge the limits of a
single recording while showing how careful
timing permits long-term comparison.', '/book-art/when-the-reef-goes-quiet/back.webp', '/book-art/when-the-reef-goes-quiet/preview.webp'
FROM categories WHERE name = 'Science & Nature' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0023');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Geometry of Seeds', 'Aditi Sen', 'DEMO-0024', 494.00, 34, id, '/book-art/the-geometry-of-seeds/front.webp',
       'A botanist collects naturally fallen seeds to
explain why their structures vary across
habitats.

Close observations link wing sizes, rough
surfaces, and seed weight with different methods
of dispersal.

The book includes comparisons a reader can
reproduce on a desk using paper models and a
stopwatch.

Its final chapters explain why reaching a new
location is only the first stage in a seed''s
chance of establishing itself. Repeated
experiments link the visual shapes of seeds to
the conditions that carry them across gardens
and several kinds of open ground.', '/book-art/the-geometry-of-seeds/back.webp', '/book-art/the-geometry-of-seeds/preview.webp'
FROM categories WHERE name = 'Science & Nature' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0024');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Weeknight Roots', 'Amrita Kale', 'DEMO-0025', 547.00, 14, id, '/book-art/weeknight-roots/front.webp',
       'A small-kitchen cookbook starts with everyday
vegetables, one heavy pan, and adaptable
pantry seasonings.

Recipes build from a roasted base into rice
bowls, soups, and fillings that can be made
across several evenings.

Notes explain how storage, salt, and heat
change the texture of inexpensive
ingredients.

A market guide and sample shopping list show
how to plan around what is fresh without
buying ingredients that only appear once. The
menus are especially useful for readers who
want a few straightforward preparation habits
to carry across an entire week.', '/book-art/weeknight-roots/back.webp', '/book-art/weeknight-roots/preview.webp'
FROM categories WHERE name = 'Food & Living' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0025');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Useful Pantry', 'Neil Arora', 'DEMO-0026', 600.00, 21, id, '/book-art/the-useful-pantry/front.webp',
       'This kitchen guide organizes staples according
to the decisions cooks make midway through
preparing a meal.

Sections compare grains, beans, acids, and
seasonings through flexible meals with
substitutions and small portions.

Worked examples show how to use open jars and
leftover vegetables before planning another
shopping trip.

A closing section suggests ways to label storage
and prepare an affordable pantry in a home with
limited space. A set of practical flavor
comparisons helps the reader decide how to
finish a meal with whichever staple is already
open.', '/book-art/the-useful-pantry/back.webp', '/book-art/the-useful-pantry/preview.webp'
FROM categories WHERE name = 'Food & Living' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0026');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Bread at the Back Door', 'Noor Advani', 'DEMO-0027', 653.00, 28, id, '/book-art/bread-at-the-back-door/front.webp',
       'A neighborhood baker shares methods for
turning flour and water into consistent bread
in an ordinary oven.

Chapters progress through dough handling,
fermentation, and reading the surface of a
loaf before it is cut.

Short notes describe mistakes with
temperature and provide suggestions for
rescuing a dough that has moved faster than
expected.

Several recipes can be split over two days so
baking fits around work or classes. The baker
explains how to recognize a satisfying loaf
through sound, color, and crumb, making the
techniques easier to remember.', '/book-art/bread-at-the-back-door/back.webp', '/book-art/bread-at-the-back-door/preview.webp'
FROM categories WHERE name = 'Food & Living' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0027');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Repairable Home', 'Kavya Nanda', 'DEMO-0028', 706.00, 8, id, '/book-art/the-repairable-home/front.webp',
       'An experienced renter documents small repairs
and maintenance routines that can make a home
safer and easier to live in.

The examples begin with the observation of a
problem, move to basic tools, and explain when a
professional is needed.

Diagrams distinguish accessible fittings from
systems that should only be serviced by
qualified tradespeople.

A closing checklist helps readers prepare a
record for landlords or family members who will
look after the same space. The examples make
space for modest improvements and give a reader
the vocabulary to describe a problem clearly
when professional work is needed.', '/book-art/the-repairable-home/back.webp', '/book-art/the-repairable-home/preview.webp'
FROM categories WHERE name = 'Food & Living' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0028');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'A Table for the Season', 'Saira Patel', 'DEMO-0029', 759.00, 15, id, '/book-art/a-table-for-the-season/front.webp',
       'A cooking teacher plans four menus around the
produce available at different points in the
market year.

Each menu includes straightforward options for
preparing parts ahead and swapping out an
ingredient that is hard to find.

Side notes describe where storing a vegetable
changes its flavor and when an earlier harvest
suits the dish better.

The final chapter explains how to scale the
menus for shared meals without overwhelming a
small kitchen. Illustrated prep guides help
the cook break down each menu so more guests
can be served with the same pans and cooking
surface.', '/book-art/a-table-for-the-season/back.webp', '/book-art/a-table-for-the-season/preview.webp'
FROM categories WHERE name = 'Food & Living' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0029');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Time Between Tasks', 'Samir Vyas', 'DEMO-0030', 812.00, 22, id, '/book-art/time-between-tasks/front.webp',
       'A practical book follows how household work
gets interrupted by phones, small emergencies,
and conflicting schedules.

Every chapter examines a different kind of
interruption and suggests a way to make
unfinished work easy to resume.

Examples range from preparing a meal in stages
to sharing errands across people with
different hours.

The exercises focus on arrangements a
household can try and measure over a normal
week. The book invites readers to notice which
chores require uninterrupted attention and
which can safely be divided into smaller
steps.', '/book-art/time-between-tasks/back.webp', '/book-art/time-between-tasks/preview.webp'
FROM categories WHERE name = 'Food & Living' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0030');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Room to Grow Herbs', 'Zoya Lobo', 'DEMO-0031', 338.00, 29, id, '/book-art/room-to-grow-herbs/front.webp',
       'A guide to container gardening begins with the
sunlight, wind, and space available in small
homes.

Each chapter compares herbs by watering needs
and explains how to recognize stress before a
plant stops growing.

Illustrated plans use ordinary pots and include
alternatives where a balcony receives uneven
light.

Short harvest notes help readers decide which
stems to cut, when to dry a surplus, and how to
restart a tired planter. The emphasis on small
containers makes it easier to try a few useful
plants before investing in more equipment or
shelf space.', '/book-art/room-to-grow-herbs/back.webp', '/book-art/room-to-grow-herbs/preview.webp'
FROM categories WHERE name = 'Food & Living' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0031');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Everyday Broths', 'Jay Prasad', 'DEMO-0032', 391.00, 9, id, '/book-art/everyday-broths/front.webp',
       'A collection of broths explains how to draw
flavor from vegetables, grains, bones, and dried
ingredients.

Recipes use different simmering times and show
how to taste for balance before adding noodles
or other fillings.

A storage chapter covers portions and reheating,
with simple ways to give an earlier batch a
different finish.

The reader leaves with several base preparations
that can be varied without following a new
shopping list each time. Simple finishes help
the same broth serve as a light lunch one day
and a substantial evening meal later in the
week.', '/book-art/everyday-broths/back.webp', '/book-art/everyday-broths/preview.webp'
FROM categories WHERE name = 'Food & Living' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0032');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Streets Below the Bridge', 'Reva Joshi', 'DEMO-0033', 444.00, 16, id, '/book-art/the-streets-below-the-bridge/front.webp',
       'A local historian follows how merchants,
laborers, and schoolchildren used the same
crossing over several generations.

Each chapter compares maps and directories
with photographs to reconstruct changes on
both sides of the river.

The history considers the ordinary buildings
lost when a claim of progress became a plan
for demolition.

Notes at the end identify records a reader
could look for when exploring a route in
their own city. Maps and firsthand
recollections show how a crossing affects the
social life of the streets at either end of
it.', '/book-art/the-streets-below-the-bridge/back.webp', '/book-art/the-streets-below-the-bridge/preview.webp'
FROM categories WHERE name = 'History' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0033');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Letters from the Salt Road', 'Nikhil Batra', 'DEMO-0034', 497.00, 23, id, '/book-art/letters-from-the-salt-road/front.webp',
       'A historian examines correspondence written
along an old inland trade route during a period
of rising transport costs.

The letters reveal how families negotiated
prices and stayed in touch across different
languages.

Commentary connects the route to wells, stopping
places, and the long wait for reliable
information from coastal markets.

A timeline separates events documented by
several writers from details preserved in only
one surviving account. The letters preserve
individual voices, including people who tracked
costs or passed along news while spending most
of the year away from home.', '/book-art/letters-from-the-salt-road/back.webp', '/book-art/letters-from-the-salt-road/preview.webp'
FROM categories WHERE name = 'History' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0034');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Public Lantern', 'Anu Narang', 'DEMO-0035', 550.00, 30, id, '/book-art/the-public-lantern/front.webp',
       'A study of street lighting follows residents
from handwritten requests for lamps to long
debates over the cost of electricity.

Council minutes reveal an uneven network that
changed working hours for businesses while
leaving other streets dark.

Photographs show how lamp designs adapted to
local repair skills and the requirements of new
suppliers.

The author presents public lighting as a history
of choices about who could use shared spaces
after sunset. The changing height and spacing of
the lights offer clues about competing
priorities that were rarely spelled out in
public debate.', '/book-art/the-public-lantern/back.webp', '/book-art/the-public-lantern/preview.webp'
FROM categories WHERE name = 'History' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0035');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Rooms of Exchange', 'Dhruv Hegde', 'DEMO-0036', 603.00, 10, id, '/book-art/rooms-of-exchange/front.webp',
       'This history uses the inventories of public
reading rooms to trace which ideas reached
several small towns.

Books were donated, ordered by subscription, or
sent with traveling teachers to fill gaps in
local collections.

The author places arguments over lending fees
beside entries showing how books moved between
homes and institutions.

The final chapter examines how shared
collections adapted when new readers asked to
see their own lives represented on the shelves.
The library''s records become a way to see the
roles of subscribers, clerks, and donors in
deciding what readers could discover.', '/book-art/rooms-of-exchange/back.webp', '/book-art/rooms-of-exchange/preview.webp'
FROM categories WHERE name = 'History' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0036');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'A Calendar of Markets', 'Maya Varma', 'DEMO-0037', 656.00, 17, id, '/book-art/a-calendar-of-markets/front.webp',
       'A researcher combines market permits and
family accounts to follow a region''s weekly
market circuit.

The chapters examine how the circuit shifted
with crop seasons, roads, and agreements
between traveling sellers.

Sections on tools and scales show why changes
to measurement mattered in commission
disputes.

Provenance notes make clear which details come
from formal records and which result from
neighboring accounts that disagree. Accounts
of vendors moving between markets clarify why
a settlement''s fixed market day mattered for
trades carried out several miles away.', '/book-art/a-calendar-of-markets/back.webp', '/book-art/a-calendar-of-markets/preview.webp'
FROM categories WHERE name = 'History' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0037');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Workshop Census', 'Anil Kapoor', 'DEMO-0038', 709.00, 24, id, '/book-art/the-workshop-census/front.webp',
       'A historian rereads workshop records to identify
forms of labor that never received their own
line on the census.

Bills for tools and repairs reveal relationships
between households and employers that official
job titles obscure.

A set of case studies follows apprentices,
casual workers, and skilled makers through
periods of demand and decline.

The conclusion explains how historians can make
invisible work visible while preserving
uncertainty about individual lives. Chapters
show how materials and patterns of
specialization changed as workshops took on
bigger orders and drew in workers from further
away.', '/book-art/the-workshop-census/back.webp', '/book-art/the-workshop-census/preview.webp'
FROM categories WHERE name = 'History' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0038');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'After the Ferry Crossing', 'Pia Dutta', 'DEMO-0039', 762.00, 31, id, '/book-art/after-the-ferry-crossing/front.webp',
       'The arrival of a road bridge changed how a
cluster of villages arranged school travel and
took produce to market.

Using photographs and surviving ferry schedules,
the author tracks changes one route and workday
at a time.

Interviews show which borrowers, stallholders,
and contractors could adapt quickly and who lost
more than a commute.

The account preserves small details of how
public services continued while national
discussions moved on to other projects. The
ferry schedule supplies an unusual measure of
how communities arranged visits, errands, and
jobs around the weather and the tide.', '/book-art/after-the-ferry-crossing/back.webp', '/book-art/after-the-ferry-crossing/preview.webp'
FROM categories WHERE name = 'History' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0039');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Inviting the Reader In', 'Alia Rehman', 'DEMO-0040', 815.00, 11, id, '/book-art/inviting-the-reader-in/front.webp',
       'A design educator examines how titles,
navigation, and hierarchy guide people into
an unfamiliar page.

Sketches and finished layouts trace how the
same information changes when read on a
notice, phone, or shop sign.

Exercises ask readers to test whether a
screen supports a particular action before
adjusting the decoration.

A final chapter shows how design feedback
becomes clearer when it identifies where the
reader hesitated. The author often starts
with the next thing a reader needs to do,
then uses that action to decide what deserves
emphasis.', '/book-art/inviting-the-reader-in/back.webp', '/book-art/inviting-the-reader-in/preview.webp'
FROM categories WHERE name = 'Design & Ideas' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0040');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Forms that Make Sense', 'Rishi Anand', 'DEMO-0041', 341.00, 18, id, '/book-art/forms-that-make-sense/front.webp',
       'A product designer compares common forms that
collect addresses, registrations, and service
requests.

The chapters cover grouping, labels, and how to
help someone locate and correct an incorrect
entry.

Worked examples show how short usability
sessions reveal problems that designers
overlooked in their own data.

The final walkthrough presents a checkout flow
from its initial sketch through a revised
implementation. The projects show how even a
well-labeled form can confuse someone if an
error leaves unclear whether their progress has
been saved.', '/book-art/forms-that-make-sense/back.webp', '/book-art/forms-that-make-sense/preview.webp'
FROM categories WHERE name = 'Design & Ideas' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0041');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Work of Empty Space', 'Ila Madan', 'DEMO-0042', 394.00, 25, id, '/book-art/the-work-of-empty-space/front.webp',
       'A graphic designer studies the space between
objects as a way to guide attention across a
page.

Examples compare crowded packaging, a
delicate book opening, and a dense service
dashboard.

Readers learn to use a repeated spacing
system so a useful visual distinction
survives on smaller screens.

The book''s last exercise asks readers to
redesign a cluttered page using the same text
and images. Several layouts also offer
suggestions for evaluating the same page when
a language translation takes much more room
than the original text.', '/book-art/the-work-of-empty-space/back.webp', '/book-art/the-work-of-empty-space/preview.webp'
FROM categories WHERE name = 'Design & Ideas' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0042');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Readable Streets', 'Mahesh Rai', 'DEMO-0043', 447.00, 32, id, '/book-art/readable-streets/front.webp',
       'A wayfinding specialist follows people
navigating a hospital, a railway interchange,
and a public library for the first time.

Marked maps show where directions disappear
and where requests for help tend to
accumulate.

The book connects legibility with line of
sight and explains how consistent wording
supports signs placed far apart.

A practical appendix breaks down how to audit
the accessibility of a route at different
times of day. Small field exercises prompt
readers to consider signs from a seated
position or during a busy period when
corridors are crowded.', '/book-art/readable-streets/back.webp', '/book-art/readable-streets/preview.webp'
FROM categories WHERE name = 'Design & Ideas' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0043');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Question Before the Sketch', 'Hina Joseph', 'DEMO-0044', 500.00, 12, id, '/book-art/the-question-before-the-sketch/front.webp',
       'A product research guide follows small teams as
they try to understand why services keep failing
at the same point.

The examples alternate between interviews,
direct observation, and comparing what
stakeholders said with what users actually did.

Each chapter helps readers turn an impression
into a question that can be explored before
committing to a design.

The last project combines its findings into a
plan a small team could test within one working
week. The book stresses writing down
observations before proposing fixes, making it
easier for teammates to compare the reasons
behind their decisions.', '/book-art/the-question-before-the-sketch/back.webp', '/book-art/the-question-before-the-sketch/preview.webp'
FROM categories WHERE name = 'Design & Ideas' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0044');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Shelf of Everyday Colors', 'Naveen Murthy', 'DEMO-0045', 553.00, 19, id, '/book-art/the-shelf-of-everyday-colors/front.webp',
       'A color researcher builds a practical reference
from materials seen in markets, public spaces,
and older homes.

Each palette is discussed in relation to the
light in which it was photographed and the
surfaces that surround it.

The exercises compare accent and background
choices under typical display conditions and
encourage readers to check text legibility.

A final set of pages translates the book''s
studies into examples for a shop, brochure, and
family archive. At the end, the reader can build
a simple color system and check how its most
important labels look in less favorable
conditions.', '/book-art/the-shelf-of-everyday-colors/back.webp', '/book-art/the-shelf-of-everyday-colors/preview.webp'
FROM categories WHERE name = 'Design & Ideas' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0045');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Notes on Making Things Clear', 'Mitali Kaur', 'DEMO-0046', 606.00, 26, id, '/book-art/notes-on-making-things-clear/front.webp',
       'A technical writer explores how readers
understand complicated instructions when they
are tired or unfamiliar with the work.

Every example starts with a confusing document
and tracks how changes to order, references, and
filenames affect comprehension.

Readers practice writing useful steps for
screenshots, setup scripts, and testing
instructions that will change over time.

The end of the book focuses on editing a handoff
so another team can start work with the tools
already available. The editing examples feature
several situations in which rearranging the
steps is more effective than rewriting an
instruction with simpler words.', '/book-art/notes-on-making-things-clear/back.webp', '/book-art/notes-on-making-things-clear/preview.webp'
FROM categories WHERE name = 'Design & Ideas' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0046');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'A Thread Across the Moon', 'Ishita Dalal', 'DEMO-0047', 659.00, 33, id, '/book-art/a-thread-across-the-moon/front.webp',
       'A young radio builder discovers that the
signal leading her science club toward the
moon is being relayed from a boat offshore.

The team divides its time between preparing
an exhibition project and tracking the
signal''s timetable for an eccentric former
researcher.

A storm cuts the link before they collect
enough evidence to secure help.

Their first real expedition forces the club
to decide what parts of its discovery can
safely be shared in public. The story gives
its young investigators room to argue about
their results and presents ordinary equipment
as a means of doing thoughtful work.', '/book-art/a-thread-across-the-moon/back.webp', '/book-art/a-thread-across-the-moon/preview.webp'
FROM categories WHERE name = 'Adventure' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0047');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Where the Sand Ends', 'Akash Pinto', 'DEMO-0048', 712.00, 13, id, '/book-art/where-the-sand-ends/front.webp',
       'A cartographer joins a relief convoy
attempting to deliver medicine to settlements
separated by a shifting dry lake.

Changes in the surface have made a familiar
motor route unsafe, so the convoy negotiates
for vehicles that can travel on smaller
paths.

A dispute over the map''s empty areas
complicates the decision to take a detour.

The journey becomes a study of what it costs
to maintain trust when every group holds only
part of the information. The book keeps its
focus on the people carrying the supplies and
the hesitant agreements that allow a convoy
to keep moving safely.', '/book-art/where-the-sand-ends/back.webp', '/book-art/where-the-sand-ends/preview.webp'
FROM categories WHERE name = 'Adventure' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0048');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Paper Kite Expedition', 'Tessa Fernandes', 'DEMO-0049', 765.00, 20, id, '/book-art/the-paper-kite-expedition/front.webp',
       'Four cousins design a kite to carry an
inexpensive camera above a valley they are told
to stay away from.

Their early flights produce tilted images of
steps cut into a hillside that none of the local
maps show.

Following the steps before the wet season brings
the team into contact with volunteers trying to
protect an old trail.

Every successful flight makes the cousins more
responsible for explaining what their
photographs have revealed. Their shared job
travels between engineering and local history as
each cousin learns how a single photograph can
have several audiences.', '/book-art/the-paper-kite-expedition/back.webp', '/book-art/the-paper-kite-expedition/preview.webp'
FROM categories WHERE name = 'Adventure' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0049');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'Crossing Ashwater', 'Aman Walia', 'DEMO-0050', 818.00, 27, id, '/book-art/crossing-ashwater/front.webp',
       'An apprentice ferry pilot helps to carry a
repair crew across a river after the only road
bridge is washed out.

The crew must improvise a night crossing when
debris closes the deeper channel and the older
maps prove incomplete.

A diver and a farmer each supply information
about differently flooded sections of the
valley.

The most difficult part of the journey is
resisting pressure to continue when a safer
route is still within reach. River conditions
keep changing throughout the trip, and the
pilot''s most significant decisions involve
questions nobody can answer from the bank.', '/book-art/crossing-ashwater/back.webp', '/book-art/crossing-ashwater/preview.webp'
FROM categories WHERE name = 'Adventure' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0050');

INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url, description, back_image_url, preview_image_url)
SELECT 'The Island of Painted Doors', 'Noel Varghese', 'DEMO-0051', 344.00, 34, id, '/book-art/the-island-of-painted-doors/front.webp',
       'Two friends travel to a small island to deliver
letters to houses distinguished only by the
painted colors of their doors.

A repainting campaign has mixed up the addresses
and the island''s usual guide is away for the
season.

Using old postcards and clues from the letters''
enclosing envelopes helps them find paths washed
out in earlier storms.

The final delivery draws them into a rescue that
depends on several islanders agreeing to pool
clues they keep to themselves. Bright house
fronts and uneven pathways give the island a
vivid geography while the letters reveal why
each household remembers it differently.', '/book-art/the-island-of-painted-doors/back.webp', '/book-art/the-island-of-painted-doors/preview.webp'
FROM categories WHERE name = 'Adventure' AND NOT EXISTS (SELECT 1 FROM books WHERE isbn = 'DEMO-0051');
