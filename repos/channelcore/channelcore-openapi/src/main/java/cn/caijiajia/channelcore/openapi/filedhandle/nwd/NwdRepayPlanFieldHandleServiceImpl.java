package cn.caijiajia.channelcore.openapi.filedhandle.nwd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdTermStatus;
import cn.caijiajia.limit.common.constant.StagePlanStatus;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 你我贷还款计划状态映射
 * </pre>
 */
@Service("nwdRepayPlanFieldHandleServiceImpl")
public class NwdRepayPlanFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.REPAY_PLAN.name();
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    /**
     * 分期状态转换
     *
     * @param lendFieldHandleVo handleVo
     * @return 分期状态
     */
    public Integer stageStatusConvert(LendFieldHandleVo lendFieldHandleVo) {
        if (StagePlanStatus.PAY_OFF.name().equals(lendFieldHandleVo.getLoanStatus())) {
            if (lendFieldHandleVo.getOverDueDays() > 0) {
                return NwdTermStatus.OVERDUE_REPAY.getCode();
            }
            return NwdTermStatus.PAY_OFF.getCode();
        }
        if (StagePlanStatus.LENDING.name().equals(lendFieldHandleVo.getLoanStatus())) {
            if (lendFieldHandleVo.getOverDueDays() > 0) {
                return NwdTermStatus.OVERDUE.getCode();
            }
            if (Indicator.Y.name().equals(lendFieldHandleVo.getPayFlag())) {
                return NwdTermStatus.REPAYING.getCode();
            }
            return NwdTermStatus.LENDING.getCode();
        }
        return NwdTermStatus.LENDING.getCode();
    }

    public Integer stagePlanStatusConvert(LendFieldHandleVo lendFieldHandleVo) {
        if (StagePlanStatus.PAY_OFF.name().equals(lendFieldHandleVo.getLoanStatus())) {
            return NwdTermStatus.PAY_OFF.getCode();
        }
        if (StagePlanStatus.LENDING.name().equals(lendFieldHandleVo.getLoanStatus())) {
            if (Indicator.Y.name().equals(lendFieldHandleVo.getPayFlag())) {
                return NwdTermStatus.REPAYING.getCode();
            }
            return NwdTermStatus.LENDING.getCode();
        }
        if (lendFieldHandleVo.getOverDueDays() > 0) {
            return NwdTermStatus.OVERDUE.getCode();
        }
        return NwdTermStatus.LENDING.getCode();
    }

}
