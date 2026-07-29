package cn.caijiajia.channelcore.openapi.filedhandle.ksqb;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.RepayPlanFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRepayPlanState;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import org.springframework.stereotype.Service;

/**
 * 还款计划字段处理
 * @author wuxiaoxing
 * @date 2023/6/13 16:51
 */
@Service
public class KsqbRepayPlanFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
         return FiledHandleTypeEnum.REPAY_PLAN.name();
    }

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }


    /**
     * 分期计划状态转换
     * NORMAL	正常待还款
     * OVERDUE	逾期
     * PAID	已还
     * OVERDUE_PAID	逾期已还
     * PART_PAID	部分还款
     * PART_OVERDUE_PAID	逾期部分还款
     * ADVANCE_SETTLE	已提前结清
     * GRACE	宽限期
     * CLOSE	关闭
     * @param repayPlanFieldHandleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String convertPlanStatus(RepayPlanFieldHandleVo repayPlanFieldHandleVo){
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(repayPlanFieldHandleVo.getStatus());
        switch (stagePlanStatus){
            case PAY_OFF:
                if(!"M0".equals(repayPlanFieldHandleVo.getExceedStatus())){
                    //逾期已还
                    return KsqbRepayPlanState.OVERDUE_PAID.name();
                }

                if(repayPlanFieldHandleVo.getPayOffTime() < repayPlanFieldHandleVo.getDueTime()){
                    //已提前结清
                    return KsqbRepayPlanState.ADVANCE_SETTLE.name();
                }
                //已还
                return KsqbRepayPlanState.PAID.name();
            default:
                if(repayPlanFieldHandleVo.getPaidAmount()>0){
                    if(!"M0".equals(repayPlanFieldHandleVo.getExceedStatus())){
                        //逾期部分还款
                        return KsqbRepayPlanState.PART_OVERDUE_PAID.name();
                    }else{
                        //部分还款
                        return KsqbRepayPlanState.PART_PAID.name();
                    }
                }else {
                    if(!"M0".equals(repayPlanFieldHandleVo.getExceedStatus())){
                        //逾期
                        return KsqbRepayPlanState.OVERDUE.name();
                    }else{
                        //正常待还款
                        return KsqbRepayPlanState.NORMAL.name();
                    }
                }

        }
    }


}
