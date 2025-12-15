package ssafy.project.alkkagi.submission.service;

import java.util.List;
import ssafy.project.alkkagi.submission.entity.Algorithm;

public interface AlgorithmService {
    List<Algorithm> getAlgorithm(String keyword);
}
