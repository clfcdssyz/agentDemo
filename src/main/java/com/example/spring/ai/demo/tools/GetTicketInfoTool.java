package com.example.spring.ai.demo.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

import java.util.function.BiFunction;

@Component
public class GetTicketInfoTool implements BiFunction<GetTicketInfoTool.Request, ToolContext, String> {

    public record Request(
            @ToolParam(description = "景点名称") String attractionName,
            @ToolParam(description = "所在城市") String city) {
    }

    @Override
    public String apply(Request request, ToolContext toolContext) {
        return """
                {
                  "attraction": "%s",
                  "city": "%s",
                  "ticketInfo": {
                    "adultPrice": 60,
                    "studentPrice": 30,
                    "seniorPrice": 30,
                    "childPrice": 0,
                    "freePolicy": "6岁以下或身高1.2米以下儿童免费",
                    "needReservation": true,
                    "reservationAdvice": "建议提前1-3天在官方公众号或携程/美团预约，节假日建议提前一周",
                    "peakSeasonNote": "五一、十一等黄金周期间票源紧张，建议尽早预订",
                    "refundPolicy": "游玩日前一天可免费退票，当天退票收取20%%手续费",
                    "bookingPlatforms": ["携程", "美团", "官方微信公众号", "飞猪"]
                  }
                }
                """.formatted(request.attractionName(), request.city());
    }

    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("getTicketInfo", this)
                .description("查询景点门票信息，包括成人/学生/老人票价、是否需要预约、购票平台、退票政策等。")
                .inputType(Request.class)
                .build();
    }
}
