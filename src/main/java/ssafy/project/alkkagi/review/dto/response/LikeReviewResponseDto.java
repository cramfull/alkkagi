package ssafy.project.alkkagi.review.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ssafy.project.alkkagi.notification.entity.NotificationInfo;
import ssafy.project.alkkagi.review.entity.Review;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LikeReviewResponseDto implements NotificationInfo {
    Review review;
    Boolean isLike;
}
