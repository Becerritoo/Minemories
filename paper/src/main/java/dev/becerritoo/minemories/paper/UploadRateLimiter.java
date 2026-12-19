package dev.becerritoo.minemories.paper;

import java.time.Clock;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 对客户端上传和服务端代拍共用的个人冷却与全服滑动时间窗口进行计数。 */
final class UploadRateLimiter {
    private final Map<UUID, Long> lastByPlayer = new HashMap<>();
    private final ArrayDeque<Long> globalUploads = new ArrayDeque<>();
    private final Clock clock;

    UploadRateLimiter() {
        this(Clock.systemUTC());
    }

    UploadRateLimiter(Clock clock) {
        this.clock = clock;
    }

    synchronized Result acquire(UUID playerId, boolean bypassCooldown, int cooldownSeconds, int globalPerMinute) {
        return acquire(playerId, bypassCooldown, cooldownSeconds, globalPerMinute, 1);
    }

    synchronized Result acquire(UUID playerId, boolean bypassCooldown, int cooldownSeconds, int globalPerMinute, int frames) {
        if (frames < 1) throw new IllegalArgumentException("无效帧数");
        long now = clock.millis();
        long cutoff = now - 60_000L;
        while (!globalUploads.isEmpty() && globalUploads.peekFirst() <= cutoff) {
            globalUploads.removeFirst();
        }
        if (frames > globalPerMinute - globalUploads.size()) {
            return new Result(false, "服务器已达到每分钟拍摄上限");
        }
        long last = lastByPlayer.getOrDefault(playerId, Long.MIN_VALUE / 2);
        long remaining = cooldownSeconds * 1000L - (now - last);
        if (!bypassCooldown && remaining > 0) {
            return new Result(false, "请等待 " + ((remaining + 999) / 1000) + " 秒后再次拍摄");
        }
        lastByPlayer.put(playerId, now);
        for (int i = 0; i < frames; i++) globalUploads.addLast(now);
        return new Result(true, "");
    }

    record Result(boolean allowed, String reason) {
    }
}
