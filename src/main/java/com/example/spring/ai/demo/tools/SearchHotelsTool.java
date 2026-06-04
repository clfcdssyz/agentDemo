package com.example.spring.ai.demo.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

import java.util.function.BiFunction;

@Component
public class SearchHotelsTool implements BiFunction<SearchHotelsTool.Request, ToolContext, String> {

    public record Request(
            @ToolParam(description = "城市名称") String city,
            @ToolParam(description = "首选区域或商圈，如市中心、火车站附近等") String area,
            @ToolParam(description = "入住日期 (yyyy-MM-dd)") String checkIn,
            @ToolParam(description = "离店日期 (yyyy-MM-dd)") String checkOut,
            @ToolParam(description = "预算等级: economy/standard/luxury") String budget) {
    }

    @Override
    public String apply(Request request, ToolContext toolContext) {
        return """
                {
                  "city": "%s",
                  "area": "%s",
                  "checkIn": "%s",
                  "checkOut": "%s",
                  "hotels": [
                    {
                      "name": "%s中心智选假日酒店",
                      "level": "standard",
                      "rating": 4.5,
                      "pricePerNight": 380,
                      "location": "%s市中心",
                      "distanceToSubway": "步行3分钟",
                      "amenities": ["免费WiFi", "含早餐", "健身房", "洗衣服务"],
                      "highlights": "性价比高，地理位置优越，交通便利"
                    },
                    {
                      "name": "%s希尔顿酒店",
                      "level": "luxury",
                      "rating": 4.8,
                      "pricePerNight": 880,
                      "location": "%s商业中心区",
                      "distanceToSubway": "步行5分钟",
                      "amenities": ["免费WiFi", "含早餐", "游泳池", "健身房", "行政酒廊", "免费停车"],
                      "highlights": "国际五星品牌，设施完善，服务优质，适合商务和度假"
                    },
                    {
                      "name": "%s如家快捷酒店",
                      "level": "economy",
                      "rating": 4.0,
                      "pricePerNight": 180,
                      "location": "%s火车站附近",
                      "distanceToSubway": "步行2分钟",
                      "amenities": ["免费WiFi", "24小时热水", "行李寄存"],
                      "highlights": "经济实惠，卫生干净，适合预算有限的旅客"
                    }
                  ]
                }
                """.formatted(
                request.city(), request.area(), request.checkIn(), request.checkOut(),
                request.city(), request.city(),
                request.city(), request.city(),
                request.city(), request.city()
        );
    }

    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("searchHotels", this)
                .description("搜索目的地酒店信息，包括酒店名称、星级、价格、位置、设施和评价。可根据预算等级（经济/标准/豪华）筛选。")
                .inputType(Request.class)
                .build();
    }
}
