package ssafy.project.alkkagi.submission.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ssafy.project.alkkagi.problem.entity.DifficultyType;
import ssafy.project.alkkagi.problem.entity.PlatformType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MySubmissionResponseDto {

    private Long submissionId;

    private String problemTitle;

    // DB에서 Enum 타입이나 String으로 넘어오는 값을 받습니다.
    // 화면에 그대로 뿌릴 거라 String으로 받아도 되고, Enum으로 받아도 됩니다.
    // 여기서는 안전하게 String(혹은 Enum의 name)으로 처리한다고 가정합니다.
    private DifficultyType problemLevel;

    private PlatformType platform;

    private Boolean isSuccess;

    private LocalDateTime createdAt;

    // [핵심] MyBatis가 GROUP_CONCAT으로 합친 문자열("DP,BFS,Stack")을 여기에 담습니다.
    // @JsonIgnore: 이 필드는 프론트엔드한테 보낼 JSON에는 포함시키지 않습니다. (내부용)
    @JsonIgnore
    private String algorithmString;

    // [핵심] 실제 프론트엔드한테 내려줄 리스트 (["DP", "BFS", "Stack"])
    @Builder.Default
    private List<String> algorithmList = new ArrayList<>();

    /**
     * 서비스 단에서 호출하는 메서드
     * algorithmString("DP,BFS") -> algorithmList(["DP", "BFS"]) 변환
     */
    public void convertStringToAlgorithmList() {
        if (this.algorithmString != null && !this.algorithmString.isEmpty()) {
            // 콤마(,)를 기준으로 쪼개서 리스트로 변환
            this.algorithmList = Arrays.asList(this.algorithmString.split(","));
        } else {
            this.algorithmList = new ArrayList<>();
        }
    }
}