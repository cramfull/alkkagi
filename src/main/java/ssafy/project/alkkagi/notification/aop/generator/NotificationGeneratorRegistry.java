package ssafy.project.alkkagi.notification.aop.generator;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import ssafy.project.alkkagi.notification.entity.NotificationType;

@Component
public class NotificationGeneratorRegistry {

    private final Map<NotificationType, NotificationGenerator> map;

    public NotificationGeneratorRegistry(List<NotificationGenerator> generators) {
        this.map = generators.stream()
            .collect(java.util.stream.Collectors.toMap(
                NotificationGenerator::supports,
                g -> g,
                (a, b) -> {
                    throw new IllegalStateException(
                        "타입에 중복된 제네레이터가 존재합니다. : " + a.supports()
                    );
                }
            ));
    }

    public NotificationGenerator get(NotificationType type) {
        NotificationGenerator g = map.get(type);
        if (g == null) throw new IllegalArgumentException("타입에 알맞은 제네레이터가 없습니다. : " + type);
        return g;
    }
}
