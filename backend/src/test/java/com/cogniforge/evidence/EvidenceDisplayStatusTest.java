package com.cogniforge.evidence;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class EvidenceDisplayStatusTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 12);

    @Test
    void approvedAndPastItsDateIsExpired() {
        assertThat(EvidenceService.displayStatus("APPROVED", TODAY.minusDays(1), TODAY)).isEqualTo("EXPIRED");
    }

    @Test
    void approvedAndEndingWithinThirtyDaysIsExpiring() {
        assertThat(EvidenceService.displayStatus("APPROVED", TODAY.plusDays(10), TODAY)).isEqualTo("EXPIRING");
    }

    @Test
    void approvedAndFarFromEndingStaysApproved() {
        assertThat(EvidenceService.displayStatus("APPROVED", TODAY.plusDays(100), TODAY)).isEqualTo("APPROVED");
    }

    @Test
    void rejectedAndSubmittedKeepTheirStatus() {
        assertThat(EvidenceService.displayStatus("REJECTED", TODAY.minusDays(5), TODAY)).isEqualTo("REJECTED");
        assertThat(EvidenceService.displayStatus("SUBMITTED", TODAY.minusDays(5), TODAY)).isEqualTo("SUBMITTED");
    }

    
    @Test
    void approvedEndingExactlyThirtyDaysFromTodayIsExpiring() {
        assertThat(EvidenceService.displayStatus("APPROVED", TODAY.plusDays(30), TODAY)).isEqualTo("EXPIRING");
    }

    @Test
    void approvedEndingThirtyOneDaysFromTodayStaysApproved() {
        assertThat(EvidenceService.displayStatus("APPROVED", TODAY.plusDays(31), TODAY)).isEqualTo("APPROVED");
    }
} 
