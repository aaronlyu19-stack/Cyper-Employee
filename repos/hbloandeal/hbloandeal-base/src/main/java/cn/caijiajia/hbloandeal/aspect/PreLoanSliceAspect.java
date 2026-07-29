package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.framework.threadlocal.StatisticsThreadLocal;
import cn.caijiajia.hbloandeal.annotation.PreLoanAopSlice;
import cn.caijiajia.hbloandeal.common.msg.LendExceptionMsg;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 预借款行为监控
 *
 * @author gyk
 * @date 2023/06/25
 */
@Slf4j
@Aspect
@Component
public class PreLoanSliceAspect {

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private AopSliceAspect aopSliceAspect;

    /**
     * 切点
     * 标注 @PreLoanAopSlice 将被截获
     */
    @Pointcut("@annotation(preLoanAopSlice)")
    public void preAnnotationAspect(PreLoanAopSlice preLoanAopSlice) {
    }


    /**
     * 环绕监控
     *
     * @param joinPoint
     * @param preLoanAopSlice
     */
    @Around("preAnnotationAspect(preLoanAopSlice)")
    public Object doAround(ProceedingJoinPoint joinPoint, PreLoanAopSlice preLoanAopSlice) throws Throwable {
        if (null == preLoanAopSlice){
            return doProcess(joinPoint,null);
        }
        long start = System.currentTimeMillis();
        //异常处理
        Object resp = doProcess(joinPoint, start);
        //耗时监控处理
        try {
            logMonitorService.lendCost(joinPoint, start,resp);
        } catch (Exception e) {
            log.info("发送预借款耗时监控失败:", e);
        }
        return resp;
    }

    private Object doProcess(ProceedingJoinPoint joinPoint, Long start) throws Throwable {
        try {
            return joinPoint.proceed();
        }catch (Exception e){
            LendExceptionMsg lendExceptionMsg = LendExceptionMsg.builder()
                    .uid(ParameterThreadLocal.getUid())
                    .requestId(ParameterThreadLocal.getRequestId())
                    .requestApi(StatisticsThreadLocal.getApiName())
                    .exceptionType(e.getClass().getSimpleName())
                    .build();
            aopSliceAspect.buildLendExceptionMsg(lendExceptionMsg, e);
            String msg = lendExceptionMsg.getReplaceMsg() == null ? lendExceptionMsg.getSourceMsg() : lendExceptionMsg.getReplaceMsg();
            //借款步骤异常，发送日志监控
            logMonitorService.lendException(joinPoint,false,msg,String.valueOf(lendExceptionMsg.getErrorCode()),start);
            if (e instanceof CjjClientException) {
                throw new CjjClientException(lendExceptionMsg.getErrorCode(), msg, e);
            }else {
                log.info("预借款流程error info{}, msg info {}, error Type is {}",e.getMessage(), msg, e.getClass());
                throw new CjjServerException(lendExceptionMsg.getErrorCode(), msg, e);
            }
        }
    }
}
