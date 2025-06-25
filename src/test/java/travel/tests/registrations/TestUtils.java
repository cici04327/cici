package travel.tests.registrations;

import travel.domain.Invitation ;

import java.time.LocalDate;

public class TestUtils {

    public static Invitation of(String title,
                                int startOffset,
                                int endOffset,
                                int deadlineOffset,
                                String user,
                                int number,
                                int dummy) {

        LocalDate now = LocalDate.now();

        LocalDate startDate = startOffset < 0 ? null : now.plusDays(startOffset);
        LocalDate endDate = endOffset < 0 ? null : now.plusDays(endOffset);
        LocalDate deadline = deadlineOffset < 0 ? null : now.plusDays(deadlineOffset);

        return Invitation.builder()
                .title(title)
                .startDate(startDate)
                .endDate(endDate)
                .deadline(deadline)
                .user(user)
                .number(number)
                .build();

    }

}
