package com.example.sierra.data.repository;

import com.example.sierra.model.Event;

import java.util.ArrayList;
import java.util.List;

/** Static upcoming events (same data previously shown on Community). */
public final class SampleEventsRepository {

    private SampleEventsRepository() {}

    public static List<Event> getUpcomingEvents() {
        List<Event> events = new ArrayList<>();
        events.add(new Event("Knox Mountain", "Kelowna, BC", "OCT", "12"));
        events.add(new Event("341 celebration hike", "Kelowna, BC", "APR", "24"));
        return events;
    }
}
