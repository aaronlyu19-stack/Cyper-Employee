package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Created by zhangrong on 17/2/8.
 */
@Component
@Slf4j
public class UserApplyInfoDelegator {

    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    public UserApplyInfo getUserApplyInfo(String uid) {
        Map<String, Object> map = applyCollectorFeignClient.user(uid);
        if (MapUtils.isEmpty(map)) {
            return null;
        }
        return JSONObject.parseObject(JSONObject.toJSONString(map),UserApplyInfo.class);
    }

}
