package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.lend.v4.LendT0Req;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.framework.threadlocal.StatisticsThreadLocal;
import cn.caijiajia.hbloandeal.annotation.AopSlice;
import cn.caijiajia.hbloandeal.common.msg.LendExceptionMsg;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.LendReqClassName;
import cn.caijiajia.hbloandeal.lend.req.*;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.VipLendTrialSchemeReq;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.ConfirmLendV3Req;
import cn.caijiajia.hbloandeal.lend.v3.SecurityLendReq;
import cn.caijiajia.hbloandeal.lend.v3.SecurityPreLendReq;
import cn.caijiajia.hbloandeal.producer.DataAnalysisProducer;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.SensorsDataService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeoutException;

/**
 * AopSliceAspect
 * 切面逻辑
 */
@Slf4j
@Aspect
@Component
public class AopSliceAspect {

    @Autowired
    private DataAnalysisProducer dataAnalysisProducer;

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendRouteResolver lendRouteResolver;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private SensorsDataService sensorsDataService;

    /**
     * 切点
     * 标注 @AopSlice 将被截获
     */
    @Pointcut("@annotation(aopSlice)")
    public void annotationAspect(AopSlice aopSlice) {
    }

    /**
     * 接口监控环绕增强
     *
     * @param joinPoint
     * @return
     * @throws Throwable
     */
    @Around("annotationAspect(aopSlice)")
    public Object doAround(ProceedingJoinPoint joinPoint, AopSlice aopSlice) throws Throwable {
        if (aopSlice == null) {
            return proceed(joinPoint,null);
        }

        SliceType[] sliceTypes = aopSlice.sliceType();
        if (sliceTypes == null) {
            return proceed(joinPoint,null);
        }
        boolean aroundControl = true;   //前置如果失败 后置也不进行
        long start = 0;
        try {
            //前置处理
            for (SliceType sliceType : sliceTypes) {
                if (sliceType == SliceType.INTERVAL) {
                    start = System.currentTimeMillis();
                }
            }
        } catch (Exception e) {
            log.warn("切面程序前置处理发生异常... e :", e);
            aroundControl = false;
        }

        Object result = proceed(joinPoint,start);

        try {
            if (aroundControl) {
                //后置处理
                for (SliceType sliceType : sliceTypes) {
                    if (sliceType == SliceType.INTERVAL) {
                        String targetMethod = joinPoint.getSignature().getName();
                        long end = System.currentTimeMillis();
                        dataAnalysisProducer.sendIntervalMsg(ParameterThreadLocal.getUid(), ParameterThreadLocal.getCjjId(), targetMethod, end - start);
                        try {
                            logMonitorService.lendCost(joinPoint, start,result);
                        } catch (Exception e) {
                            log.info("发送轻重借款监控失败: ", e);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("切面程序后置处理发生异常... e :", e);
        }
        return result;
    }


    private Object proceed(ProceedingJoinPoint joinPoint,Long start) throws Throwable {
        try {
            return joinPoint.proceed();
        } catch (Exception e) {
            LendExceptionMsg lendExceptionMsg = LendExceptionMsg.builder()
                    .uid(ParameterThreadLocal.getUid())
                    .requestId(ParameterThreadLocal.getRequestId())
                    .requestApi(StatisticsThreadLocal.getApiName())
                    .exceptionType(e.getClass().getSimpleName())
                    .build();
            matchingTypeClass(joinPoint, lendExceptionMsg);
            accountTypeClass(joinPoint, lendExceptionMsg);
            bankClass(joinPoint,lendExceptionMsg);
            log.info("proceed:构建切面assetType:{}",lendExceptionMsg.getAssetsType());
            // 处理异常
            buildLendExceptionMsg(lendExceptionMsg, e);
            String msg = lendExceptionMsg.getReplaceMsg() == null ? lendExceptionMsg.getSourceMsg() : lendExceptionMsg.getReplaceMsg();
            //借款步骤异常，发送日志监控
            logMonitorService.lendException(joinPoint,logMonitorService.isVerifySessionException(e),msg,String.valueOf(lendExceptionMsg.getErrorCode()),start);
            if (e instanceof CjjClientException || containSourceMsgKey(lendExceptionMsg)) {
                throw new CjjClientException(lendExceptionMsg.getErrorCode(), msg, e);
            }else if(e instanceof cn.caijiajia.mvc.exceptions.CjjClientException || containSourceMsgKey(lendExceptionMsg)){
                throw new cn.caijiajia.mvc.exceptions.CjjClientException(lendExceptionMsg.getErrorCode(), msg, e);
            }else {
                log.info("error info{}, msg info {}, error Type is {}",e.getMessage(), msg, e.getClass());
                throw new CjjServerException(lendExceptionMsg.getErrorCode(), msg, e);
            }
        }
    }

    /**
     * 话术映射需转换成client异常
     *
     * @param lendExceptionMsg
     * @return
     */
    private boolean containSourceMsgKey(LendExceptionMsg lendExceptionMsg) {
        Map<String, String> msgMapping = configs.getExceptionMapping();
        if (msgMapping != null) {
            for (Map.Entry<String, String> entry : msgMapping.entrySet()) {
                if (lendExceptionMsg.getSourceMsg().startsWith(entry.getKey())) {
                    return true;
                }
            }
        }
        return false;
    }

    private String replaceByMsg(Map<String, String> msgMapping, String rawMsg) {
        if (msgMapping == null || rawMsg == null) {
            return null;
        }
        for (Map.Entry<String, String> entry : msgMapping.entrySet()) {
            if (rawMsg.startsWith(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * 组装推送数据
     *
     * @param lendExceptionMsg 推送数据
     * @param e                异常
     */
    public void buildLendExceptionMsg(LendExceptionMsg lendExceptionMsg, Exception e) throws Exception {
        if (e instanceof HttpClientException) {
            buildHttpClientExceptionData(lendExceptionMsg, e);
            lendExceptionMsg.setExceptionMethod(((HttpClientException) e).getUrl());
        } else if (e instanceof CjjException) {
            lendExceptionMsg.setErrorCode(((CjjException) e).getCode());
            lendExceptionMsg.setSourceMsg(e.getMessage());
        }else if(e instanceof TimeoutException){
            TimeoutException te = ((TimeoutException)e);
            StackTraceElement[] steArr = te.getStackTrace();
            if (null != steArr){
                String message = "接口超时异常-类:"+steArr[0].getClassName()+"方法:"+steArr[0].getMethodName()+"第:"+ steArr[0].getLineNumber()+"行";
                lendExceptionMsg.setErrorCode(408);
                lendExceptionMsg.setSourceMsg(message);
            }
        }else if(e instanceof NullPointerException){
            NullPointerException npe = ((NullPointerException)e);
            StackTraceElement[] steArr = npe.getStackTrace();
            if (null != steArr){
                String message = "空指针异常-类:"+steArr[0].getClassName()+"方法:"+steArr[0].getMethodName()+"第:"+ steArr[0].getLineNumber()+"行";
                lendExceptionMsg.setErrorCode(501);
                lendExceptionMsg.setSourceMsg(message);
            }
        }else {
            lendExceptionMsg.setErrorCode(500);
            lendExceptionMsg.setSourceMsg(e.getMessage());
        }

        Map<String, String> msgMapping = configs.getExceptionMapping();
        if (msgMapping != null && (!StringUtils.isBlank(msgMapping.get(lendExceptionMsg.getErrorCode() + ""))
                || !StringUtils.isBlank(replaceByMsg(msgMapping, lendExceptionMsg.getSourceMsg())))) {
            //替换话术
            if (!StringUtils.isBlank(msgMapping.get(lendExceptionMsg.getErrorCode() + ""))) {
                lendExceptionMsg.setReplaceMsg(msgMapping.get(lendExceptionMsg.getErrorCode() + ""));
            } else if (!StringUtils.isBlank(replaceByMsg(msgMapping, lendExceptionMsg.getSourceMsg()))) {
                lendExceptionMsg.setReplaceMsg(replaceByMsg(msgMapping, lendExceptionMsg.getSourceMsg()));
            } else {
                lendExceptionMsg.setReplaceMsg(lendExceptionMsg.getSourceMsg());
            }
            dataAnalysisProducer.sendLendExceptionMsg(lendExceptionMsg);
        } else {
            lendExceptionMsg.setReplaceMsg(lendExceptionMsg.getSourceMsg());
            dataAnalysisProducer.sendLendExceptionMsg(lendExceptionMsg);
        }
    }

    /**
     * 组装httpClientException异常数据
     *
     * @param lendExceptionMsg 推送数据
     * @param e                异常
     */
    private void buildHttpClientExceptionData(LendExceptionMsg lendExceptionMsg, Exception e) {
        if (((HttpClientException) e).getErrorResponse() != null) {
            //有错误响应的异常
            ErrorResponse errorResponse = ((HttpClientException) e).getErrorResponse();
            lendExceptionMsg.setErrorCode(errorResponse.getCode());
            lendExceptionMsg.setSourceMsg(errorResponse.getMessage());
            String developerMessage = ((HttpClientException) e).getErrorResponse().getDeveloperMessage();
            if (!StringUtils.isBlank(developerMessage)) {
                if (isJSONValid(developerMessage)) {
                    Map msgMap = JSONObject.parseObject(developerMessage, Map.class);
                    lendExceptionMsg.setRawMsg((String) msgMap.get("message"));
                } else {
                    lendExceptionMsg.setRawMsg(developerMessage);
                }
            }
        } else {
            Map msgMap = JSONObject.parseObject(e.getMessage(), Map.class);
            lendExceptionMsg.setRawMsg((String) msgMap.get("message"));
            lendExceptionMsg.setSourceMsg(e.getCause().getMessage());
        }
    }

    /**
     * 判断是否是字符串
     */
    private boolean isJSONValid(String jsonStr) {
        try {
            JSONObject.parseObject(jsonStr);
        } catch (JSONException ex) {
            return false;
        }
        return true;
    }

    private void bankClass(ProceedingJoinPoint joinPoint, LendExceptionMsg lendExceptionMsg){
        try{
            Object[] args = joinPoint.getArgs();
            for (Object arg : args) {
                String jsonString = JSON.toJSONString(arg);
                JSONObject jsonObject = JSON.parseObject(jsonString);
                if (null == jsonObject || null == jsonObject.get("loanLifeToken")){
                    return;
                }
                String loanLifeToken = String.valueOf(jsonObject.get("loanLifeToken"));
                lendExceptionMsg.setBank(cacheService.getAssetBank(loanLifeToken));
                lendExceptionMsg.setAssetId(cacheService.getAssetProductId(loanLifeToken));
            }
        }catch (Exception e){
            log.warn("借款流程切面处理资金包异常",e);
        }
    }


    private void accountTypeClass(ProceedingJoinPoint joinPoint, LendExceptionMsg lendExceptionMsg){
        String uid = ParameterThreadLocal.getUid();

        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            String jsonString = JSONObject.toJSONString(arg);
            if (arg.getClass() == TryLendV2Req.class) {
                sensorsDataService.sendTryLendMsg(jsonString,lendExceptionMsg,uid);
            } else if (arg.getClass() == TrialSchemeV2Req.class) {
                sensorsDataService.sendTrialSchemeMsg(jsonString,lendExceptionMsg,uid);
            } else if (arg.getClass() == PreLendV2Req.class) {
                sensorsDataService.sendPreLendMsg(jsonString,lendExceptionMsg,uid);
            } else if (arg.getClass() == VcodeSendV2Req.class) {
                sensorsDataService.sendVcodeMsg(jsonString,lendExceptionMsg,uid);
            } else if (arg.getClass() == ConfirmLendV2Req.class) {
                sensorsDataService.sendConfirmLendMsg(jsonString,lendExceptionMsg,uid);
            }else if(arg.getClass() == SecurityLendReq.class){
                sensorsDataService.sendSecurityLendMsg(jsonString,lendExceptionMsg,uid);
            }else if(arg.getClass() == ConfirmLendV3Req.class){
                sensorsDataService.sendConfirmLendV3Msg(jsonString,lendExceptionMsg,uid);
            }else if(arg.getClass() == LendExitReq.class){
                sensorsDataService.sendExitMsg(jsonString,lendExceptionMsg,uid);
            }else if (arg.getClass() == VipLendTrialSchemeReq.class){
                sensorsDataService.sendLendVipTrialSchemeMsg(jsonString,lendExceptionMsg,uid);
            }else if (arg.getClass() == LendT0Req.class){
                sensorsDataService.sendLendT0Msg(jsonString,lendExceptionMsg,uid);
            }
        }
    }

    private void matchingTypeClass(ProceedingJoinPoint joinPoint, LendExceptionMsg lendExceptionMsg) {
        String uid = ParameterThreadLocal.getUid();
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            String jsonString = JSONObject.toJSONString(arg);
            if (arg.getClass() == VcodeSendReq.class) {
                VcodeSendReq vcodeSendReq = JSONObject.parseObject(jsonString, VcodeSendReq.class);
                setLendExceptionMsg(vcodeSendReq.getLendType(), vcodeSendReq.getBusinessType(), lendExceptionMsg, uid, null);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            } else if (arg.getClass() == SecurityPreLendReq.class){
                SecurityPreLendReq securityPreLendReq = JSONObject.parseObject(jsonString, SecurityPreLendReq.class);
                setLendExceptionMsg(securityPreLendReq.getLendType(), securityPreLendReq.getBusinessType(), lendExceptionMsg, uid, null);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            }else if(arg.getClass() == ConfirmPreLendReq.class){
                ConfirmPreLendReq confirmPreLendReq = JSONObject.parseObject(jsonString, ConfirmPreLendReq.class);
                setLendExceptionMsg(confirmPreLendReq.getLendType(), confirmPreLendReq.getBusinessType(), lendExceptionMsg, uid, null);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            } else if (arg.getClass() == TryLendV2Req.class) {
                TryLendV2Req tryLendV2Req = JSONObject.parseObject(jsonString, TryLendV2Req.class);
                String accountType = tryLendV2Req.getAccountType();
                String bizType = tryLendV2Req.getBizType();
                lendExceptionMsg.setLendScene(tryLendV2Req.getLendType() == null ? null : tryLendV2Req.getLendType().name());
                lendExceptionMsg.setBusinessType(bizType);
                if (accountType != null) {
                    lendExceptionMsg.setAssetsType(accountType);
                } else {
                    log.info(String.format("借款流程异常，发送神策，TryLendV2Req，accountType:%s", accountType));
                    accountType = lendRouteResolver.getCurrentAssetType(null, uid, bizType);
                    lendExceptionMsg.setAssetsType(accountType);
                }
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            } else if (arg.getClass() == TrialSchemeV2Req.class) {
                TrialSchemeV2Req trialSchemeV2Req = JSONObject.parseObject(jsonString, TrialSchemeV2Req.class);
                String loanLifeToken = trialSchemeV2Req.getLoanLifeToken();
                getCacheInfo(loanLifeToken, uid, lendExceptionMsg);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            } else if (arg.getClass() == PreLendV2Req.class) {
                PreLendV2Req preLendV2Req = JSONObject.parseObject(jsonString, PreLendV2Req.class);
                String loanLifeToken = preLendV2Req.getLoanLifeToken();
                getCacheInfo(loanLifeToken, uid, lendExceptionMsg);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            } else if (arg.getClass() == ConfirmLendV2Req.class) {
                ConfirmLendV2Req confirmLendV2Req = JSONObject.parseObject(jsonString, ConfirmLendV2Req.class);
                String loanLifeToken = confirmLendV2Req.getLoanLifeToken();
                getCacheInfo(loanLifeToken, uid, lendExceptionMsg);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            } else if (arg.getClass() == VcodeSendV2Req.class) {
                VcodeSendV2Req vcodeSendV2Req = JSONObject.parseObject(jsonString, VcodeSendV2Req.class);
                String loanLifeToken = vcodeSendV2Req.getLoanLifeToken();
                getCacheInfo(loanLifeToken, uid, lendExceptionMsg);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            }else if(arg.getClass() == SecurityLendReq.class){
                SecurityLendReq securityLendReq = JSON.parseObject(jsonString, SecurityLendReq.class);
                String loanLifeToken = securityLendReq.getLoanLifeToken();
                getCacheInfo(loanLifeToken, uid, lendExceptionMsg);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            }else if (arg.getClass() == ConfirmLendV3Req.class){
                ConfirmLendV3Req confirmLendV3Req = JSON.parseObject(jsonString, ConfirmLendV3Req.class);
                String loanLifeToken = confirmLendV3Req.getLoanLifeToken();
                getCacheInfo(loanLifeToken, uid, lendExceptionMsg);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            }else if (arg.getClass() == LendExitReq.class){
                LendExitReq lendExitReq = JSON.parseObject(jsonString, LendExitReq.class);
                String loanLifeToken = lendExitReq.getLoanLifeToken();
                getCacheInfo(loanLifeToken, uid, lendExceptionMsg);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            }else if (arg.getClass() == VipLendTrialSchemeReq.class){
                VipLendTrialSchemeReq vipLendTrialSchemeReq = JSON.parseObject(jsonString, VipLendTrialSchemeReq.class);
                String loanLifeToken = vipLendTrialSchemeReq.getLoanLifeToken();
                getCacheInfo(loanLifeToken, uid, lendExceptionMsg);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            }else if (arg.getClass() == LendT0Req.class){
                LendT0Req lendT0Req = JSON.parseObject(jsonString, LendT0Req.class);
                setLendT0Base(lendT0Req,uid,lendExceptionMsg);
                setInterceptPhase(arg.getClass().getName(), lendExceptionMsg);
            }
        }
    }

    private void getCacheInfo(String loanLifeToken, String uid, LendExceptionMsg lendExceptionMsg) {
        TryLendV2Req tryLendV2Req = cacheService.getTryLendV2Req(loanLifeToken);
        if (null == tryLendV2Req){
            throw new cn.caijiajia.mvc.exceptions.CjjClientException(ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_CODE, ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_MSG);
        }
        String lendType = tryLendV2Req.getLendType().name();
        String bizType = tryLendV2Req.getBizType();
        String accountType = cacheService.getAccountType(loanLifeToken);
        log.info(String.format("借款流程异常，发送神策，getCacheInfo,TryLendV2Req，accountType:%s", accountType));
        if (accountType == null) {
            accountType = lendRouteResolver.getCurrentAssetType(null, uid, bizType);
        }
        lendExceptionMsg.setLendScene(lendType);
        lendExceptionMsg.setBusinessType(bizType);
        lendExceptionMsg.setAssetsType(accountType);
    }

    private void setLendT0Base(LendT0Req lendT0Req, String uid,LendExceptionMsg lendExceptionMsg) {
        lendExceptionMsg.setLendScene(lendT0Req.getLendType().name());
        lendExceptionMsg.setBusinessType(lendT0Req.getBizType());
        if (StringUtils.isNotEmpty(lendT0Req.getAccountType())){
            lendExceptionMsg.setAssetsType(lendT0Req.getAccountType());
        }else {
            lendExceptionMsg.setAssetsType(cacheService.queryLendToAccountType(uid));
        }
        log.info(String.format("借款流程异常，发送神策，setLendT0Base，accountType:%s", lendT0Req.getAccountType()));
    }

    public void setInterceptPhase(String aClassName, LendExceptionMsg lendExceptionMsg) {
        switch (aClassName) {
            case LendReqClassName.TryLendReq:
                lendExceptionMsg.setInterceptPhase("借款1.0第一步拦截");
                break;
            case LendReqClassName.TryLendV2Req:
                lendExceptionMsg.setInterceptPhase("借款2.0第一步拦截");
                break;
            case LendReqClassName.TrialSchemeReq:
                lendExceptionMsg.setInterceptPhase("试算1.0拦截");
                break;
            case LendReqClassName.TrialSchemeV2Req:
                lendExceptionMsg.setInterceptPhase("试算2.0拦截");
                break;
            case LendReqClassName.PreLendReq:
                lendExceptionMsg.setInterceptPhase("借款提交1.0拦截");
                break;
            case LendReqClassName.PreLendV2Req:
                lendExceptionMsg.setInterceptPhase("借款提交2.0拦截");
                break;
            case LendReqClassName.ConfirmLendReq:
                lendExceptionMsg.setInterceptPhase("借款确认1.0拦截");
                break;
            case LendReqClassName.ConfirmLendV2Req:
                lendExceptionMsg.setInterceptPhase("借款确认2.0拦截");
                break;
            case LendReqClassName.VcodeSendReq:
                lendExceptionMsg.setInterceptPhase("动码1.0接口拦截");
                break;
            case LendReqClassName.VcodeSendV2Req:
                lendExceptionMsg.setInterceptPhase("动码2.0接口拦截");
                break;
            case LendReqClassName.SECURITY_LEND:
                lendExceptionMsg.setInterceptPhase("借款3.0安全检查接口拦截");
                break;
            case LendReqClassName.SURE_LEND:
                lendExceptionMsg.setInterceptPhase("借款3.0确认接口拦截");
                break;
            case LendReqClassName.SECURITY_PRE_LEND:
                lendExceptionMsg.setInterceptPhase("借款3.0（预借款）安全检查接口拦截");
                break;
            case LendReqClassName.SURE_PRE_LEND:
                lendExceptionMsg.setInterceptPhase("借款3.0（预借款）确认接口拦截");
                break;
            case LendReqClassName.EXIT_LEND:
                lendExceptionMsg.setInterceptPhase("借款退出接口拦截");
                break;
            case LendReqClassName.VIP_TRIALSCHEME_LEND:
                lendExceptionMsg.setInterceptPhase("借款会员试算拦截");
                break;
            case LendReqClassName.T0_LEND:
                lendExceptionMsg.setInterceptPhase("借款T0拦截");
                break;
            default:
                lendExceptionMsg.setInterceptPhase("对于归属未知，需确认具体报错接口");
        }
    }

    public void setLendExceptionMsg(String lendType, String businessType, LendExceptionMsg lendExceptionMsg, String uid, String accountType) {
        lendExceptionMsg.setLendScene(lendType);
        lendExceptionMsg.setBusinessType(businessType);
        log.info(String.format("借款流程异常，发送神策，setLendExceptionMsg,TryLendV2Req，accountType:%s", accountType));
        accountType = lendRouteResolver.getCurrentAssetType(accountType, uid, businessType);
        lendExceptionMsg.setAssetsType(accountType);
    }

}
