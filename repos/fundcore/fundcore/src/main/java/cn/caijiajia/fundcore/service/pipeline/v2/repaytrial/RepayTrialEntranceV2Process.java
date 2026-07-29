package cn.caijiajia.fundcore.service.pipeline.v2.repaytrial;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 提前结清还款试算
 *
 * @Author wangjingyuan
 * @Date 2020/6/16 7:01 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayTrialEntranceV2Process extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 判断是否可试算
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        String bank = repayTransBo.getBank();
        String orderNo = repayTransBo.getOrderNo();
        String uid = repayTransBo.getUid();
        String msg = String.format("资方%s订单%s用户%s", bank, orderNo, uid);
        try {
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
            boolean anyPlanNotRecon = stagePlans.stream()
                    .anyMatch(stagePlan -> {
                                // 还呗未结清or还呗还款日期晚于或等于实还日期，且未完成资方还款
                                return StagePlanStatusEnum.LENDING.name().equals(stagePlan.getHbStatus())
                                        || (!LocalDateUtils.dateToLocalDate(stagePlan.getHbRepaidTime())
                                        .isBefore(LocalDateUtils.dateToLocalDate(stagePlan.getRepayDate()))
                                        && StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus()));
                            }
                    );
            if (anyPlanNotRecon) {
                return pause(msg + "存在到期或逾期未还款的还款计划，暂时无法执行试算");
            }
            // 覆盖可能设置的YES值
            processContext.addFact(DecisionInputConstant.FACT_DIRECT_FINISH, YesNoEnum.NO);
            return next();
        } catch (Exception e) {
            log.warn(msg + "试算验证异常", e);
            return pause(msg + "试算验证异常");
        }
    }
}
