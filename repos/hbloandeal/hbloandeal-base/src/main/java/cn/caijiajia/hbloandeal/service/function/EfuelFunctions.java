package cn.caijiajia.hbloandeal.service.function;

import cn.caijiajia.hbloandeal.delegator.EfuelFeignClient;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.function
 * @date:2020/6/23
 **/
@Component
@Slf4j
public class EfuelFunctions {

    @Autowired
    private EfuelFeignClient efuelFeignClient;

    private static final String TAG_IDENTIFIER_TYPE = "UID";

    /**
     * 北斗标签判断
     *
     * @param uid
     * @param tagIds
     * @return
     */
    public boolean userQualified(String uid, String tagIds) {
        Map<String, Object> qualifiedMap = Maps.newHashMap();
        try {
            qualifiedMap = efuelFeignClient.beiDouGrayTag(uid, TAG_IDENTIFIER_TYPE, tagIds);
        } catch (Exception e) {
            log.warn("调用efuel异常，uid:{}", uid);
        }

        if (MapUtils.isEmpty(qualifiedMap)) {
            return false;
        }
        qualifiedMap.remove(TAG_IDENTIFIER_TYPE);
        return MapUtils.isNotEmpty(qualifiedMap);
    }
}
