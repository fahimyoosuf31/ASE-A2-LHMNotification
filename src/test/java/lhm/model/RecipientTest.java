package lhm.model;

import static org.junit.jupiter.api.Assertions.*;

import lhm.data.SeedData;
import org.junit.jupiter.api.Test;

/** Tests for Recipient, Client and Practitioner (inheritance, BR1, BR3). */
class RecipientTest {

    @Test
    void clientAndPractitionerAreRecipients() {
        assertTrue(SeedData.clientWithFullDetails() instanceof Recipient);
        assertTrue(SeedData.authorisedPractitioner() instanceof Recipient);
    }

    @Test
    void fullContactDetailsAreValid() {                          // BR3
        assertTrue(SeedData.clientWithFullDetails().validateContactDetails());
    }

    @Test
    void emailOnlyIsStillValid() {                               // BR3
        assertTrue(SeedData.clientWithoutPhone().validateContactDetails());
    }

    @Test
    void noContactDetailsAreInvalid() {                          // BR3
        assertFalse(SeedData.clientWithNoContactDetails().validateContactDetails());
    }

    @Test
    void authorisedPractitionerCanSend() {                       // BR1
        assertTrue(SeedData.authorisedPractitioner().canSendNotification());
    }

    @Test
    void unauthorisedPractitionerCannotSend() {                  // BR1
        assertFalse(SeedData.unauthorisedPractitioner().canSendNotification());
    }}
