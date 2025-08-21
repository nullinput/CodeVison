package com.newland.psot.model.sys;

import lombok.Data;

@Data
public class SysComAndCom {
    private String comName;
    private String comZhName;
    private String comPath;
    private String childComName;
    private String childComZhName;
    private String childPath;
    private String version;
    private String code;
}
