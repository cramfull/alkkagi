package ssafy.project.alkkagi.submission.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ssafy.project.alkkagi.submission.entity.Algorithm;
import ssafy.project.alkkagi.submission.entity.AlgorithmKeyword;
import ssafy.project.alkkagi.submission.repository.AlgorithmMapper;
import ssafy.project.alkkagi.submission.service.AlgorithmService;

@Service
@RequiredArgsConstructor
public class AlgorithmServiceImpl implements AlgorithmService {

    private final AlgorithmMapper algorithmMapper;

    @Override
    public List<Algorithm> getAlgorithm(String keyword) {
        List<String> dbNameList = AlgorithmKeyword.findAll(keyword);
        if (dbNameList.isEmpty()) {
            return List.of();
        }
        return algorithmMapper.getAlgorithm(dbNameList);
    }
}
