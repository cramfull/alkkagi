package ssafy.project.alkkagi.notification.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationPayload {

    private String senderName;
    private String senderProfileImage;

    private Long submissionId;
    private Long reviewId;
    private Long userId;
    private Long programId;
    private Long programProblemId;
    private Long campaignProblemId;
}
