package nawal.enset.ma.analytics.controller;

import nawal.enset.ma.analytics.dto.OrderWindowStats;
import nawal.enset.ma.analytics.stream.OrderAnalyticsUpdates;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Validated
@RestController
@RequestMapping("/analytics/orders")
public class AnalyticsController {
    private final OrderAnalyticsUpdates updates;
    public AnalyticsController(OrderAnalyticsUpdates updates) { this.updates = updates; }

    @GetMapping("/windows")
    public List<OrderWindowStats> windows(@RequestParam(defaultValue = "20") @Min(1) @Max(500) int limit) {
        return updates.latest(limit);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() { return updates.subscribe(); }
}
