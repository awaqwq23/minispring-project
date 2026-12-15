package edu.course.library.model;

import java.util.ArrayList;
import java.util.List;

public class BorrowRecordStore {
    private final List<BorrowRecord> records = new ArrayList<>();

    public void add(BorrowRecord record) {
        records.add(record);
    }

    public List<BorrowRecord> records() {
        return List.copyOf(records);
    }
}
