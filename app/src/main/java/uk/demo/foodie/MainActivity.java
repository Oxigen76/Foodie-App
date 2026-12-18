package uk.demo.foodie;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import uk.demo.foodie.FoodieSession.Review;
import uk.demo.foodie.FoodieSession.Section;
import uk.demo.foodie.FoodieSession.Topic;
import uk.demo.foodie.FoodieSession.Venue;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

public final class MainActivity extends Activity {
    private static final int INK = 0xff142d2b, PAPER = 0xfffbf8f2, WHITE = 0xffffffff;
    private static final int GREY = 0xff536462, RUST = 0xffa7370f, MINT = 0xffbfe9d9;
    private static final int PEACH = 0xffffe7d7, LINE = 0xffe5e2d9;
    private static final String[] SCORES = {"1 star", "2 stars", "3 stars", "4 stars", "5 stars"};

    private static final class Screen {
        final FoodieSession session = new FoodieSession();
        Section tab = Section.RESTAURANTS;
        Venue place;
        Topic topic;
        boolean topRated;
    }

    private Screen state;
    private LinearLayout page;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        state = (Screen) getLastNonConfigurationInstance();
        if (state == null) state = new Screen();
        render();
    }

    @Override public Object onRetainNonConfigurationInstance() { return state; }

    @Override public void onBackPressed() {
        if (state.place != null || state.topic != null) open(state.tab);
        else super.onBackPressed();
    }

    private void open(Section tab) {
        if (tab != state.tab) state.topRated = false;
        state.tab = tab;
        state.topic = null;
        state.place = null;
        render();
    }

    private void render() {
        LinearLayout root = stack(false);
        root.setBackgroundColor(PAPER);
        LinearLayout header = stack(true);
        header.setBackgroundColor(INK);
        pad(header, 18, 12);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.foodie_mark);
        header.addView(logo, dp(40), dp(40));
        LinearLayout brand = stack(false);
        pad(brand, 11, 0);
        brand.addView(label("Foodie App", 20, WHITE, true));
        brand.addView(label("OFFLINE DEMO", 11, MINT, true));
        header.addView(brand, flex());
        header.addView(button("Reset", MINT, INK, v -> confirmReset()));
        root.addView(header);

        LinearLayout tabs = stack(true);
        tabs.setBackgroundColor(WHITE);
        for (Section tab : Section.values()) {
            boolean active = state.tab == tab;
            TextView item = button(tab.title, active ? RUST : GREY, active ? PEACH : WHITE,
                    v -> open(tab));
            item.setSelected(active);
            tabs.addView(item, flex());
        }
        pad(tabs, 10, 8);
        root.addView(tabs);
        ScrollView scroll = new ScrollView(this);
        page = stack(false);
        pad(page, 19, 18);
        scroll.addView(page, MATCH_PARENT, WRAP_CONTENT);
        root.addView(scroll, MATCH_PARENT, MATCH_PARENT);
        if (state.place != null) venue(state.place);
        else if (state.topic != null) discussion(state.topic);
        else if (state.tab == Section.FORUM) forum();
        else catalogue();
        TextView footer = label("Fictional data  ·  Changes stay in this session", 12, GREY, false);
        footer.setGravity(Gravity.CENTER);
        add(footer, 20);
        setContentView(root);
    }

    private void catalogue() {
        boolean street = state.tab == Section.STREET;
        hero(street ? "Street food" : "Restaurants", street ? "MARKET STALLS" : "LOCAL TABLES");
        LinearLayout options = stack(true);
        options.addView(label("Explore", 22, INK, true), flex());
        TextView filter = button(state.topRated ? "★ 4.5+  ×" : "★ 4.5+", RUST, PEACH, v -> {
            state.topRated = !state.topRated;
            render();
        });
        filter.setSelected(state.topRated);
        filter.setContentDescription(state.topRated ? "Show all places" : "Show 4.5 stars and above");
        options.addView(filter);
        add(options, 14);
        int results = 0;
        for (Venue place : Venue.values()) {
            if (place.section != state.tab || (state.topRated && state.session.average(place) < 4.5)) continue;
            results++;
            LinearLayout card = card();
            LinearLayout line = stack(true);
            line.addView(label(place.name, 18, INK, true), flex());
            line.addView(label("★ " + score(place), 16, RUST, true));
            card.addView(line);
            TextView meta = label(place.cuisine + "  ·  " + place.price + "  ·  " + place.area, 14, GREY, false);
            meta.setPadding(0, dp(5), 0, 0);
            card.addView(meta);
            action(card, v -> { state.place = place; render(); });
        }
        if (results == 0) add(label("Clear the rating filter to see all places.", 16, GREY, false), 14);
    }

    private String score(Venue place) {
        return String.format(Locale.UK, "%.1f", state.session.average(place));
    }

    private void venue(Venue place) {
        add(back(), 0);
        hero(place.name, place.cuisine.toUpperCase(Locale.UK));
        add(label(place.area + "  ·  " + place.price, 15, GREY, true), 14);
        add(label(place.description, 17, INK, false), 8);
        Review guest = state.session.mine(place);
        add(label("★ " + score(place) + "   ·   " + (guest == null ? 2 : 3) + " ratings", 19, RUST, true), 18);
        add(button(guest == null ? "Add a review" : "Edit my review", WHITE, INK, v ->
                choose("Your rating", Arrays.asList(SCORES), stars ->
                        choose("Pick a sample review", FoodieSession.NOTES, note -> {
                            state.session.review(place, stars + 1, note);
                            render();
                        }))), 16);
        if (guest != null) comment("You", guest.stars, guest.text);
        comment("Table guest", place.first, place.sampleReview);
        comment("Market guest", place.second, "Rating only");
    }

    private void comment(String author, int stars, String text) {
        LinearLayout card = card();
        card.addView(label(author + (stars == 0 ? "" : "   ·   ★ " + stars), 14, RUST, true));
        card.addView(label(text, 16, INK, false));
    }

    private void forum() {
        add(label("Foodie forum", 28, INK, true), 0);
        add(label("Choose a conversation or start one with a sample question.", 16, GREY, false), 6);
        List<Topic> available = new ArrayList<>(Arrays.asList(Topic.values()));
        available.removeAll(state.session.topics());
        if (!available.isEmpty()) {
            List<String> questions = new ArrayList<>();
            for (Topic t : available) questions.add(t.title);
            add(button("Start a topic", WHITE, INK, v -> choose("Choose a question", questions, index -> {
                state.topic = available.get(index);
                state.session.addTopic(state.topic);
                render();
            })), 18);
        }
        for (Topic t : state.session.topics()) {
            int count = state.session.replies(t).size() + (t.sampleReply == null ? 0 : 1);
            LinearLayout card = card();
            card.addView(label(t.title, 18, INK, true));
            card.addView(label(t.body, 15, GREY, false));
            TextView replies = label(count + (count == 1 ? " reply" : " replies") + "   →", 14, RUST, true);
            replies.setPadding(0, dp(10), 0, 0);
            card.addView(replies);
            action(card, v -> { state.topic = t; render(); });
        }
    }

    private void discussion(Topic topic) {
        add(back(), 0);
        add(label(topic.title, 26, INK, true), 7);
        add(label(topic.body, 16, GREY, false), 8);
        List<String> choices = new ArrayList<>(FoodieSession.REPLIES);
        choices.removeAll(state.session.replies(topic));
        if (!choices.isEmpty()) {
            add(button("Add a reply", WHITE, INK, v -> choose("Pick a sample reply", choices, index -> {
                state.session.reply(topic, FoodieSession.REPLIES.indexOf(choices.get(index)));
                render();
            })), 18);
        }
        for (String reply : state.session.replies(topic)) comment("You", 0, reply);
        if (topic.sampleReply != null) comment("Market guest", 0, topic.sampleReply);
    }

    private interface Choice { void pick(int index); }

    private void choose(String title, List<String> options, Choice listener) {
        new AlertDialog.Builder(this).setTitle(title)
                .setItems(options.toArray(new String[0]), (dialog, which) -> listener.pick(which))
                .setNegativeButton("Cancel", null).show();
    }

    private void confirmReset() {
        new AlertDialog.Builder(this).setTitle("Reset this demo?")
                .setMessage("Your ratings, topics and replies will be cleared.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset demo", (dialog, which) -> { state = new Screen(); render(); }).show();
    }

    private TextView back() {
        TextView back = button("‹  " + state.tab.title, RUST, PAPER, v -> open(state.tab));
        back.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        return back;
    }

    private void hero(String title, String eyebrow) {
        FrameLayout panel = new FrameLayout(this);
        panel.setBackground(shape(INK, 20));
        panel.setClipToOutline(true);
        // Let the text determine the height even with a large landscape photo.
        ImageView cover = new ImageView(this) {
            @Override protected void onMeasure(int width, int height) {
                setMeasuredDimension(MeasureSpec.getSize(width),
                        MeasureSpec.getMode(height) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(height) : 0);
            }
        };
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        cover.setImageResource(state.tab == Section.STREET ? R.drawable.grilled_skewers : R.drawable.roast_squash);
        panel.addView(cover, MATCH_PARENT, MATCH_PARENT);
        LinearLayout titles = stack(false);
        titles.setGravity(Gravity.BOTTOM);
        titles.setMinimumHeight(dp(152));
        titles.setBackground(new GradientDrawable(GradientDrawable.Orientation.BL_TR,
                new int[]{0xe3061b19, 0x47061b19, 0x00000000}));
        pad(titles, 18, 16);
        TextView overline = label(eyebrow, 12, WHITE, true);
        overline.setLetterSpacing(.13f);
        titles.addView(overline);
        titles.addView(label(title, 30, WHITE, true));
        panel.addView(titles, MATCH_PARENT, WRAP_CONTENT);
        add(panel, 0);
    }

    private LinearLayout card() {
        LinearLayout card = stack(false);
        GradientDrawable background = shape(WHITE, 16);
        background.setStroke(dp(1), LINE);
        card.setBackground(background);
        pad(card, 16, 15);
        add(card, 12);
        return card;
    }

    private LinearLayout stack(boolean row) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(row ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        if (row) box.setGravity(Gravity.CENTER_VERTICAL);
        return box;
    }

    private void add(View child, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        params.topMargin = dp(gap);
        page.addView(child, params);
    }

    private LinearLayout.LayoutParams flex() {
        return new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        if (bold) text.setTypeface(Typeface.DEFAULT_BOLD);
        return text;
    }

    private TextView button(String title, int ink, int fill, View.OnClickListener listener) {
        TextView text = label(title, 15, ink, true);
        text.setGravity(Gravity.CENTER);
        text.setMinHeight(dp(48));
        text.setMinWidth(dp(70));
        pad(text, 8, 6);
        text.setBackground(shape(fill, 14));
        action(text, listener);
        return text;
    }

    private void action(View view, View.OnClickListener listener) {
        view.setOnClickListener(listener);
        view.setFocusable(true);
        view.setForeground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x22000000), null, shape(WHITE, 14)));
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(radius));
        shape.setColor(color);
        return shape;
    }

    private void pad(View view, int x, int y) { view.setPadding(dp(x), dp(y), dp(x), dp(y)); }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
