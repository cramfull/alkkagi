package ssafy.project.alkkagi.submission.dto.response;

import java.util.List;
import ssafy.project.alkkagi.submission.entity.Algorithm;

public record AlgorithmSearchListResponse (
    List<Algorithm> algorithmList
){

}
