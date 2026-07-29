package cn.caijiajia.fundcore.dockingmigration.service;

import cn.caijiajia.fundcore.dockingmigration.MigrationConfigs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @desc ：灰度 检查器
 * @auth ：majc
 * @date ：2023/3/17
 **/
@Slf4j
@Component
public class NjcbGrayChecker {

    private final static String GRAY_APP = "GRAY_APP";

    @Autowired
    private MigrationConfigs migrationConfigs;


    public boolean checkGrayIncomeNotify() {
        try {
            Map<String, String> njcbDockingGrayConf = migrationConfigs.getNjcbDockingGrayConf();
            if (!njcbDockingGrayConf.containsKey(GRAY_APP)) {
                return false;
            }
            if ("fundcore".equals(njcbDockingGrayConf.get(GRAY_APP))) {
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

}
