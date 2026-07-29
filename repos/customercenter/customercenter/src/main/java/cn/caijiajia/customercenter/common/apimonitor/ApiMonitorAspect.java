package cn.caijiajia.customercenter.common.apimonitor;

import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * API接口监控切面
 * 
 * @author 付晓飞
 * @date 2025/8/8 11:43
 */
@Aspect
@Order(77)
@Component
public class ApiMonitorAspect {
    
    private static final String CUSTOMER_API_ERR_MONITOR_BIZ_KEY = "cc_lm_api_err_monitor_biz_key";

    /**
     * API 监控切点
     * 标注 {@link ApiMonitor} 将被截获
     */
    @Pointcut("@annotation(apiMonitor)")
    public void annotationAspect(ApiMonitor apiMonitor) {
    }

    /**
     * 监控接口
     *
     * @param joinPoint     切点
     * @param apiMonitor    接口注解
     * @return  接口调用结果
     */
    @Around("annotationAspect(apiMonitor)")
    public Object monitor(ProceedingJoinPoint joinPoint, ApiMonitor apiMonitor) throws Throwable {
        // 注解为空，直接返回
        if (apiMonitor == null) {
            return joinPoint.proceed();
        }
        // 1. 初始化监控数据
        long startTime = System.currentTimeMillis();
        ApiMonitorModel model = new ApiMonitorModel();
        model.setApiName(apiMonitor.apiKey());
        model.setMethodName(joinPoint.getSignature().getName());
        Object result;
        try {
            BaseReq baseReq = getApiParam(joinPoint);
            model.setApiParam(baseReq);
            // 2. 方法执行
            result = joinPoint.proceed();
            // 3. 判断监控数据是否符合要求
            if (baseReq == null || !(result instanceof ResponseData)) {
                return result;
            }
            // 4. 获取接口调用结果
            long apiTime = System.currentTimeMillis() - startTime;
            model.setApiTime(apiTime);
            model.setApiResult((ResponseData<?>) result);
            // 5. 打印接口监控数据
            printApiMonitor(model, null);
        } catch (Throwable throwable) {
            // 6. 获取接口调用异常信息并打印
            printApiMonitor(model, throwable);
            // 7. 抛出异常
            throw throwable;
        }
        // 8. 返回结果
        return result;
    }

    /**
     * 打印接口监控数据
     *
     * @param model  接口监控数据
     */
    private void printApiMonitor(ApiMonitorModel model, Throwable throwable) {
        if (throwable == null && (model.getApiResult() == null || model.getApiResult().isSuccess())) {
            return;
        }
        JSONObject jsonObject = new JSONObject();
        // 接口信息
        jsonObject.put("apiName", model.getApiName());
        jsonObject.put("methodName", model.getMethodName());
        if (model.getApiParam() != null) {
            // 接口参数信息
            jsonObject.put("channel", model.getApiParam().getChannel());
            jsonObject.put("scene", model.getApiParam().getScene());
            jsonObject.put("uid", model.getApiParam().getUid());
            jsonObject.put("bizSerial", model.getApiParam().getBizSerial());
        }
        if (model.getApiResult() != null) {
            // 接口调用结果信息
            jsonObject.put("resultCode", model.getApiResult().getCode());
            jsonObject.put("resultMsg", model.getApiResult().getMessage());
        }
        if (throwable != null) {
            // 接口调用异常信息
            jsonObject.put("resultMsg", throwable.getMessage());
        }
        // 请求者信息
        jsonObject.put("requester", ParameterThreadLocal.getRequester());
        // 接口耗时
        jsonObject.put("apiTime", model.getApiTime());
        // 打印接口监控数据
        MetricsLogger.logJson(CUSTOMER_API_ERR_MONITOR_BIZ_KEY, jsonObject.toJSONString());
    }

    /**
     * 获取接口参数
     *
     * @param joinPoint     切点
     * @return  接口参数
     */
    private BaseReq getApiParam(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof BaseReq) {
                return (BaseReq) arg;
            }
        }
        return null;
    }

    /**
     * 接口监控数据模型实体
     */
    @Getter
    private static class ApiMonitorModel {

        /**
         * 获取接口名称
         */
        @Setter
        private String apiName;

        /**
         * 接口调用方法名称
         */
        @Setter
        private String methodName;

        /**
         * 接口参数
         */
        private BaseReq apiParam;

        /**
         * 获取接口耗时
         */
        @Setter
        private long apiTime;

        /**
         * 获取接口调用结果
         */
        private ResponseData<?> apiResult;

        /**
         * 接口调用异常信息
         */
        @Setter
        private String errMsg;

        /**
         * 设置接口参数
         * @param apiParam 接口参数
         */
        public void setApiParam(BaseReq apiParam) {
            if (apiParam == null) {
                return;
            }
            this.apiParam = new BaseReq(apiParam.getUid(),
                    apiParam.getCustomerNo(),
                    apiParam.getScene(),
                    apiParam.getBizSerial(),
                    apiParam.getChannel(),
                    apiParam.getReason());
        }

        /**
         * 设置接口调用结果
         * @param apiResult  接口调用结果
         */
        public <T> void setApiResult(ResponseData<T> apiResult) {
            this.apiResult = new ResponseData<>(apiResult.getCode(), apiResult.getMessage(), apiResult.canRetry());
        }

    }

}