package com.newland.psot.model.aider;

import lombok.Data;

import java.util.List;

@Data
public class ComImportModel {
    private String name;
    private String zhName;
    private List<ComChild> child;
    @Data
    public static class ComChild{
        private String name;
        private String zhName;
        private String componentImportPath;
    }
}
