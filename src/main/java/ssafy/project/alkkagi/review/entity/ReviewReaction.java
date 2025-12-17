package ssafy.project.alkkagi.review.entity;

import lombok.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class ReviewReaction {

    private Long id;

    private Long userId;

    private Long reviewId;

}
