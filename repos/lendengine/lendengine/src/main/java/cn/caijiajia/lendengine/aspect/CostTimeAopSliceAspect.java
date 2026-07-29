package cn.caijiajia.lendengine.aspect;

import cn.caijiajia.lendengine.common.req.LendMatchV2Req;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 借款5.0耗时切面逻辑
 *
 * @author gyk
 * @date 2024/08/05 05:39 PM
 */
@Slf4j
@Aspect
@Component
public class CostTimeAopSliceAspect {

    /**
     * 切点
     * 标注 @CostTime 将被截获
     */
    @Pointcut("@annotation(costTimeAopSlice)")
    public void annotationAspect(CostTimeAopSlice costTimeAopSlice) {
    }


    @Around("annotationAspect(costTimeAopSlice)")
    public Object doAround(ProceedingJoinPoint joinPoint, CostTimeAopSlice costTimeAopSlice) throws Throwable {
        if (costTimeAopSlice == null) {
            return joinPoint.proceed();
        }

        // 原流程
        Object resp = null;
        String bizId = "";
        try {
            resp = joinPoint.proceed();

            Object[] args = joinPoint.getArgs();
            for (Object arg : args) {
                String jsonString = JSONObject.toJSONString(arg);
                if (arg.getClass() == LendMatchV2Req.class) {
                    LendMatchV2Req req = JSONObject.parseObject(jsonString, LendMatchV2Req.class);
                    bizId = String.valueOf(req.getExtendInfo().get("costTimeBizId"));
                } else if (arg.getClass() == LendRouteV3Req.class) {
                    LendRouteV3Req req = JSONObject.parseObject(jsonString, LendRouteV3Req.class);
                    bizId = req.getCostTrackBizId();
                }
            }

        } catch (Exception e) {
            // do nothing
        } finally {
            KafkaTrackUtil.clear(bizId);
        }
        return resp;
    }
}
