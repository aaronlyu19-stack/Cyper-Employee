package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.openapi.constant.xykd.LendStatus;
import cn.caijiajia.channelcore.openapi.constant.xykd.PlanStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @date 2023/6/13 16:51
 */
@Service("xykdLendFieldHandleServiceImpl")
public class LendFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
         return FiledHandleTypeEnum.XYKD_LEND.name();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    public String lendStatusConvert(LendFieldHandleVo lendFieldHandleVo){
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(lendFieldHandleVo.getLoanStatus());
        switch (lendOrderStatusEnum) {
            case SUBMIT_FAIL:
                return LendStatus.REFUSE.name();
            case LEND_FAIL:
                return LendStatus.FAIL.name();
            case PROCESSING:
                return LendStatus.LENDING.name();
            case CREATED:
                return LendStatus.APPLYING.name();
            default:
                return LendStatus.SUCCESS.name();
        }
    }

    public String stageStatusConvert(LendFieldHandleVo lendFieldHandleVo){
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(lendFieldHandleVo.getStageStatus());
        switch (stagePlanStatus) {
            case THIRD_PAYING:
                return PlanStatus.PROCESSING.name();
            case PAY_OFF:
                return PlanStatus.PAYOFF.name();
            default:
                if(!"M0".equals(lendFieldHandleVo.getExceedStatus())){
                    return PlanStatus.OVERDUE.name();
                }else{
                    return PlanStatus.PAYING.name();
                }

        }
    }
}
