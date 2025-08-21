package com.newland.psot.model.aider;

import lombok.Data;

import java.util.List;

@Data
public class AiderApiModel {

    private List<Apis> apis;

    @Data
    public static class Apis{
        private String url;
        private String apiName;
        private String apiZhName;
        private String sceneCode;
    }
}
