package com.example.spring.ai.demo.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

import java.util.function.BiFunction;

@Component
public class SearchAttractionsTool implements BiFunction<SearchAttractionsTool.Request, ToolContext, String> {

    public record Request(
            @ToolParam(description = "目的地城市名称") String city,
            @ToolParam(description = "景点类型偏好: nature/culture/food/shopping/all") String category,
            @ToolParam(description = "返回结果数量上限，默认5") Integer limit) {
    }

    @Override
    public String apply(Request request, ToolContext toolContext) {
        int limit = request.limit() != null ? request.limit() : 5;

        return """
                {
                  "city": "%s",
                  "attractions": [
                    {
                      "name": "%s故宫",
                      "category": "culture",
                      "rating": 4.8,
                      "price": 60,
                      "openTime": "08:30-17:00",
                      "duration": "3-4小时",
                      "description": "世界文化遗产，中国最大的古代宫殿建筑群，珍藏大量文物。"
                    },
                    {
                      "name": "%s人民公园",
                      "category": "nature",
                      "rating": 4.5,
                      "price": 0,
                      "openTime": "06:00-22:00",
                      "duration": "1-2小时",
                      "description": "市中心大型公园，环境优美，适合散步和休闲，春季有花展。"
                    },
                    {
                      "name": "%s博物馆",
                      "category": "culture",
                      "rating": 4.7,
                      "price": 0,
                      "openTime": "09:00-17:00（周一闭馆）",
                      "duration": "2-3小时",
                      "description": "国家一级博物馆，馆藏丰富，展示了当地悠久的历史文化。"
                    },
                    {
                      "name": "%s美食街",
                      "category": "food",
                      "rating": 4.6,
                      "price": 0,
                      "openTime": "10:00-23:00",
                      "duration": "1-2小时",
                      "description": "当地著名小吃一条街，汇聚各种地道美食，是游客必打卡的美食天堂。"
                    },
                    {
                      "name": "%s山风景区",
                      "category": "nature",
                      "rating": 4.6,
                      "price": 80,
                      "openTime": "07:00-18:00",
                      "duration": "4-5小时",
                      "description": "国家级风景名胜区，山清水秀，适合登山和摄影，山顶可俯瞰全城。"
                    }
                  ]
                }
                """.formatted(request.city(), request.city(), request.city(), request.city(), request.city(), request.city());
    }

    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("searchAttractions", this)
                .description("搜索目的地城市的热门景点。返回景点名称、评分、门票价格、开放时间、建议游玩时长和简要介绍。可根据类型偏好筛选（自然风光/人文历史/美食/购物）。")
                .inputType(Request.class)
                .build();
    }
}
