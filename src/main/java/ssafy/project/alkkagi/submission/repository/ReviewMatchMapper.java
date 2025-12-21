package ssafy.project.alkkagi.submission.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import ssafy.project.alkkagi.submission.entity.ReviewMatch;

// C R D
@Mapper
public interface ReviewMatchMapper {

    void saveAll(List<ReviewMatch> reviewMatchList);

}
