package com.newland.psot.model.sys;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_component")
public class SysCom {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String zhName;
    private String type;
    private String path;
    private String version;
    private String stageCode;
    private String code;
}
