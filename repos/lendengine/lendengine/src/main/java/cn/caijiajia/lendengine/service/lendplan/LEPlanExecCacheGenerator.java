package cn.caijiajia.lendengine.service.lendplan;

import cn.caijiajia.bizplanexec.constant.BizTypeEnum;
import cn.caijiajia.bizplanexec.service.PlanExecCacheGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PlanExecCacheGenerator 默认实现
 *
 * @author 付晓飞
 * @date 2022/11/30 3:54 下午
 */
@Service
public class LEPlanExecCacheGenerator extends PlanExecCacheGenerator {
    @Override
    public BizTypeEnum getType() {
        return BizTypeEnum.SYSTEM;
    }

    @Override
    public List<Long> initPlanExecAction(Object planExec) {
        return null;
    }

    @Override
    public List<Long> stopPlanExecAction(Object planExec) {
        return null;
    }

    @Override
    public List<Long> pausePlanExecAction(Object planExec) {
        return null;
    }
}
