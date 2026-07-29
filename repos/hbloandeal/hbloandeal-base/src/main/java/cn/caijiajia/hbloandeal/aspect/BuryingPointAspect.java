package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.hbloandeal.annotation.BuryingPoint;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
import cn.caijiajia.hbloandeal.service.burying.AbstractBuryingHandler;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * 提交借款行为埋点
 *
 * @author chenxinxin
 * @date 2020/08/20
 */
@Slf4j
@Aspect
@Component
public class BuryingPointAspect implements ApplicationContextAware {

    private ApplicationContext applicationContext;


    /**
     * 强读协议:借款提交环节需要强读协议时进行记录
     *
     * @param joinPoint
     * @param buryingPoint
     */
    @Around("@annotation(buryingPoint)")
    public Object handleBuryingPoint(ProceedingJoinPoint joinPoint, BuryingPoint buryingPoint) throws Throwable {
        UserLendBehaviorStepEnum type = buryingPoint.type();
        AbstractBuryingHandler abstractBuryingHandler = (AbstractBuryingHandler) applicationContext.getBean(type.getHandler());
        return abstractBuryingHandler.handleBurying(joinPoint, type);
    }

    @Override
    public void setApplicationContext(@NotNull ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

}
