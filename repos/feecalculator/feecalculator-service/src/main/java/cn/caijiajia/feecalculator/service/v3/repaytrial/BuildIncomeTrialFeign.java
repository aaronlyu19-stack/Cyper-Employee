package cn.caijiajia.feecalculator.service.v3.repaytrial;

import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.StagePlanBo;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import org.assertj.core.util.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-04-15.
 */
public class BuildIncomeTrialFeign {

    /**
     * 构建分期入账明细
     * @param stagePlanBo
     * @param incomeAdjustAmountInfoMap
     * @return
     */
    public static IncomePlanTrialFeign buildIncomePlanTrialFeign(StagePlanBo stagePlanBo, Map<String, AdjustAmountInfoBoFeign> incomeAdjustAmountInfoMap) {
        IncomePlanTrialFeign incomePlanTrialFeign = new IncomePlanTrialFeign();
        incomePlanTrialFeign.setTermId(stagePlanBo.getStagePlanNo());
        incomePlanTrialFeign.setTermNo(stagePlanBo.getStageNo().toString());
        incomePlanTrialFeign.setStmtNo(stagePlanBo.getStmtNo());

        List<String> repayComponents = new ArrayList<>(incomeAdjustAmountInfoMap.keySet());
        //未还的成分
        List<ComponentsEnum> notRepayComponents = stagePlanBo.getNotRepayComponents()
                .stream()
                .filter(componentsEnum -> !repayComponents.contains(componentsEnum.toString()))
                .collect(Collectors.toList());
        stagePlanBo.setNotRepayComponents(notRepayComponents);

        List<AdjustAmountInfoBo> notRepayComponentAdjustInfo = Lists.newArrayList();
        notRepayComponents.forEach(componentsEnum -> {
            if (stagePlanBo.getAdjustAmountInfoBo().containsKey(componentsEnum)) {
                notRepayComponentAdjustInfo.add(stagePlanBo.getAdjustAmountInfoBo().get(componentsEnum));
            }
        });

        AdjustAmountInfoBoFeign amountComponentAdjustInfo = buildAmountComponentFeign(incomeAdjustAmountInfoMap, notRepayComponentAdjustInfo);

        incomeAdjustAmountInfoMap.put(ComponentsEnum.AMOUNT.toString(), amountComponentAdjustInfo);
        incomePlanTrialFeign.setAdjustAmountInfoMap(incomeAdjustAmountInfoMap);

        incomePlanTrialFeign.setAmount(amountComponentAdjustInfo.getPostValue());
        incomePlanTrialFeign.setLeftAmount(amountComponentAdjustInfo.getPostLeftValue());
        incomePlanTrialFeign.setRepayAmount(amountComponentAdjustInfo.getRepayValue());
        return incomePlanTrialFeign;
    }

    public static AdjustAmountInfoBoFeign buildAmountComponentFeign(Map<String, AdjustAmountInfoBoFeign> incomeAdjustAmountInfoMap, List<AdjustAmountInfoBo> notRepayComponentAdjustInfo) {
        Integer preValue = 0, postValue = 0, changeValue = 0, preLeftValue = 0, postLeftValue = 0, changeLeftValue = 0, repayCouponDownValue = 0, repayCouponReverseValue = 0, reduceValue = 0, repayValue = 0;

        for (AdjustAmountInfoBoFeign amountInfoBoFeign : incomeAdjustAmountInfoMap.values()) {
            preValue += amountInfoBoFeign.getPreValue();
            postValue += amountInfoBoFeign.getPostValue();
            changeValue += amountInfoBoFeign.getChangeValue();
            preLeftValue += amountInfoBoFeign.getPreLeftValue();
            postLeftValue += amountInfoBoFeign.getPostLeftValue();
            changeLeftValue += amountInfoBoFeign.getChangeLeftValue();
            repayCouponDownValue += amountInfoBoFeign.getRepayCouponDownValue();
            repayCouponReverseValue += amountInfoBoFeign.getRepayCouponReverseValue();
            reduceValue += amountInfoBoFeign.getReduceValue();
            repayValue += amountInfoBoFeign.getRepayValue();
        }

        for (AdjustAmountInfoBo amountInfoBo : notRepayComponentAdjustInfo) {
            preValue += amountInfoBo.getPreValue();
            postValue += amountInfoBo.getPostValue();
            changeValue += amountInfoBo.getChangeValue();
            preLeftValue += amountInfoBo.getPreLeftValue();
            postLeftValue += amountInfoBo.getPostLeftValue();
            changeLeftValue += amountInfoBo.getChangeLeftValue();
        }

        AdjustAmountInfoBoFeign amountComponentAdjustInfo = new AdjustAmountInfoBoFeign();
        amountComponentAdjustInfo.setPreValue(preValue);
        amountComponentAdjustInfo.setPostValue(postValue);
        amountComponentAdjustInfo.setChangeValue(changeValue);
        amountComponentAdjustInfo.setPreLeftValue(preLeftValue);
        amountComponentAdjustInfo.setPostLeftValue(postLeftValue);
        amountComponentAdjustInfo.setChangeLeftValue(changeLeftValue);
        amountComponentAdjustInfo.setRepayCouponDownValue(repayCouponDownValue);
        amountComponentAdjustInfo.setRepayCouponReverseValue(repayCouponReverseValue);
        amountComponentAdjustInfo.setReduceValue(reduceValue);
        amountComponentAdjustInfo.setRepayValue(repayValue);
        return amountComponentAdjustInfo;
    }


    /**
     * 构建订单入账明细
     * @param orderNo
     * @param incomePlanTrialList
     * @return
     */
    /*public static IncomeOrderTrialFeign buildIncomeOrderTrialFeign(String orderNo, List<IncomePlanTrialFeign> incomePlanTrialList,OrderBo orderBo) {
        return buildIncomeOrderTrialFeign(orderNo, incomePlanTrialList);
    }
*/
    /**
     * 构建订单入账明细
     * @param orderNo
     * @param incomePlanTrialList
     * @return
     */
    public static IncomeOrderTrialFeign buildIncomeOrderTrialFeign(String orderNo, List<IncomePlanTrialFeign> incomePlanTrialList,OrderBo orderBo) {
        IncomeOrderTrialFeign incomeOrderTrialFeign = new IncomeOrderTrialFeign();
        incomeOrderTrialFeign.setBillNo(orderNo);
        incomeOrderTrialFeign.setLoanTerm(orderBo.getTotalStage());
        incomeOrderTrialFeign.setStmtNo(incomePlanTrialList.get(0).getStmtNo());
        incomeOrderTrialFeign.setIncomePlanTrialList(incomePlanTrialList);

        int orderAmount = 0, orderLeftAmount = 0, orderRepayAmount = 0, orderReduceAmount = 0;

        for (IncomePlanTrialFeign incomePlanTrialFeign : incomePlanTrialList) {
            orderAmount += incomePlanTrialFeign.getAmount();
            orderLeftAmount += incomePlanTrialFeign.getLeftAmount();
            orderRepayAmount += incomePlanTrialFeign.getRepayAmount();
            orderReduceAmount += incomePlanTrialFeign.getAdjustAmountInfoMap()
                    .get(ComponentsEnum.AMOUNT.toString())
                    .getReduceValue();
        }

        if (orderBo != null) {
            List<Integer> repayPlanNos = orderBo.getRepayStagePlanList()
                    .stream()
                    .map(StagePlanBo::getStageNo)
                    .collect(Collectors.toList());
            List<StagePlanBo> notRepayPlans = orderBo.getOriginalStagePlanList()
                    .stream()
                    .filter(stagePlanBo -> !repayPlanNos.contains(stagePlanBo.getStageNo()))
                    .collect(Collectors.toList());
            for (StagePlanBo stagePlanBo : notRepayPlans) {
                orderAmount += stagePlanBo.getComponentAmountMap()
                        .values()
                        .stream()
                        .mapToInt(ComponentAmount::getAmount)
                        .sum();
                orderLeftAmount += stagePlanBo.getComponentAmountMap()
                        .values()
                        .stream()
                        .mapToInt(ComponentAmount::getLeftAmount)
                        .sum();
            }
        }

        incomeOrderTrialFeign.setAmount(orderAmount);
        incomeOrderTrialFeign.setLeftAmount(orderLeftAmount);
        incomeOrderTrialFeign.setRepayAmount(orderRepayAmount);
        incomeOrderTrialFeign.setEarlySettleAmount(orderReduceAmount);
        return incomeOrderTrialFeign;
    }


    public static boolean containBill(RepaymentTrialReqV3 repaymentTrialReqV3) {
        boolean flag = false;
        long epSize = repaymentTrialReqV3.getOrderList().stream().filter(f->f.getOrderNo().startsWith("EP")
                || f.getOrderNo().startsWith("FP")).count();
        if(epSize > 0){
            flag = true;
        }
        return flag;
    }

}
