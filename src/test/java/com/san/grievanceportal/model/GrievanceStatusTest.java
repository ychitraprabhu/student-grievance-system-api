package com.san.grievanceportal.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrievanceStatusTest {

    @ParameterizedTest(name = "{0} -> {1} is allowed")
    @CsvSource({
            "SUBMITTED, UNDER_REVIEW",
            "SUBMITTED, REJECTED",
            "SUBMITTED, ESCALATED",
            "UNDER_REVIEW, IN_PROGRESS",
            "UNDER_REVIEW, REJECTED",
            "UNDER_REVIEW, ESCALATED",
            "IN_PROGRESS, RESOLVED",
            "IN_PROGRESS, ESCALATED",
            "ESCALATED, IN_PROGRESS",
            "ESCALATED, REJECTED",
            "RESOLVED, CLOSED",
            "REJECTED, CLOSED"
    })
    void legalTransitionsAreAllowed(GrievanceStatus from, GrievanceStatus to) {
        assertTrue(from.canTransitionTo(to));
    }

    @ParameterizedTest(name = "{0} -> {1} is blocked")
    @CsvSource({
            "SUBMITTED, CLOSED",
            "SUBMITTED, RESOLVED",
            "SUBMITTED, IN_PROGRESS",
            "SUBMITTED, SUBMITTED",
            "UNDER_REVIEW, RESOLVED",
            "IN_PROGRESS, SUBMITTED",
            "IN_PROGRESS, CLOSED",
            "RESOLVED, IN_PROGRESS",
            "RESOLVED, ESCALATED",
            "REJECTED, IN_PROGRESS",
            "ESCALATED, RESOLVED",
            "ESCALATED, SUBMITTED"
    })
    void illegalTransitionsAreBlocked(GrievanceStatus from, GrievanceStatus to) {
        assertFalse(from.canTransitionTo(to));
    }

    @Test
    void closedHasNoExits() {
        assertTrue(GrievanceStatus.CLOSED.allowedNext().isEmpty());
    }

    @Test
    void noStatusCanMoveToItself() {
        for (GrievanceStatus status : GrievanceStatus.values()) {
            assertFalse(status.canTransitionTo(status), status + " must not transition to itself");
        }
    }

    @Test
    void escalatedIsReachableFromEveryActiveStatus() {
        List<GrievanceStatus> active = List.of(
                GrievanceStatus.SUBMITTED,
                GrievanceStatus.UNDER_REVIEW,
                GrievanceStatus.IN_PROGRESS);

        for (GrievanceStatus status : active) {
            assertTrue(status.canTransitionTo(GrievanceStatus.ESCALATED));
        }
    }

    @Test
    void exactlyTwelveLegalTransitionsExist() {
        int total = 0;
        for (GrievanceStatus status : GrievanceStatus.values()) {
            total += status.allowedNext().size();
        }
        assertEquals(12, total);
    }
}