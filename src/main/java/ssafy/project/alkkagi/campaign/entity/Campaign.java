package ssafy.project.alkkagi.campaign.entity;

import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class Campaign {

    private Long id;

    private String title;

    private String description;

    private String thumbnail;

    private Long capacity;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

}
