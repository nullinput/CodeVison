package com.newland.psot.model.aider;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventModel {
    private Event event;
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Event {
        private String code;
        private String eventName;
        private String eventZhName;
        private String methodName;
        private List<Api> api;
        private List<CallMethod> callMethods;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Api {
        private String code;
        private String name;
        private String url;
        private String sceneCode;
        private String componentPath;
        public String getCode() {
            return UUID.randomUUID().toString().replace("-", "");
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CallMethod {
        private String code;
        private String componentPath;
        private String componentZhName;
        private String methodName;
        private List<CallMethod> callMethods;
        private List<Api> api;
        public String getCode() {
            return UUID.randomUUID().toString().replace("-", "");
        }
    }
}
