package ssafy.project.alkkagi.commons.constant;

public class Constant {

    public static final String SECURITY_WARN_TEMPLATE =
            "🚨 *비정상적 권한 접근 탐지*\n" +
                    "> • *User ID*: `%d` (%s)\n" +
                    "> • *Client IP*: `%s` \n" +
                    "> • *Action*: `%s 시도`";

    // 캠페인 썸네일 기본 이미지 상수
    public static final String DEFAULT_THUMBNAIL_IMAGE_URL = "https://d3ud9ocg2cusae.cloudfront.net/alkkagi/5/28779c64-0787-4a82-b6c1-c02ccf74586c.jpeg";

    // 사용자 썸네일 기본 이미지 상수
    public static final String DEFAULT_USER_IMAGE_URL = "https://d3ud9ocg2cusae.cloudfront.net/files/8/0f3b175d-1d3f-4b70-8438-5466f154a0b6.png";

    // 캠페인 정원 제한 상수
    public static final Long LIMIT_CAMPAIGN_CAPACITY = 100L;

    // 캠페인 페널티 기본 카운트 값
    public static final Long DEFAULT_PENALTY_COUNT = 0L;

    // 검색 내용 길이제한
    public static final Long SEARCH_CONTENT_LIMIT = 20L;

    // 검색어 특수문자 제한
    public static final String INVALID_SEARCH_CONTENT = "^[a-zA-Z0-9가-힣@._-]+$";

    // 초기 제출 viewCount 값
    public static final Long DEFAULT_VIEWCOUNT_VALUE = 0L;

    public static final Long AUTH_CODE_EXPIRATION = 5 * 60L; // 5bun

}
