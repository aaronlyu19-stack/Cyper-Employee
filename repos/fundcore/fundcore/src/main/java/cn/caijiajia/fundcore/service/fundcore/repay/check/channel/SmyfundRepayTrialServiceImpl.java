package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 青岛银行新系统  提前结清试算接口实现类
 *
 * @author wangyue
 */
@Slf4j
@Service
public class SmyfundRepayTrialServiceImpl implements IRepayTrialService {

    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private CommonRepayTrialService commonRepayTrialService;
    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 通过资方接口试算提前结清的还款金额
     *
     * @param stageOrderNo 还呗订单号
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .orderNo(stageOrderNo)
                .stagePlanNos(stagePlanList.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StageOrderStatus.LENDING.name())).map(StagePlan::getFundRepayRequestId).collect(Collectors.toList()))
                //青岛银行传bizSerial来还款试算
                .bizSerial(stageOrder.getBizSerial())
                .uid(stageOrder.getUid()).build();
        log.info("资金方bank=[{}]还款试算入参repayTransBo=[{}]", stageOrder.getFund(), repayTransBo);
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        log.info("资金方bank=[{}]还款试算结果repayTrialResp=[{}]", stageOrder.getFund(), JSONObject.toJSONString(repayTrialResp));
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        return null;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.SMYFUND;
    }


    @Override
    public Integer getRepayTrial(StageOrder stageOrder, List<RepayPlanStoreResult.RepayPlan> fundPlans) {
        if (CollectionUtils.isNotEmpty(fundPlans)) {
            List<RepayPlanStoreResult.RepayPlan> collect = fundPlans.stream().filter(fundPlan -> BankPlanStatusEnum.PAY_OFF != fundPlan.getCurrentStatus())
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                long count = collect.stream().filter(fundPlan -> BankPlanStatusEnum.OVERDUE == fundPlan.getCurrentStatus()).count();
                if (count > 0) {
                    return collect.stream().mapToInt(RepayPlanStoreResult.RepayPlan::getRemainAmount).sum();
                } else {
                    return getRepayTrial(stageOrder.getStageOrderNo());
                }
            }
        }
        return 0;
    }
}
