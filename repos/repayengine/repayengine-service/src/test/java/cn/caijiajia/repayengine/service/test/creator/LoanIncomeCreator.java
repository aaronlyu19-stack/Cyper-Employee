package cn.caijiajia.repayengine.service.test.creator;

import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeOrderTrial;
import cn.caijiajia.feecalculator.common.resp.repay.IncomePlanTrial;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.bo.RepayIncomeBo;
import cn.caijiajia.loan.common.constants.RepayOffStatusEnum;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/10
 */
public class LoanIncomeCreator {

    private LoanIncomeCreator() {
    }

    public static RepayIncomeResp createRepayIncomeResp(RepayIncomeReq repayIncomeReq) {
        // 由于字段映射，导致其中部分集合容器的对象类型有误，需要重新规整
        repayIncomeReq = JSON.parseObject(JSON.toJSONString(repayIncomeReq), RepayIncomeReq.class);
        RepayIncomeResp repayIncomeResp = new RepayIncomeResp();
        repayIncomeResp.setRepayStatus(RepayOffStatusEnum.REPAID);
        repayIncomeResp.setSettleOrders(Lists.newArrayList());
        repayIncomeResp.setRepayDetailBos(repayIncomeReq.getRepayIncomeBos().stream().map(LoanIncomeCreator::creatorRepayDetailBo).collect(Collectors.toList()));
        return repayIncomeResp;
    }

    private static RepayDetailBo creatorRepayDetailBo(RepayIncomeBo repayIncomeBo) {
        return RepayDetailBo.builder()
                .repayStatus(RepayOffStatusEnum.REPAID)
                .incomeDetail(repayIncomeBo.getIncomeSerial())
                .realTotalRepayAmount(repayIncomeBo.getAmount())
                .repayDetailPlanList(repayIncomeBo.getIncomeOrderTrials().stream()
                        .map(LoanIncomeCreator::creatorRepayDetailPlanList)
                        .flatMap(Collection::stream)
                        .collect(Collectors.toList()))
                .build();
    }

    private static List<RepayDetailBo.RepayDetailPlan> creatorRepayDetailPlanList(IncomeOrderTrial incomeOrderTrial) {
        IncomePlanTrial planTrial = incomeOrderTrial.getIncomePlanTrial().get(0);
        creatorRepayDetailPlan(incomeOrderTrial, planTrial);
        return incomeOrderTrial.getIncomePlanTrial().stream()
                .map(plan -> creatorRepayDetailPlan(incomeOrderTrial, plan))
                .collect(Collectors.toList());
    }

    private static RepayDetailBo.RepayDetailPlan creatorRepayDetailPlan(IncomeOrderTrial incomeOrderTrial, IncomePlanTrial incomePlanTrial) {
        AdjustAmountInfoBo bo = incomePlanTrial.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL);

        return RepayDetailBo.RepayDetailPlan.builder()
                .orderNo(incomeOrderTrial.getOrderNo())
                .stagePlanNo(incomePlanTrial.getStagePlanNo())
                .stageNo(incomePlanTrial.getStageNo())
                .realRepayAmount(incomePlanTrial.getRepayAmount())
                .repayAmount(incomePlanTrial.getRepayAmount())
                .principle(bo == null ? 593153469 : bo.getRepayValue())
                .build();
    }
}
