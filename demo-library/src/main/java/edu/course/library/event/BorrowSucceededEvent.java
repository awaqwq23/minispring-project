package edu.course.library.event;

import edu.course.library.model.BorrowRecord;

public record BorrowSucceededEvent(BorrowRecord record) {}
