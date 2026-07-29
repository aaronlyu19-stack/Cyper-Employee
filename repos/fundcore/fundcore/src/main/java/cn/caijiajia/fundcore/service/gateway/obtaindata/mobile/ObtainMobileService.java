package cn.caijiajia.fundcore.service.gateway.obtaindata.mobile;

import cn.caijiajia.fundcore.feign.obtiandata.resp.mobile.MobileInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 卡取数
 *
 * @Author wangjingyuan
 * @Date 2019-06-21 14:23
 * @Version 1.0
 **/
@Slf4j
@Service
@Deprecated
public class ObtainMobileService {

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    /**
     * 获取卡信息
     *
     * @param phoneNo
     * @return
     */
    public MobileInfoResp getMobileInfo(String phoneNo ,String label) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("mobile", phoneNo);
            JSON json = obtainDataAdaptor.obtainData(label, params);
            JSONObject jsonObj = (JSONObject) ((JSONObject) json).get(label);
            return JSONObject.parseObject(JSONObject.toJSONString(jsonObj), MobileInfoResp.class);
        } catch (Exception e) {
            log.warn("获取手机号信息失败", e);
            return null;
        }
    }
}
