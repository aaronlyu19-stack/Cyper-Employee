package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.adlink.common.req.DspTraceReq;
import cn.caijiajia.adlink.common.resp.DspClickRecordResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Created by zengxiaojie on 2019/08/05.
 */
@Component
public class AdLinkRpc {

    @Autowired
    private AdLinkDelegator adLinkDelegator;

    public DspClickRecordResp getDspTraceByUidAndAppName(DspTraceReq dspTraceReq) {
        Map<String, String> dspTraceReqMap = Maps.newHashMap();
        dspTraceReqMap.put("uid", dspTraceReq.getUid());
        dspTraceReqMap.put("appName", dspTraceReq.getAppName());
        Map<String, Object> result = adLinkDelegator.dspTrace(dspTraceReqMap);
        if (result != null) {
            return JSON.parseObject(JSON.toJSONString(result), DspClickRecordResp.class);
        }

        return null;

    }
}
