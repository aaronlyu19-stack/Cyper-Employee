package cn.caijiajia.channelcore.openapi.filedhandle.ksjq;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.filedhandle.ksqb.KsqbRepayPlanFieldHandleServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 还款计划字段处理
 *
 * @author wuxiaoxing
 * @date 2023/6/13 16:51
 */
@Service
public class KsjqRepayPlanFieldHandleServiceImpl extends KsqbRepayPlanFieldHandleServiceImpl {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.REPAY_PLAN.name();
    }

    @Override
    public String channel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

}
