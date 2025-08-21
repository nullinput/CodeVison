package com.newland.psot.model.sys;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_page")
public class SysPage {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String zhName;
    private String path;
    private String routerPath;
    private String version;
    private String activityCode;
    private String code;
}
