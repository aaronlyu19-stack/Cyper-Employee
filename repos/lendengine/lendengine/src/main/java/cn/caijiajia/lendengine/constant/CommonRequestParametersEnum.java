package cn.caijiajia.lendengine.constant;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import org.apache.commons.collections.MapUtils;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 公参枚举类型
 *
 * @author fuxiaofei
 * at 2022/6/24 10:26 上午
 */
@Getter
public enum CommonRequestParametersEnum {

    OS("p_o", ParameterThreadLocal.PARAM_OS, "操作系统（i - iOS / a - Android / w - Web）"),
    IV("p_i", ParameterThreadLocal.PARAM_IV, "客户端内部版本号"),
    CJJ_ID("p_c", ParameterThreadLocal.PARAM_CJJ_ID, "cjj id"),
    UID("p_u", ParameterThreadLocal.PARAM_UID, "用户uid"),
    SESSION_ID("p_s", ParameterThreadLocal.PARAM_SESSION_ID, "session id"),
    TOKEN("p_t", ParameterThreadLocal.PARAM_TOKEN, "token"),
    OFFLINE_PV("p_v", ParameterThreadLocal.PARAM_EXTENDED_VERSION, "离线包：发现页、首页、我的、进件、会员"),
    OFFLINE_PD("p_d", ParameterThreadLocal.PARAM_DCP_VERSION, "离线包：DCP业务"),
    OFFLINE_PA("p_a", ParameterThreadLocal.PARAM_APPLY_VERSION, "离线包：进件业务"),
    OFFLINE_PB("p_b", ParameterThreadLocal.PARAM_BORROW_VERSION, "borrow 离线包：借款业务 (p_l是app一个常规参数，不采用)"),
    NAME("p_n", ParameterThreadLocal.PARAM_NAME, "用户名字"),
    ENTERPRISE("p_e", ParameterThreadLocal.PARAM_ENTERPRISE, "企业标识：shuhe、zhihe"),
    PM("p_m", ParameterThreadLocal.PARAM_APP_MARKET, "APP应用市场"),

    REQUEST_ID("r_i", ParameterThreadLocal.PARAM_REQUEST_ID, "请求唯一编号"),
    REQUEST_CHANNEL("r_c", ParameterThreadLocal.PARAM_REQUEST_CHANNEL, "请求渠道"),
    REQUESTER("r_e", ParameterThreadLocal.PARAM_REQUESTER, "请求系统，客户端前端同渠道名，服务端为调用系统的名称"),
    TIMESTAMP("r_t", ParameterThreadLocal.PARAM_TIMESTAMP, "请求时间戳，1970后的毫秒数，只有需要验签的接口必须添加"),
    SIGN("r_s", ParameterThreadLocal.PARAM_SIGN, "签名，只有需要验签的接口必须添加"),
    REMOTE_ADDR("r_a", ParameterThreadLocal.PARAM_REMOTE_ADDR, "请求IP地址"),

    TRACKING_CAMPAIGN("t_c", ParameterThreadLocal.PARAM_TRACKING_CAMPAIGN, ""),
    ;

    /**
     * 协议系统需要的公参
     */
    private final static List<CommonRequestParametersEnum> CONTRACT_PARAMETERS;

    static {
        CONTRACT_PARAMETERS = Collections.unmodifiableList(Lists.newArrayList(
                CommonRequestParametersEnum.values()
        ));
    }

    /**
     * 公参中的key
     */
    private String commonParamKey;
    /**
     * ParameterThreadLocal中的key
     */
    private String paramLocalKey;
    /**
     * 描述
     */
    private String dec;

    CommonRequestParametersEnum(String commonParamKey, String paramLocalKey, String dec) {
        this.commonParamKey = commonParamKey;
        this.paramLocalKey = paramLocalKey;
        this.dec = dec;
    }

    public static Map<String, Object> buildContractParams(Map<String, Object> threadLocalParameters) {
        return buildParamsByThreadLocalParams(CONTRACT_PARAMETERS, threadLocalParameters);
    }

    /**
     * 构建需要的公参
     *
     * @param toBuildParams         需要构建的公参
     * @param threadLocalParameters ParametersThreadLocal参数集合
     * @return 构建的公参集合
     */
    public static Map<String, Object> buildParamsByThreadLocalParams(List<CommonRequestParametersEnum> toBuildParams, Map<String, Object> threadLocalParameters) {
        Map<String, Object> result = Maps.newHashMap();
        if (CollectionUtils.isEmpty(toBuildParams)) {
            return result;
        }
        toBuildParams.forEach(x -> {
            Optional<Object> paramValue = getParametersByParamLocalKey(x, threadLocalParameters);
            paramValue.ifPresent(p -> result.put(x.getCommonParamKey(), p));
        });
        return result;
    }

    /**
     * 获取公共参数（通过ParametersThreadLocal的key获取）
     *
     * @param requestParametersEnum 请求参数
     * @return 参数值
     */
    public static Optional<Object> getParametersByParamLocalKey(CommonRequestParametersEnum requestParametersEnum, Map<String, Object> threadLocalParameters) {
        Object result = null;
        if (MapUtils.isNotEmpty(threadLocalParameters)) {
            result = threadLocalParameters.get(requestParametersEnum.getParamLocalKey());
        }
        return Optional.ofNullable(result);
    }

    /**
     * 填充公共参数（通过ParametersThreadLocal的key获取）
     *
     * @param threadLocalParameters 请求参数
     * @return 参数值
     */
    public static void putParametersByParamLocalKey(Map<String, Object> threadLocalParameters) {
        if (MapUtils.isNotEmpty(threadLocalParameters)) {
            ParameterThreadLocal.setUid(MapUtils.getString(threadLocalParameters, CommonRequestParametersEnum.UID.getParamLocalKey()));
            ParameterThreadLocal.setRequestChannel(MapUtils.getString(threadLocalParameters, CommonRequestParametersEnum.REQUEST_CHANNEL.getParamLocalKey()));
            ParameterThreadLocal.setIv(MapUtils.getInteger(threadLocalParameters, CommonRequestParametersEnum.IV.getParamLocalKey()));
            ParameterThreadLocal.setOs(MapUtils.getString(threadLocalParameters, CommonRequestParametersEnum.OS.getParamLocalKey()));
            ParameterThreadLocal.setName(MapUtils.getString(threadLocalParameters, CommonRequestParametersEnum.NAME.getParamLocalKey()));
            ParameterThreadLocal.setAppMarket(MapUtils.getString(threadLocalParameters, CommonRequestParametersEnum.PM.getParamLocalKey()));
            ParameterThreadLocal.setSessionId(MapUtils.getString(threadLocalParameters, CommonRequestParametersEnum.SESSION_ID.getParamLocalKey()));
        }
    }
}