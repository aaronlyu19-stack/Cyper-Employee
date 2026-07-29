package cn.caijiajia.user.utils.parallel;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.threadlocal.RequestThreadLocal;
import com.google.common.collect.Maps;
import org.apache.commons.lang.ArrayUtils;

import java.util.Map;

/**
 * @program: vipship
 * @description: 环境变量工具类
 * @author: chenxinxin
 * @create: 2019-06-21 14:48
 **/
public class ParameterThreadLocalUtils {
    public static final String PARAM_OS = "os";
    public static final String PARAM_IV = "iv";
    public static final String PARAM_CJJ_ID = "cjjId";
    public static final String PARAM_UID = "uid";
    public static final String PARAM_SESSION_ID = "sessionId";
    public static final String PARAM_TOKEN = "token";
    public static final String PARAM_REQUEST_ID = "requestId";
    public static final String PARAM_REQUEST_CHANNEL = "requestChannel";
    public static final String PARAM_REQUESTER = "requester";
    public static final String PARAM_CURRENT_HOP = "currentHop";
    public static final String PARAM_SIGN = "sign";
    public static final String PARAM_TIMESTAMP = "timestamp";
    public static final String PARAM_REMOTE_ADDR = "remoteAddr";
    public static final String PARAM_TRACKING_CAMPAIGN = "trackingCampaign";
    public static final String PARAM_NAME = "name";
    public static final String PARAM_ENTERPRISE = "enterprise";


    public static void setParameterThreadLocal(Map<String, Object> threadLocalMap) {
        ParameterThreadLocal.setUid((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_UID));
        ParameterThreadLocal.setOs((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_OS));
        ParameterThreadLocal.setRequestChannel((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_REQUEST_CHANNEL));
        ParameterThreadLocal.setRequestId((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_REQUEST_ID));
        ParameterThreadLocal.setRemoteAddr((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_REMOTE_ADDR));
        ParameterThreadLocal.setRequester((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_REQUESTER));
        ParameterThreadLocal.setName((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_NAME));
        ParameterThreadLocal.setIv((Integer) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_IV));
        ParameterThreadLocal.setTimestamp((Long) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_TIMESTAMP));
        ParameterThreadLocal.setToken((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_TOKEN));
        ParameterThreadLocal.setCjjId((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_CJJ_ID));
        ParameterThreadLocal.setCurrentHop((Integer) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_CURRENT_HOP));
        ParameterThreadLocal.setEnterprise((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_ENTERPRISE));
        ParameterThreadLocal.setSessionId((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_SESSION_ID));
        ParameterThreadLocal.setSign((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_SIGN));
        ParameterThreadLocal.setTrackingCampaign((String) threadLocalMap.get(ParameterThreadLocalUtils.PARAM_TRACKING_CAMPAIGN));
    }

    public static Map<String, Object> getAllParamsMap() {
        Map<String, Object> result = Maps.newLinkedHashMap();
        result.put("os", ParameterThreadLocal.getOs());
        result.put("iv", ParameterThreadLocal.getIv());
        result.put("cjjId", ParameterThreadLocal.getCjjId());
        result.put("uid", ParameterThreadLocal.getUid());
        result.put("sessionId", ParameterThreadLocal.getSessionId());
        result.put("token", ParameterThreadLocal.getToken());
        result.put("requestId", ParameterThreadLocal.getRequestId());
        result.put("requestChannel", ParameterThreadLocal.getRequestChannel());
        result.put("requester", ParameterThreadLocal.getRequester());
        result.put("currentHop", ParameterThreadLocal.getCurrentHop());
        result.put("sign", ParameterThreadLocal.getSign());
        result.put("timestamp", ParameterThreadLocal.getTimestamp());
        result.put("remoteAddr", ParameterThreadLocal.getRemoteAddr());
        result.put("trackingCampaign", ParameterThreadLocal.getTrackingCampaign());
        result.put("name", ParameterThreadLocal.getName());
        result.put("enterprise", ParameterThreadLocal.getEnterprise());
        return result;
    }

    /**
     * 获取请求参数的值
     * @param name 参数名称
     * @return 参数值
     */
    public static String getRequestParameter(String name) {
        String[] values = RequestThreadLocal.getRequestParameters().get(name);
        return ArrayUtils.isEmpty(values) ? null : values[0];
    }
    /**
     * 获取请求参数中的手机品牌
     * @return 手机品牌
     */
    public static String getBrandName(){
        return getRequestParameter("d_b");
    }
}
