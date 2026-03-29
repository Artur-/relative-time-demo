package com.example;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;

import java.time.Instant;

@Tag("relative-time")
@JsModule("./relative-time.ts")
public class RelativeTime extends Component {

    public RelativeTime(Instant instant) {
        setInstant(instant);
    }

    public void setInstant(Instant instant) {
        getElement().setProperty("instant", instant.toEpochMilli());
    }

    public Instant getInstant() {
        return Instant.ofEpochMilli((long) getElement().getProperty("instant", 0.0));
    }
}
