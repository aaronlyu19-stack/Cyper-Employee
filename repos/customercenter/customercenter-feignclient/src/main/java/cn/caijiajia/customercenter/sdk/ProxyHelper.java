package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.customercenter.base.enums.LogMonitorKeyEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.sdk.config.CustomerFeignClientConfig;
import cn.caijiajia.customercenter.sdk.logmonitor.CustomerLogMonitorService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 代理协助类
 *
 * @author 付晓飞
 * @date 2024/7/18 下午5:29
 */
@Slf4j
class ProxyHelper {

    private static final ThreadPoolTaskExecutor executorService;

    private static final String SYSTEM_EXC_FAIL = "SYSTEM_EXC_FAIL";

    private static final String REQUEST_FAIL = "REQUEST_FAIL";

    protected static final String SDK_FLAG = "customercenter-sdk";

    private static final CustomerFeignClientConfig customerFeignClientConfig;

    private static final CustomerLogMonitorService logMonitorService;

    static {
        customerFeignClientConfig = SpringBeanUtil.getBean(CustomerFeignClientConfig.class);
        logMonitorService = SpringBeanUtil.getBean(CustomerLogMonitorService.class);
        executorService = (ThreadPoolTaskExecutor) SpringBeanUtil.getBean("sdkExecutorService");
    }

    /**
     * 处理写请求，根据配置决定是调用原请求还是新客户中心请求，并根据灰度配置决定是否进行双写。
     *
     * @param originalRequest 原始请求的供应商，用于获取不经过灰度处理的请求结果。
     * @param customerRequest 客户请求的函数，用于处理经过灰度处理的请求。
     * @param feignConfigName Feign配置的名称，用于查找灰度配置。
     * @param grayKey         灰度的键，用于判断是否应该进行灰度处理。
     * @param <T>             请求和返回值的类型。
     * @return 根据配置和灰度规则处理后的请求结果。
     */
    protected static <T> T handleRequest(Supplier<T> originalRequest,
                                         Function<T, T> customerRequest,
                                         String feignConfigName,
                                         String grayKey,
                                         LogMonitorKeyEnum logMonitorKey) {
        CustomerFeignClientConfig.FeignClientConfig feignClientConfig = customerFeignClientConfig.getFeignClientConfigs().get(feignConfigName);
        T result;
        if (feignClientConfig == null || !feignClientConfig.isWriteGray(grayKey)) {
            log.debug("客户中心-进入sdk执行,{},{}", grayKey, feignConfigName);
            // 1. 未配置灰度或写灰度外，调用原来的接口
            result = originalRequest.get();
            final Map<String, Object> paramsMap = ParameterThreadLocal.getAllParamsMap();
            // 判断接口是否正常，正常才会调用双写
            try {
                // 2. 双写灰度内，调用新的接口
                if (feignClientConfig != null && feignClientConfig.isDoubleWriteGray(grayKey)) {
                    // 新接口异步请求
                    handleRequestAsy(() -> {
                        try {
                            buildParameterThreadLocal(paramsMap);
                            log.debug("异步执行双写，灰度键：{}, 原请求结果：{}", grayKey, JSON.toJSON(result));
                            T t = customerRequest.apply(result);
                            if (t instanceof ResponseData && ((ResponseData<?>) t).isFail()) {
                                logMonitorService.doubleWriteErrMsg(logMonitorKey, grayKey, REQUEST_FAIL, ((ResponseData<?>) t).getMessage());
                            }
                            return t;
                        } catch (Exception e) {
                            LogUtil.warn("双写异常", "doubleWrite", e, grayKey);
                            String message = e.getMessage();
                            logMonitorService.doubleWriteErrMsg(logMonitorKey, grayKey, SYSTEM_EXC_FAIL, "请求异常：" + message);
                        }
                        return result;
                    });
                }
            } catch (Exception ex) {
                // 任务提交异常日志打印
                LogUtil.warn("双写任务提交异常", "doubleWrite", ex, grayKey);
            }
        } else {
            // 3. 写灰度外进行新接口请求
            result = customerRequest.apply(null);
        }
        return result;
    }

    /**
     * 处理读请求，根据配置决定是调用原应用还是新客户中心
     *
     * @param originalRequest 调用原系统的请求
     * @param customerRequest 调用客户中心的请求
     * @param feignConfigName Feign配置的名称，用于查找灰度配置。
     * @param grayKey         灰度的键，用于判断是否应该进行灰度处理。
     * @param <T>             请求和返回值的类型。
     * @return 读原系统或者客户中心的返回信息
     */
    protected static <T> T handleReadRequest(Supplier<T> originalRequest,
                                             Supplier<T> customerRequest,
                                             String feignConfigName,
                                             String grayKey) {
        log.debug("客户中心-进入读sdk执行,{},{}", grayKey, feignConfigName);
        logMonitorService.recordApplicationName(feignConfigName);
        String subEnv = ParameterThreadLocal.getSubEnv();
        ParameterThreadLocal.setSubEnv(SDK_FLAG);
        CustomerFeignClientConfig.FeignClientConfig feignClientConfig = customerFeignClientConfig.getFeignClientConfigs().get(feignConfigName);
        T result;
        if (feignClientConfig != null && feignClientConfig.isAllGray()) {
            // 1. 全部灰度内，调用新的接口
            result = customerRequest.get();
        } else if (StringUtils.isBlank(grayKey) || feignClientConfig == null || !feignClientConfig.isWriteGray(grayKey)) {
            // 2. 未配置灰度或写灰度外，调用原来的接口
            result = originalRequest.get();
        } else {
            // 3. 灰度内进行新接口请求
            result = customerRequest.get();
        }
        ParameterThreadLocal.setSubEnv(subEnv);
        log.debug("客户中心读sdk执行结果：{},{},{}", grayKey, feignConfigName, JSON.toJSONString(result));
        return result;
    }

    /**
     * 处理读请求，根据配置决定是调用原应用还是新客户中心
     *
     * @param originalRequest 调用原系统的请求
     * @param customerRequest 调用客户中心的请求
     * @param feignConfigName Feign配置的名称，用于查找灰度配置。
     * @param grayKeyGet      灰度的键，用于判断是否应该进行灰度处理。
     * @param <T>             请求和返回值的类型。
     * @return 读原系统或者客户中心的返回信息
     */
    protected static <T> T handleReadRequestWithoutKey(Supplier<T> originalRequest,
                                                       Supplier<T> customerRequest,
                                                       String feignConfigName,
                                                       Supplier<String> grayKeyGet) {
        log.debug("客户中心-进入读sdk执行,{}", feignConfigName);
        return customerRequest.get();
    }


    /**
     * 客户中心读接口返回数据解析，提取data
     *
     * @param t   客户中心读接口返回数据
     * @param <T> 返回值类型
     * @return 提取出来的具体data
     */
    protected static <T> T analysisCcResp(ResponseData<T> t) {
        if (t.isFail()) {
            throw new CjjClientException(t.getCode(), t.getMessage());
        }
        return t.getData();
    }

    /**
     * 构建上下文参数
     *
     * @param paramsMap 参数
     */
    private static void buildParameterThreadLocal(Map<String, Object> paramsMap) {
        ParameterThreadLocal.setUid((String) paramsMap.get(ParameterThreadLocal.PARAM_UID));
        ParameterThreadLocal.setRequester((String) paramsMap.get(ParameterThreadLocal.PARAM_REQUESTER));
        ParameterThreadLocal.setRequestId((String) paramsMap.get(ParameterThreadLocal.PARAM_REQUEST_ID));
        ParameterThreadLocal.setRequestChannel((String) paramsMap.get(ParameterThreadLocal.PARAM_REQUEST_CHANNEL));
        ParameterThreadLocal.setOs((String) paramsMap.get(ParameterThreadLocal.PARAM_OS));
        ParameterThreadLocal.setIv((Integer) paramsMap.get(ParameterThreadLocal.PARAM_IV));
        ParameterThreadLocal.setCjjId((String) paramsMap.get(ParameterThreadLocal.PARAM_CJJ_ID));
        ParameterThreadLocal.setSessionId((String) paramsMap.get(ParameterThreadLocal.PARAM_SESSION_ID));
        ParameterThreadLocal.setToken((String) paramsMap.get(ParameterThreadLocal.PARAM_TOKEN));
        ParameterThreadLocal.setSign((String) paramsMap.get(ParameterThreadLocal.PARAM_SIGN));
        ParameterThreadLocal.setTimestamp((Long) paramsMap.get(ParameterThreadLocal.PARAM_TIMESTAMP));
        ParameterThreadLocal.setRemoteAddr((String) paramsMap.get(ParameterThreadLocal.PARAM_REMOTE_ADDR));
        ParameterThreadLocal.setTrackingCampaign((String) paramsMap.get(ParameterThreadLocal.PARAM_TRACKING_CAMPAIGN));
        ParameterThreadLocal.setName((String) paramsMap.get(ParameterThreadLocal.PARAM_NAME));
        ParameterThreadLocal.setEnterprise((String) paramsMap.get(ParameterThreadLocal.PARAM_ENTERPRISE));
        ParameterThreadLocal.setSubEnv((String) paramsMap.get(ParameterThreadLocal.PARAM_SUB_ENV));
        ParameterThreadLocal.setExtendedVersion((Integer) paramsMap.get(ParameterThreadLocal.PARAM_EXTENDED_VERSION));
        ParameterThreadLocal.setPhoneOSVerson((String) paramsMap.get(ParameterThreadLocal.PARAM_PHONE_OS_VERSION));
        ParameterThreadLocal.setApplyVersion((Integer) paramsMap.get(ParameterThreadLocal.PARAM_APPLY_VERSION));
        ParameterThreadLocal.setBorrowVersion((Integer) paramsMap.get(ParameterThreadLocal.PARAM_BORROW_VERSION));
        ParameterThreadLocal.setDcpVersion((Integer) paramsMap.get(ParameterThreadLocal.PARAM_DCP_VERSION));
        ParameterThreadLocal.setAppMarket((String) paramsMap.get(ParameterThreadLocal.PARAM_APP_MARKET));
        ParameterThreadLocal.setProcessLifeId((String) paramsMap.get(ParameterThreadLocal.PROCESS_LIFE_ID));
        ParameterThreadLocal.setCorrelationId((String) paramsMap.get(ParameterThreadLocal.CORRELATION_ID));
        ParameterThreadLocal.setUserflowId((String) paramsMap.get(ParameterThreadLocal.USER_FLOW_ID));
        ParameterThreadLocal.setViewId((String) paramsMap.get(ParameterThreadLocal.VIEW_ID));
    }

    /**
     * 异步执行
     *
     * @param supplier 请求数据的供应商，用于提供需要发送的请求数据。
     * @param <T>      返回数据的类型，通过泛型参数指定，以便于类型安全的返回结果。
     */
    protected static <T> void handleRequestAsy(Supplier<T> supplier) {
        executorService.execute(supplier::get);
    }
}
