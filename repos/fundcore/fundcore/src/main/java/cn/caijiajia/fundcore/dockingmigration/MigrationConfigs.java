package cn.caijiajia.fundcore.dockingmigration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 *  @desc  ：迁移配置
 *  @auth  ：majc
 *  @date  ：2023/3/16
 **/
@Getter
@AppConf
public class MigrationConfigs {


    @ConfElement(name = "fundcore_njcbdocking_gray_conf")
    private Map<String, String> njcbDockingGrayConf = new HashMap<>();


}
