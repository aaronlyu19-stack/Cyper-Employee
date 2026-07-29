package cn.caijiajia.feecalculator.service;

import cn.caijiajia.feecalculator.common.bo.config.CommonGrayConfig;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 通用灰度服务
 * @description: GrayUtilService
 * @author: zfl
 * @create: 2026-01-09 14:39
 **/
@Component
public class GrayUtilService {

    public static final String PRODUCT_MESSAGE = "PRODUCT_MESSAGE";

    @Autowired
    private Configs configs;

    /*
     * 通用灰度开关
     *
     * @param uid      用户uid
     * @param grayType 灰度类型
     * @return 灰度结果
     */
    public boolean isGray(String uid ,String grayType){
        Map<String, CommonGrayConfig> commonGrayConfigMap = configs.getCommonGrayConfigMap();
        if(MapUtils.isEmpty(commonGrayConfigMap) || Objects.isNull(commonGrayConfigMap.get(grayType))){
            return false;
        }
        return commonGrayConfigMap.get(grayType).isGray(uid);
    }

}
