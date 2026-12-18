package uk.demo.foodie;

import org.junit.Test;
import static org.junit.Assert.*;
import static uk.demo.foodie.FoodieSession.Topic.*;
import static uk.demo.foodie.FoodieSession.Venue.*;

public class FoodieSessionTest {
    private final FoodieSession session = new FoodieSession();

    @Test public void newReviewChangesOneVenueOnly() {
        session.review(JUNIPER, 5, 0);
        assertEquals(14.0 / 3, session.average(JUNIPER), 0.001);
        assertEquals(4.0, session.average(EMBER), 0.001);
        assertNull(session.mine(FIRE));
    }

    @Test public void editingReplacesPreviousRating() {
        session.review(JUNIPER, 5, 1);
        session.review(JUNIPER, 3, 2);
        assertEquals(4.0, session.average(JUNIPER), 0.001);
        assertEquals(FoodieSession.NOTES.get(2), session.mine(JUNIPER).text);
    }

    @Test public void invalidChoicesLeaveSessionAlone() {
        assertThrows(IllegalArgumentException.class, () -> session.review(CORN, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> session.review(CORN, 6, 0));
        assertThrows(IllegalArgumentException.class, () -> session.review(CORN, 1, -1));
        assertThrows(IllegalArgumentException.class, () -> session.review(CORN, 1, FoodieSession.NOTES.size()));
        assertNull(session.mine(CORN));
        assertThrows(IllegalArgumentException.class, () -> session.reply(SWEET, 0));
        assertThrows(IllegalArgumentException.class, () -> session.reply(LUNCH, -1));
        assertThrows(IllegalArgumentException.class, () -> session.reply(LUNCH, FoodieSession.REPLIES.size()));
        assertTrue(session.replies(LUNCH).isEmpty());
    }

    @Test public void answersBelongToOneThread() {
        session.addTopic(SWEET);
        session.reply(SWEET, 2);
        session.reply(SWEET, 2);
        assertEquals(1, session.replies(SWEET).size());
        assertTrue(session.replies(SHARE).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> session.addTopic(SWEET));
        assertThrows(UnsupportedOperationException.class, () -> session.topics().clear());
        assertThrows(UnsupportedOperationException.class, () -> session.replies(SWEET).clear());
    }

    @Test public void resetRestoresFixtures() {
        session.review(FIRE, 1, 0);
        session.addTopic(GRILL);
        session.reply(LUNCH, 0);
        session.reset();
        assertEquals(5.0, session.average(FIRE), 0.001);
        assertNull(session.mine(FIRE));
        assertEquals(3, session.topics().size());
        assertFalse(session.topics().contains(GRILL));
        assertTrue(session.replies(LUNCH).isEmpty());
    }

    @Test public void sessionsAreIndependent() {
        session.addTopic(GRILL);
        session.review(MINT, 5, 1);
        FoodieSession fresh = new FoodieSession();
        assertNull(fresh.mine(MINT));
        assertFalse(fresh.topics().contains(GRILL));
    }
}
