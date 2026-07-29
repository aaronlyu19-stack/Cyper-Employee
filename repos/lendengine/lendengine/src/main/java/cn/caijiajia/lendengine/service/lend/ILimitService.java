package cn.caijiajia.lendengine.service.lend;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;

/**
 * @author handian
 * @Date 2022/2/28 16:31
 * @Description:
 */
public interface ILimitService {

    boolean saveOrUpdateRateLimiterAndAcquire(LendApplyBo lendApplyBo);
}
