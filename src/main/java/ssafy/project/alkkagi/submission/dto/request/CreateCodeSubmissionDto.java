package ssafy.project.alkkagi.submission.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ssafy.project.alkkagi.submission.entity.Algorithm;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class CreateCodeSubmissionDto {

    private String language;
    private String code;
    private String strategy;
    private Long execTime;
    private Long memory;
    private Boolean isSuccess;
    private List<String> algorithmList;

}
