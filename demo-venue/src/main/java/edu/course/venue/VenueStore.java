package edu.course.venue;

import java.util.ArrayList;
import java.util.List;

public final class VenueStore {
    private final List<String> records = new ArrayList<>();

    public VenueStore() {}

    public void save(String record) {
        records.add(record);
    }

    public int count() {
        return records.size();
    }

    public List<String> getRecords() {
        return List.copyOf(records);
    }
}
