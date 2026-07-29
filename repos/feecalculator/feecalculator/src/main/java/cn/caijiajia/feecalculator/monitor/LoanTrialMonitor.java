package cn.caijiajia.feecalculator.monitor;

import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoanTrialMonitor {

    @Pointcut("execution(* cn.caijiajia.feecalculator.controller.LoanTrialController.*(..))")
    public void lendTrialAspectPointcut(){}

    @AfterThrowing(pointcut = "lendTrialAspectPointcut()")
    public void doException(JoinPoint jp) {
        Object req = jp.getArgs()[0];
        LoanTrialBo reqJson = JSONObject.parseObject(JSONObject.toJSONString(req), LoanTrialBo.class);
        LogMonitorUtils.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_EXCEPTION, reqJson);
    }

}
