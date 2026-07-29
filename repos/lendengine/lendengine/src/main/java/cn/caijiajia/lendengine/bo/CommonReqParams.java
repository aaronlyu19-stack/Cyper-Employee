package cn.caijiajia.lendengine.bo;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.Map;

/**
 * 公共参数
 *
 * @author gyk
 * @date 2022/11/17 4:50 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonReqParams {
    private String os;
    private Integer iv;
    private String cjjId;
    private String uid;
    private String sessionId;
    private String token;
    private String requestId;
    private String requestChannel;
    private String requester;
    private Integer currentHop;
    private String sign;
    private Long timestamp;
    private String remoteAddr;
    private String trackingCampaign;
    private String name;
    private String enterprise;

    public static CommonReqParams newInstanceCurrentThread() {
        Map<String, Object> paramsMap = ParameterThreadLocal.getAllParamsMap();
        return JSON.toJavaObject(new JSONObject(paramsMap), CommonReqParams.class);
    }

    public void applyToCurrentThread() {
        ParameterThreadLocal.setOs(os);
        ParameterThreadLocal.setIv(iv);
        ParameterThreadLocal.setCjjId(cjjId);
        ParameterThreadLocal.setUid(uid);
        ParameterThreadLocal.setSessionId(sessionId);
        ParameterThreadLocal.setToken(token);
        ParameterThreadLocal.setRequestId(requestId);
        ParameterThreadLocal.setRequestChannel(requestChannel);
        ParameterThreadLocal.setRequester(requester);
        ParameterThreadLocal.setCurrentHop(currentHop);
        ParameterThreadLocal.setSign(sign);
        ParameterThreadLocal.setTimestamp(timestamp);
        ParameterThreadLocal.setRemoteAddr(remoteAddr);
        ParameterThreadLocal.setTrackingCampaign(trackingCampaign);
        ParameterThreadLocal.setName(name);
        ParameterThreadLocal.setEnterprise(enterprise);
    }
}
