package com.example.spring.ai.demo.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

import java.util.function.BiFunction;

@Component
public class WeatherForLocationTool implements BiFunction<WeatherForLocationTool.Request, ToolContext, String> {

    public record Request(
            @ToolParam(description = "城市名称") String city,
            @ToolParam(description = "查询日期 (yyyy-MM-dd)，不传则返回未来3天天气") String date) {
    }

    @Override
    public String apply(Request request, ToolContext toolContext) {
        String dateStr = request.date() != null ? request.date() : "未来3天";
        return """
                {
                  "city": "%s",
                  "queryDate": "%s",
                  "forecast": [
                    {"date": "2026-06-05", "weather": "晴转多云", "high": 28, "low": 20, "humidity": "55%%", "wind": "东北风2级", "tips": "天气舒适，适合户外活动，建议穿薄外套"},
                    {"date": "2026-06-06", "weather": "多云", "high": 26, "low": 19, "humidity": "60%%", "wind": "东南风1级", "tips": "多云天气，适合出游，带一件薄外套即可"},
                    {"date": "2026-06-07", "weather": "小雨", "high": 24, "low": 18, "humidity": "75%%", "wind": "南风2级", "tips": "有降雨，建议带雨具，安排室内景点或备选方案"}
                  ],
                  "generalAdvice": "%s未来几天天气总体舒适，适合旅行。建议携带薄外套和雨具以防天气变化。"
                }
                """.formatted(request.city(), dateStr, request.city());
    }

    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("getDestinationWeather", this)
                .description("查询目的地城市天气，返回温度、天气状况、湿度和出行建议。可指定日期或查询未来多天预报。")
                .inputType(Request.class)
                .build();
    }
}
