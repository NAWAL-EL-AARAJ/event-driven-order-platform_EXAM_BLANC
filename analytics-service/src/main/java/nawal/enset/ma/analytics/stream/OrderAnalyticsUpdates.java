package nawal.enset.ma.analytics.stream;

import nawal.enset.ma.analytics.dto.OrderWindowStats;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class OrderAnalyticsUpdates {
    private static final int MAX_WINDOWS = 500;
    private final ConcurrentSkipListMap<Long, OrderWindowStats> latest = new ConcurrentSkipListMap<>();
    private final CopyOnWriteArrayList<SseEmitter> subscribers = new CopyOnWriteArrayList<>();

    public void publish(OrderWindowStats stats) {
        latest.put(stats.windowStart().toEpochMilli(), stats);
        while (latest.size() > MAX_WINDOWS) latest.pollFirstEntry();
        for (SseEmitter subscriber : subscribers) {
            try { subscriber.send(SseEmitter.event().name("order-window-stats").data(stats)); }
            catch (Exception exception) { subscribers.remove(subscriber); subscriber.completeWithError(exception); }
        }
    }

    public List<OrderWindowStats> latest(int limit) {
        return latest.descendingMap().values().stream().limit(limit).sorted(Comparator.comparing(OrderWindowStats::windowStart)).toList();
    }

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        subscribers.add(emitter);
        emitter.onCompletion(() -> subscribers.remove(emitter));
        emitter.onTimeout(() -> subscribers.remove(emitter));
        try { emitter.send(SseEmitter.event().name("snapshot").data(latest(20))); }
        catch (Exception exception) { subscribers.remove(emitter); emitter.completeWithError(exception); }
        return emitter;
    }
}
