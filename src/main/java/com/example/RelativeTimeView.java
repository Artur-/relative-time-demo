package com.example;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Route("")
public class RelativeTimeView extends VerticalLayout {

    private static final DateTimeFormatter ABSOLUTE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'")
                    .withZone(ZoneOffset.UTC);

    public RelativeTimeView() {
        setPadding(true);
        setSpacing(true);

        add(messagePostedSection());
        add(countdownSection());
        add(lastUpdatedSection());
        add(multipleScalesSection());
    }

    private static String formatAbsolute(Instant instant) {
        return ABSOLUTE_FORMAT.format(instant);
    }

    private Div messagePostedSection() {
        Div section = new Div();
        section.add(new H3("Message posted X ago"));
        Div card = new Div();
        card.getStyle()
                .set("padding", "var(--lumo-space-m)")
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-m)");
        Instant posted = Instant.now().minusSeconds(90);
        card.add(new Span("Hey team, the deploy is done! — posted "));
        card.add(new RelativeTime(posted));
        Span abs = new Span(" (at " + formatAbsolute(posted) + ")");
        abs.getStyle().set("color", "var(--lumo-secondary-text-color)");
        card.add(abs);
        section.add(card);
        return section;
    }

    private Div countdownSection() {
        Div section = new Div();
        section.add(new H3("Countdown to event"));
        Div card = new Div();
        card.getStyle()
                .set("padding", "var(--lumo-space-m)")
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-m)");
        Instant standup = Instant.now().plusSeconds(120);
        card.add(new Span("Next standup: "));
        card.add(new RelativeTime(standup));
        Span abs = new Span(" (at " + formatAbsolute(standup) + ")");
        abs.getStyle().set("color", "var(--lumo-secondary-text-color)");
        card.add(abs);
        section.add(card);
        return section;
    }

    private Div lastUpdatedSection() {
        Div section = new Div();
        section.add(new H3("Last updated with refresh"));
        Instant now = Instant.now();
        RelativeTime relativeTime = new RelativeTime(now);
        Span absoluteSpan = new Span(formatAbsolute(now));
        absoluteSpan.getStyle().set("color", "var(--lumo-secondary-text-color)");
        Button refreshButton = new Button("Refresh", e -> {
            Instant refreshed = Instant.now();
            relativeTime.setInstant(refreshed);
            absoluteSpan.setText(formatAbsolute(refreshed));
        });
        HorizontalLayout layout = new HorizontalLayout();
        layout.setAlignItems(Alignment.BASELINE);
        layout.add(new Span("Last updated: "), relativeTime,
                new Span(" ("), absoluteSpan, new Span(")"), refreshButton);
        section.add(layout);
        return section;
    }

    private Div multipleScalesSection() {
        Div section = new Div();
        section.add(new H3("Multiple time scales"));
        VerticalLayout list = new VerticalLayout();
        list.setSpacing(true);
        list.setPadding(false);

        Instant now = Instant.now();
        addScaleRow(list, now.minusSeconds(30));
        addScaleRow(list, now.minusSeconds(5 * 60));
        addScaleRow(list, now.minusSeconds(3 * 3600));
        addScaleRow(list, now.minusSeconds(2 * 86400));
        addScaleRow(list, now.minusSeconds(90L * 86400));

        section.add(list);
        return section;
    }

    private void addScaleRow(VerticalLayout layout, Instant instant) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(Alignment.BASELINE);
        Span labelSpan = new Span(formatAbsolute(instant) + ":");
        labelSpan.getStyle().set("font-weight", "bold").set("min-width", "220px");
        row.add(labelSpan, new RelativeTime(instant));
        layout.add(row);
    }
}
