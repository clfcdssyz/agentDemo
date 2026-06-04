package com.example.spring.ai.demo.tools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.function.FunctionToolCallback;

import java.util.function.BiFunction;

public class WeatherForLocationTool implements BiFunction<WeatherForLocationTool.Request, ToolContext, String> {

    public record Request(
            @ToolParam(description = "The city name") String city) {
    }

    @Override
    public String apply(
            Request request,
            ToolContext toolContext) {
        return "It's always sunny in " + request.city() + "!";
    }

    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("getWeatherForLocation", new WeatherForLocationTool())
                .description("Get weather for a given city")
                .inputType(WeatherForLocationTool.Request.class)
                .build();
    }

}
