package com.example.spring.ai.demo.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

import java.util.function.BiFunction;

@Component
public class GetLocalTransportTool implements BiFunction<GetLocalTransportTool.Request, ToolContext, String> {

    public record Request(
            @ToolParam(description = "城市名称") String city) {
    }

    @Override
    public String apply(Request request, ToolContext toolContext) {
        return """
                {
                  "city": "%s",
                  "transportOptions": [
                    {
                      "type": "地铁",
                      "description": "%s地铁线路覆盖主要城区和景点，共12条线路。",
                      "cost": "单程3-9元，一日通票20元/天",
                      "convenience": "最便捷的市内交通工具，高峰期较为拥挤",
                      "tips": "建议下载'%s地铁'App或使用支付宝乘车码，无需购买实体票"
                    },
                    {
                      "type": "公交",
                      "description": "公交线路密集，覆盖几乎所有区域。",
                      "cost": "单程2元",
                      "convenience": "价格最低但速度较慢，堵车时耗时长",
                      "tips": "可使用支付宝或微信乘车码支付"
                    },
                    {
                      "type": "出租车/网约车",
                      "description": "出租车起步价12元（3公里），滴滴等网约车平台发达。",
                      "cost": "起步价12元，每公里2.3元",
                      "convenience": "方便快捷，适合3-4人或携带行李时使用",
                      "tips": "建议使用滴滴出行App，叫车方便且价格透明"
                    },
                    {
                      "type": "共享单车",
                      "description": "美团单车、哈啰单车覆盖全城。",
                      "cost": "1.5元/30分钟",
                      "convenience": "适合短距离出行，绿色环保",
                      "tips": "需停在指定停车区域，否则可能产生调度费"
                    },
                    {
                      "type": "景区直通车",
                      "description": "主要景点间有旅游专线巴士。",
                      "cost": "10-30元/次",
                      "convenience": "直达景区门口，适合一日游或多景点游览",
                      "tips": "可在游客中心或酒店前台咨询预订"
                    }
                  ],
                  "recommendedStrategy": "市内出行建议以地铁为主，配合网约车和共享单车。购买地铁一日通票（20元）最为划算。前往郊区景点建议使用网约车或景区直通车。"
                }
                """.formatted(request.city(), request.city(), request.city());
    }

    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("getLocalTransport", this)
                .description("查询目的地城市的市内交通方案，包括地铁、公交、出租车、共享单车和景区直通车等信息，以及推荐出行策略和费用估算。")
                .inputType(Request.class)
                .build();
    }
}
