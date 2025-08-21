package com.newland.psot.model.aider;

import lombok.Data;

import java.util.List;

@Data
public class BaseAiderModel<T> {
    private T data;
    private String flag;
    private List<String> extraFile;
}


