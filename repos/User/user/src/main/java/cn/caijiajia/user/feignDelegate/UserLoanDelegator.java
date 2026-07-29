package cn.caijiajia.user.feignDelegate;

import cn.caijiajia.user.common.req.DeviceInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author zhangjiwei
 * @date 2019/8/1
 */
@Component
public class UserLoanDelegator {

    @Autowired
    private UserLoanFeignDelegator userLoanFeignDelegator;

    public void createLatteUser(String uid, String mobile, DeviceInfo deviceInfo) {

        Map<String, Object> params = Maps.newHashMap();

        if (deviceInfo != null) {
            params.putAll((JSONObject) JSON.toJSON(deviceInfo));
        }

        // 注：下述参数放入map的顺序要在上面语句之后，避免被覆盖
        params.put("uid", uid);
        params.put("mobile", mobile);

//        userLoanFeignDelegator.createLatteUser(params);
    }

    public void latteLogin(String uid, String mobile, DeviceInfo deviceInfo) {

        Map<String, Object> params = Maps.newHashMap();

        if (deviceInfo != null) {
            params.putAll((JSONObject) JSON.toJSON(deviceInfo));
        }

        // 注：下述参数放入map的顺序要在上面语句之后，避免被覆盖
        params.put("uid", uid);
        params.put("mobile", mobile);

        userLoanFeignDelegator.latteLogin(params);

    }
}
