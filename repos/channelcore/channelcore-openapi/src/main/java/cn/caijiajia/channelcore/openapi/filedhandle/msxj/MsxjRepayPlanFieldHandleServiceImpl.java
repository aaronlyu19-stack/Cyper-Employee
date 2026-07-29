package cn.caijiajia.channelcore.openapi.filedhandle.msxj;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.RepayPlanFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import org.springframework.stereotype.Service;

/**
 * 还款计划字段处理
 * @author wuxiaoxing
 * @date 2023/6/13 16:51
 */
@Service
public class MsxjRepayPlanFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
         return FiledHandleTypeEnum.REPAY_PLAN.name();
    }

    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }


    /**
     * 分期计划状态转换
     * 001已出账（未还清）002已还清 003未出账 004逾期 005部分还款
     * @param repayPlanFieldHandleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String convertPlanStatus(RepayPlanFieldHandleVo repayPlanFieldHandleVo){
        StagePlanStatus stagePlanStatus = StagePlanStatus.valueOf(repayPlanFieldHandleVo.getStatus());
        switch (stagePlanStatus){
            case PAY_OFF:
                return "002";
            default:
              if(!"M0".equals(repayPlanFieldHandleVo.getExceedStatus())){
                  return "004";
              }else{
                 if(repayPlanFieldHandleVo.getPaidAmount()>0){
                     return "005";
                 }else{
                     return "001";
                  }
              }

        }
    }


}
