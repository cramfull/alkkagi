package ssafy.project.alkkagi.user.service.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    public void sendEmail(String toEmail, String title, String authCode) {
        MimeMessage message = mailSender.createMimeMessage();

        try {
            // true는 멀티파트 메세지를 사용하겠다는 의미 (HTML 포함 시 필수)
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject(title);

            // HTML 템플릿 생성
            String htmlContent = createHtmlContent(authCode);

            // true는 HTML 형식으로 보내겠다는 의미
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new CustomException("메일 전송 중 오류가 발생했습니다.", ErrorCode.BAD_REQUEST);
        }
    }

    private String createHtmlContent(String authCode) {
        return "<div style='margin: 0; padding: 40px; background-color: #0f172a; font-family: \"Fira Code\", \"JetBrains Mono\", monospace; color: #f8fafc;'>"
                + "  <div style='max-width: 550px; margin: 0 auto; background-color: #1e293b; border: 1px solid #334155; border-radius: 12px; overflow: hidden; box-shadow: 0 10px 25px rgba(0,0,0,0.4);'>"
                + "    "
                + "    <div style='background-color: #0f172a; padding: 15px 20px; border-bottom: 1px solid #334155; display: flex; align-items: center;'>"
                + "      <div style='display: flex; gap: 6px;'>"
                + "        <div style='width: 12px; height: 12px; border-radius: 50%; background-color: #ff5f56;'></div>"
                + "        <div style='width: 12px; height: 12px; border-radius: 50%; background-color: #ffbd2e;'></div>"
                + "        <div style='width: 12px; height: 12px; border-radius: 50%; background-color: #27c93f;'></div>"
                + "      </div>"
                + "      <span style='margin-left: 15px; color: #94a3b8; font-size: 14px;'>alkkagi-auth-v1.sh</span>"
                + "    </div>"
                + "    "
                + "    <div style='padding: 40px;'>"
                + "      <h1 style='color: #38bdf8; margin: 0 0 10px 0; font-size: 24px;'>&gt; Ready to Review?</h1>"
                + "      <p style='color: #94a3b8; font-size: 16px; line-height: 1.6;'>"
                + "        안녕하세요, 개발자님!<br>"
                + "        <span style='color: #f1f5f9; font-weight: bold;'>Alkkagi</span> 캠페인 코드 리뷰 여정에 합류하기 위해 아래의 <span style='color: #fbbf24;'>인증번호</span>을 입력해 주세요."
                + "      </p>"
                + "      "
                + "      "
                + "      <div style='margin: 30px 0; padding: 25px; background-color: #0f172a; border-radius: 8px; border-left: 4px solid #38bdf8; text-align: center;'>"
                + "        <div style='font-size: 42px; font-weight: bold; color: #f8fafc; letter-spacing: 8px; font-family: monospace;'>"
                +           authCode
                + "        </div>"
                + "      </div>"
                + "      "
                + "      <p style='color: #64748b; font-size: 13px; text-align: center;'>"
                + "        // 이 토큰은 5분 뒤에 가비지 컬렉팅(GC) 됩니다.<br>"
                + "        // 만약 본인이 요청하지 않았다면 이 메일을 무시하세요."
                + "      </p>"
                + "    </div>"
                + "    "
                + "    "
                + "    <div style='padding: 20px; background-color: #1e293b; border-top: 1px solid #334155; text-align: center;'>"
                + "      <div style='font-size: 12px; color: #475569;'>"
                + "        <span style='color: #38bdf8;'>●</span> Review <span style='color: #27c93f;'>●</span> Refactor <span style='color: #fbbf24;'>●</span> Win"
                + "      </div>"
                + "      <p style='margin-top: 10px; font-size: 11px; color: #475569;'>© 2025 Alkkagi: The Code Review Game</p>"
                + "    </div>"
                + "  </div>"
                + "</div>";
    }
}
