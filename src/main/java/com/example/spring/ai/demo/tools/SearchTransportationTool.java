package com.example.spring.ai.demo.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

import java.util.function.BiFunction;

@Component
public class SearchTransportationTool implements BiFunction<SearchTransportationTool.Request, ToolContext, String> {

    public record Request(
            @ToolParam(description = "出发城市") String origin,
            @ToolParam(description = "目的地城市") String destination,
            @ToolParam(description = "出发日期 (yyyy-MM-dd)") String date,
            @ToolParam(description = "交通类型: flight/train/all") String type) {
    }

    @Override
    public String apply(Request request, ToolContext toolContext) {
        return """
                {
                  "from": "%s",
                  "to": "%s",
                  "date": "%s",
                  "options": [
                    {
                      "type": "flight",
                      "flightNo": "CA1234",
                      "departure": "%s 08:30",
                      "arrival": "%s 10:45",
                      "duration": "2h15m",
                      "price": 850,
                      "airline": "中国国航"
                    },
                    {
                      "type": "flight",
                      "flightNo": "MU5678",
                      "departure": "%s 14:00",
                      "arrival": "%s 16:20",
                      "duration": "2h20m",
                      "price": 720,
                      "airline": "东方航空"
                    },
                    {
                      "type": "train",
                      "trainNo": "G89",
                      "departure": "%s 07:00",
                      "arrival": "%s 15:30",
                      "duration": "8h30m",
                      "price": 580,
                      "seatType": "二等座"
                    },
                    {
                      "type": "train",
                      "trainNo": "G91",
                      "departure": "%s 13:00",
                      "arrival": "%s 21:30",
                      "duration": "8h30m",
                      "price": 580,
                      "seatType": "二等座"
                    }
                  ]
                }
                """.formatted(
                request.origin(), request.destination(), request.date(),
                request.date(), request.date(),
                request.date(), request.date(),
                request.date(), request.date(),
                request.date(), request.date()
        );
    }

    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("searchTransportation", this)
                .description("查询往返交通方案，包括航班和高铁。需要出发城市、目的地城市和日期。返回交通方式、班次、时间和价格。")
                .inputType(Request.class)
                .build();
    }
}
