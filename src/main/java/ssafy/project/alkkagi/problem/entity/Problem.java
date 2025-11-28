package ssafy.project.alkkagi.problem.entity;

import lombok.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
@Builder
@Getter
public class Problem {

    private Long id;

    private PlatformType platformType;

    private String problemNo;

    private String title;

    private DifficultyType difficultyType;

    private String problemLink;

}
