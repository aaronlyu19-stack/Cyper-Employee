package cn.caijiajia.repayengine.service.test.creator;

import cn.sunline.feignclient.model.tfc.*;
import org.apache.commons.compress.utils.Lists;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/16 15:32
 **/
public class RepayIncomeFeignCreator {

    public static RepayIncomeRespFeign creator(RepayIncomeReqFeign repayIncomeReq) {
        RepayIncomeRespFeign repayIncomeRespFeign = new RepayIncomeRespFeign();
        repayIncomeRespFeign.setUid(repayIncomeReq.getUid());
        repayIncomeRespFeign.setActualAmount(repayIncomeReq.getTotalAmount());
        repayIncomeRespFeign.setIncomeDate(repayIncomeReq.getRepayDate());
        repayIncomeRespFeign.setTotalAmount(repayIncomeReq.getTotalAmount());

        // repayIncomeRespFeign.setSettleBillList(repayIncomeReq.getBillNoList());
        List<IncomeOrderTrialFeign> incomeOrderTrialFeignList = repayIncomeReq.getRepayIncomeBos().stream().map(IncomeBoFeign::getIncomeOrderTrialList).flatMap(Collection::stream).collect(Collectors.toList());
        List<IncomePlanTrialFeign> incomePlanTrialList = incomeOrderTrialFeignList.stream().map(IncomeOrderTrialFeign::getIncomePlanTrialList).flatMap(Collection::stream).collect(Collectors.toList());
        List<SettleTermFeign> settleTermList = Lists.newArrayList();
        incomePlanTrialList.stream().forEach(incomePlanTrialFeign -> {
            SettleTermFeign settleTermFeign = new SettleTermFeign();
            settleTermFeign.setTermId(incomePlanTrialFeign.getTermId());
            // settleTermFeign.setTermNo(Integer.valueOf(incomePlanTrialFeign.getTermNo()));
            settleTermFeign.setTermNo(1);
            settleTermList.add(settleTermFeign);
        });

        repayIncomeRespFeign.setSettleTermList(settleTermList.stream().distinct().collect(Collectors.toList()));
        repayIncomeRespFeign.setSettleBillList(incomeOrderTrialFeignList.stream().map(IncomeOrderTrialFeign::getBillNo).distinct().collect(Collectors.toList()));
        repayIncomeRespFeign.setRepayDetailList(buildRepayDetailFeignList(repayIncomeReq.getRepayIncomeBos()));
        repayIncomeRespFeign.setRespCode("S_000");
        repayIncomeRespFeign.setRespDesc("Mock 成功");
        return repayIncomeRespFeign;
    }


    public static List<RepayDetailFeign> buildRepayDetailFeignList(List<IncomeBoFeign> repayIncomeBoList) {
        List<RepayDetailFeign> repayDetailFeignList = Lists.newArrayList();
        repayIncomeBoList.forEach(repayIncomeBo -> {
            repayIncomeBo.getIncomeOrderTrialList().forEach(incomeOrderTrialFeign -> {
                RepayDetailFeign repayDetailFeign = new RepayDetailFeign();
                List<RepayDetailPlanFeign> repayDetailPlanFeignList = Lists.newArrayList();
                incomeOrderTrialFeign.getIncomePlanTrialList().forEach(incomePlanTrialFeign -> {
                    RepayDetailPlanFeign repayDetailPlanFeign = new RepayDetailPlanFeign();

                    repayDetailPlanFeign.setBillNo(incomeOrderTrialFeign.getBillNo());
                    repayDetailPlanFeign.setStmtNo(incomePlanTrialFeign.getStmtNo());
                    repayDetailPlanFeign.setTermId(incomePlanTrialFeign.getTermId());
                    //简化Mock
                    repayDetailPlanFeign.setStageNo(1);
                    repayDetailPlanFeign.setStageTotal(6);
                    repayDetailPlanFeign.setPrinciple(10000);
                    repayDetailPlanFeign.setFee(10000);
                    repayDetailPlanFeign.setWarrantyFee(10000);
                    repayDetailPlanFeign.setLateFee(10000);
                    repayDetailPlanFeign.setInterest(10000);
                    repayDetailPlanFeign.setMerchantFee(10000);
                    repayDetailPlanFeign.setPrepaymentFee(10000);

                    repayDetailPlanFeign.setRepayComponents(Lists.newArrayList());
                    repayDetailPlanFeign.setRepayAmount(incomePlanTrialFeign.getRepayAmount());
                    repayDetailPlanFeign.setLeftAmount(incomePlanTrialFeign.getLeftAmount());
                    repayDetailPlanFeign.setRealRepayAmount(incomePlanTrialFeign.getRepayAmount());

                    repayDetailPlanFeignList.add(repayDetailPlanFeign);
                });
                repayDetailFeign.setExtBizOrderId(repayIncomeBo.getExtBizOrderId());
                repayDetailFeign.setEarlySettleAmount(incomeOrderTrialFeign.getEarlySettleAmount());
                repayDetailFeign.setRepayDetailPlanList(repayDetailPlanFeignList);
                repayDetailFeignList.add(repayDetailFeign);
            });

        });
        return repayDetailFeignList;
    }

}
