package cn.caijiajia.channelcoreapi.aspect.tracking;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.SystemOrg;
import cn.caijiajia.channelcoreapi.domain.tracking.TrackingBO;
import cn.caijiajia.channelcoreapi.service.tracking.TrackingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 分布式锁切面
 *
 * @author wangtaotao
 * @date 2020/11/11
 */
@Slf4j
@Aspect
@Component
public class TrackingAspect {

    @Autowired
    private TrackingService trackingService;
    @Value("${channel.system.org:HB}")
    private String systemOrg;

    /**
     * Tracking 切面,埋点
     *
     * @param pjp 切面
     * @return 响应
     * @throws Throwable 异常
     */
    @Around("@annotation(cn.caijiajia.channelcoreapi.aspect.tracking.Tracking)")
    public Object aroundTracking(ProceedingJoinPoint pjp) throws Throwable {
        // 埋点前置处理
        TrackingBO trackingBO = this.trackingBefore(pjp);
        try {
            final Object proceed = pjp.proceed();
            // 埋点结果处理
            trackingBO = this.trackingAfter(pjp, trackingBO, proceed);
            return proceed;
        } catch (Exception e) {
            // 埋点异常处理
            trackingBO = trackingService.fillTrackingByException(trackingBO, e);
            throw e;
        } finally {
            // 执行埋点
            trackingService.tracking(trackingBO);
        }
    }

    /**
     * 方法执行后埋点处理
     *
     * @param pjp        切面
     * @param trackingBO 埋点对象
     * @param proceed    执行结果
     * @return TrackingBO
     */
    private TrackingBO trackingAfter(ProceedingJoinPoint pjp, TrackingBO trackingBO, Object proceed) {
        try {
            // 数禾才埋点
            if (!SystemOrg.HB.name().equals(systemOrg)) {
                return trackingBO;
            }
            // 获取注解注解
            MethodSignature signature = (MethodSignature) pjp.getSignature();
            Tracking tracking = signature.getMethod().getAnnotation(Tracking.class);
            trackingBO.setCode(ResponseEnum.SUCCESS);
            trackingBO.setMsg(ResponseEnum.SUCCESS.getMsg());
            // 解析出参
            final String respFunction = tracking.respFunction();
            if (StringUtils.isNotBlank(respFunction)  && proceed != null) {
                return trackingService.fillTrackingByMethod(trackingBO, respFunction, proceed);
            }
        } catch (Exception e) {
            log.warn("trackingAfter error", e);
        }
        return trackingBO;
    }

    /**
     * 方法执行前埋点处理
     *
     * @param pjp 切面
     * @return TrackingBO
     */
    private TrackingBO trackingBefore(ProceedingJoinPoint pjp) {
        TrackingBO trackingBO = new TrackingBO();
        try {
            // 数禾才埋点
            if (!SystemOrg.HB.name().equals(systemOrg)) {
                return trackingBO;
            }
            // 获取注解注解
            MethodSignature signature = (MethodSignature) pjp.getSignature();
            Tracking tracking = signature.getMethod().getAnnotation(Tracking.class);
            // 初始化埋点对象
            trackingBO.setEventStartTime(LocalDateTime.now());
            trackingBO.setTrackingNode(tracking.trackingNode());
            trackingBO.setBizCode(tracking.trackingNode().getBizCode());
            // 解析入参,入参打了TrackingParam注解需要按方法补充埋点数据
            Method method = signature.getMethod();
            Annotation[][] parameterAnnotations = method.getParameterAnnotations();
            Object[] args = pjp.getArgs();
            for (int i = 0; i < parameterAnnotations.length; i++) {
                for (Annotation annotation : parameterAnnotations[i]) {
                    if (annotation instanceof TrackingParam) {
                        TrackingParam trackingParam = (TrackingParam) annotation;
                        Object annotatedParam = args[i];
                        trackingBO = trackingService.fillTrackingByMethod(trackingBO, trackingParam.method(), annotatedParam);
                    }
                }
            }
            // 初始化LoanLifeToken
            trackingService.initLoanLifeToken(trackingBO);
        } catch (Exception e) {
            log.warn("doTrackingBefore error", e);
        }
        return trackingBO;
    }

}
