package uk.demo.foodie;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Each venue combines the shared fields of RestaurantsData and StreetFoodData. */
final class FoodieSession {
    enum Section {
        RESTAURANTS("Restaurants"), STREET("Street food"), FORUM("Forum");
        final String title;
        Section(String title) { this.title = title; }
    }

    enum Venue {
        JUNIPER(Section.RESTAURANTS, "Juniper Table", "Seasonal British", "Orchard Yard", "££",
                "Roast squash, sage and barley with a toasted hazelnut crust.", 5, 4, "The squash was the highlight. Ask for a window seat."),
        EMBER(Section.RESTAURANTS, "Ember & Fig", "Mediterranean", "Lantern Row", "££",
                "Charred aubergines, warm flatbread and whipped feta for sharing.", 4, 4, "The flatbread arrived straight from the oven."),
        COPPER(Section.RESTAURANTS, "Copper Ladle", "Noodle kitchen", "Willow Arcade", "£",
                "Hand-pulled noodles in a slow simmered mushroom broth.", 4, 5, "Try the chilli crisp with the mushroom broth."),
        FENNEL(Section.RESTAURANTS, "Wild Fennel", "Italian", "Market Steps", "££",
                "Fresh pasta, lemon butter and a changing menu of garden greens.", 3, 5, "We split two plates and saved room for dessert."),
        FIRE(Section.STREET, "Little Fire Cart", "Grilled skewers", "Orchard Yard", "£",
                "Smoky skewers with pickled cabbage and a tamarind glaze.", 5, 5, "The lime and chilli dip is worth a try."),
        CORN(Section.STREET, "Blue Corn Club", "Tacos", "Market Steps", "£",
                "Soft corn tortillas filled with black beans and pineapple salsa.", 4, 5, "The salsa has a good kick."),
        STEAM(Section.STREET, "Steam Basket", "Dumplings", "Lantern Row", "£",
                "Steamed dumplings with ginger, chives and sesame dipping sauce.", 4, 4, "Get there before the lunch queue starts."),
        MINT(Section.STREET, "Mango & Mint", "Desserts", "Willow Arcade", "£",
                "Mango sorbet with coconut flakes and fresh mint.", 5, 4, "A refreshing way to finish a market walk.");

        final Section section;
        final String name, cuisine, area, price, description, sampleReview;
        final int first, second;

        Venue(Section section, String name, String cuisine, String area, String price,
              String description, int first, int second, String sampleReview) {
            this.section = section;
            this.name = name;
            this.cuisine = cuisine;
            this.area = area;
            this.price = price;
            this.description = description;
            this.first = first;
            this.second = second;
            this.sampleReview = sampleReview;
        }
    }

    enum Topic {
        LUNCH("What’s good for a quick lunch?", "I have 20 minutes near Market Steps.", "Try the tacos at Blue Corn Club."),
        SHARE("Where can we share small plates?", "Looking for a quiet dinner for two.", "Ember & Fig has a good sharing menu."),
        VEG("Any meat-free favourites?", "I’m planning a weekend food walk.", "Copper Ladle makes a rich mushroom broth."),
        SWEET("What should I try for dessert?", "I’d like something light after lunch.", null),
        GRILL("Where can I find a grill?", "I’d love a spot near Orchard Yard.", null);

        final String title, body, sampleReply;
        Topic(String title, String body, String sampleReply) {
            this.title = title;
            this.body = body;
            this.sampleReply = sampleReply;
        }
    }

    static final List<String> NOTES = Collections.unmodifiableList(Arrays.asList(
            "Full of flavour. I’d come back.", "A good choice for lunch.",
            "The service was a little slow.", "I’d try a different dish next time."));
    static final List<String> REPLIES = Collections.unmodifiableList(Arrays.asList(
            "My pick is Wild Fennel.", "I’d try Little Fire Cart.", "Mango & Mint is worth a visit.",
            "Try the noodles at Copper Ladle.", "Thanks for the tip!"));

    static final class Review {
        final int stars;
        final String text;
        private Review(int stars, String text) {
            this.stars = stars;
            this.text = text;
        }
    }

    private final Map<Venue, Review> reviews = new EnumMap<>(Venue.class);
    private final List<Topic> topics = new ArrayList<>();
    private final Map<Topic, List<String>> replies = new EnumMap<>(Topic.class);

    FoodieSession() { reset(); }

    void reset() {
        reviews.clear();
        topics.clear();
        replies.clear();
        for (Topic topic : Topic.values()) {
            if (topic.sampleReply != null) addTopic(topic);
        }
    }

    void review(Venue venue, int stars, int note) {
        if (stars < 1 || stars > 5 || note < 0 || note >= NOTES.size()) {
            throw new IllegalArgumentException("Choose a rating and a sample review.");
        }
        reviews.put(venue, new Review(stars, NOTES.get(note)));
    }

    Review mine(Venue venue) { return reviews.get(venue); }

    double average(Venue venue) {
        Review guest = mine(venue);
        int total = venue.first + venue.second;
        return guest == null ? total / 2.0 : (total + guest.stars) / 3.0;
    }

    List<Topic> topics() { return Collections.unmodifiableList(topics); }

    void addTopic(Topic topic) {
        if (topic == null || topics.contains(topic)) throw new IllegalArgumentException("Invalid topic");
        topics.add(0, topic);
        replies.put(topic, new ArrayList<>());
    }

    void reply(Topic topic, int choice) {
        if (!topics.contains(topic) || choice < 0 || choice >= REPLIES.size()) {
            throw new IllegalArgumentException("Choose an open topic and a sample reply.");
        }
        String message = REPLIES.get(choice);
        if (!replies.get(topic).contains(message)) replies.get(topic).add(message);
    }

    List<String> replies(Topic topic) { return Collections.unmodifiableList(replies.get(topic)); }
}
