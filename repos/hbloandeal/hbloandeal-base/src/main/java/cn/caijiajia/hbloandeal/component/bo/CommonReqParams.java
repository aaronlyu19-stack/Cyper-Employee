package cn.caijiajia.hbloandeal.component.bo;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @author Terry
 * @date 2019/11/8
 */
@Slf4j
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

    // 子环境
    private String subEnv;
    // 离线包：客户端首页、发现页版本
    private Integer extendedVersion;
    // 离线包：申请进业务版本
    private Integer applyVersion;
    // 离线包：借款业务版本
    private Integer borrowVersion;
    // 离线包：DCP业务版本
    private Integer dcpVersion;
    // APP手机操作系统
    private String phoneOSVersion;
    // APP应用市场
    private String appMarket;

    private String processLifeId;
    private String correlationId;
    private String userflowId;
    private String viewId;
    private String actionId;




    public static CommonReqParams newInstanceCurrentThread() {
        Map<String, Object> paramsMap = ParameterThreadLocal.getAllParamsMap();
        return JSON.toJavaObject(new JSONObject(paramsMap), CommonReqParams.class);
    }

    public void applyToCurrentThread() {
        try{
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
            // 以下20230817新增
            ParameterThreadLocal.setSubEnv(subEnv);
            ParameterThreadLocal.setExtendedVersion(extendedVersion);
            ParameterThreadLocal.setApplyVersion(applyVersion);
            ParameterThreadLocal.setBorrowVersion(borrowVersion);
            ParameterThreadLocal.setDcpVersion(dcpVersion);
            ParameterThreadLocal.setPhoneOSVerson(phoneOSVersion);
            ParameterThreadLocal.setAppMarket(appMarket);
            ParameterThreadLocal.setProcessLifeId(processLifeId);
            ParameterThreadLocal.setCorrelationId(correlationId);
            ParameterThreadLocal.setUserflowId(userflowId);
            ParameterThreadLocal.setViewId(viewId);
            ParameterThreadLocal.setActionId(actionId);
        }catch (Exception e){
            log.error("applyToCurrentThread error",e);
        }
    }
}
