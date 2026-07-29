package cn.caijiajia.feecalculator.service.rtngoodstrial;

import cn.caijiajia.feecalculator.common.v2.bo.AmountComp;
import cn.caijiajia.feecalculator.common.v2.bo.RtnGoodsStagePlanDom;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

/**
 * @Auther: houjun
 * @Date: 2020/5/11 11:47
 * @Description:
 */
@Deprecated
public class RtnGoodsTrailInputDataBuilder {

    public static final String RTN_BEFORE_REPAYMENT_DAY = "1";
    public static final String RTN_AFTER_REPAYMENT_DAY = "2";
    public static final String RTN_ON_REPAYMENT_DAY = "3";
    public static final String REPAY_ALL = "4";
    public static final String REPAY_PART = "5";

    private static RtnGoodsTrailInput baseCreate() {
        RtnGoodsTrailInput input = new RtnGoodsTrailInput();
        input.setOrderNo("orderNo");
        input.setAssetId("assetId");
        input.setBank("bank");
        input.setProduct("product");
        input.setApplyRtnGoodsDay(today());
        input.setLoanRtnGoodsPrincipal(0);
        input.setStagePlanDomList(new ArrayList<>());
        return input;
    }

    private static RtnGoodsTrailInput oneStageBaseBuild(String rtnDayFlag, String repayFlag) {
        Objects.requireNonNull(rtnDayFlag);
        RtnGoodsTrailInput input = baseCreate();
        RtnGoodsStagePlanDom stagePlanDom = new RtnGoodsStagePlanDom();
        stagePlanDom.setStageNo(1);
        stagePlanDom.setRefundedAmount(0);
        stagePlanDom.setAmountComp(buildAmountComp(RTN_AFTER_REPAYMENT_DAY.equals(rtnDayFlag)));
        stagePlanDom.setPaidAmountComp(new AmountComp());
        stagePlanDom.setLeftAmountComp(buildAmountComp(RTN_AFTER_REPAYMENT_DAY.equals(rtnDayFlag)));
        if (REPAY_ALL.equals(repayFlag)) {
            stagePlanDom.setPaidAmountComp(buildAmountComp(RTN_AFTER_REPAYMENT_DAY.equals(rtnDayFlag)));
            stagePlanDom.setLeftAmountComp(new AmountComp());
        } else if (REPAY_PART.equals(repayFlag)) {
            stagePlanDom.getPaidAmountComp().setPrincipal(400 * 100);
            stagePlanDom.getPaidAmountComp().setFee(40 * 100);
            stagePlanDom.getLeftAmountComp().setPrincipal(600*100);
            stagePlanDom.getLeftAmountComp().setFee(60*100);
        }

        stagePlanDom.setReturnedAmountComp(new AmountComp());

        input.getStagePlanDomList().add(stagePlanDom);
        if (RTN_BEFORE_REPAYMENT_DAY.equals(rtnDayFlag)) {
            stagePlanDom.setRepaymentDay(tomorrow());
        } else if (RTN_ON_REPAYMENT_DAY.equals(rtnDayFlag)) {
            stagePlanDom.setRepaymentDay(today());
        } else if (RTN_AFTER_REPAYMENT_DAY.equals(rtnDayFlag)) {
            stagePlanDom.setRepaymentDay(yesterday());
        }

        input.setTotalStage(input.getStagePlanDomList().size());

        input.setApplyRtnGoodsPrincipal(0);
        return input;
    }

    public static RtnGoodsTrailInput initOneStageRtnAll(String rtnDayFlag) {
        return initOneStageRtnAll(rtnDayFlag, null);

    }


    public static RtnGoodsTrailInput initOneStageRtnPart(String rtnDayFlag) {
        return initOneStageRtnPart(rtnDayFlag, null);

    }

    public static RtnGoodsTrailInput initOneStageRtnAll(String rtnDayFlag, String repayFlag) {
        RtnGoodsTrailInput input = oneStageBaseBuild(rtnDayFlag, repayFlag);
        input.setLoanRtnGoodsPrincipal(input.totalPrincipal());
        return input;

    }


    public static RtnGoodsTrailInput initOneStageRtnPart(String rtnDayFlag, String repayFlag) {
        RtnGoodsTrailInput input = oneStageBaseBuild(rtnDayFlag, repayFlag);
        input.setLoanRtnGoodsPrincipal(400 * 100);
        return input;

    }


    private static Date today() {
        return DateUtils.truncate(new Date(), Calendar.DATE);
    }

    public static Date getDay(String dayStr) {
        try {
            return DateUtils.parseDate(dayStr, "yyyy-MM-dd");
        } catch (ParseException e) {
            return null;
        }
    }

    private static Date tomorrow() {
        return DateUtils.truncate(DateUtils.addDays(new Date(), 1), Calendar.DATE);
    }

    private static Date yesterday() {
        return DateUtils.truncate(DateUtils.addDays(new Date(), -1), Calendar.DATE);
    }

    private static AmountComp buildAmountComp(boolean overdue) {
        AmountComp comp = new AmountComp();
        comp.setPrincipal(1000 * 100);
        comp.setFee(100 * 100);
        comp.setWarrantyFee(50 * 100);
        if (overdue) {
            comp.setInterest(5 * 100);
            comp.setLateFee(2 * 100);
        }
        return comp;
    }


    // 退货不会处理罚息和滞纳金，为了简化场景 不考虑理罚息和滞纳金
    private static RtnGoodsTrailInput multiStageBaseBuild(boolean firstStageRepay) {
        RtnGoodsTrailInput input = baseCreate();
        RtnGoodsStagePlanDom stagePlanDom = new RtnGoodsStagePlanDom();
        stagePlanDom.setStageNo(1);
        stagePlanDom.setAmountComp(buildAmountComp(false));
        stagePlanDom.setLeftAmountComp(buildAmountComp(false));
        if (firstStageRepay) {
            stagePlanDom.setPaidAmountComp(buildAmountComp(false));
            stagePlanDom.setLeftAmountComp(new AmountComp());
        } else {
            stagePlanDom.setPaidAmountComp(new AmountComp());
        }

        stagePlanDom.setRefundedAmount(0);
        stagePlanDom.setReturnedAmountComp(new AmountComp());
        stagePlanDom.setRepaymentDay(getDay("2020-03-05"));
        input.getStagePlanDomList().add(stagePlanDom);

        stagePlanDom = new RtnGoodsStagePlanDom();
        stagePlanDom.setStageNo(2);
        stagePlanDom.setAmountComp(buildAmountComp(false));
        stagePlanDom.setRefundedAmount(0);
        stagePlanDom.setPaidAmountComp(new AmountComp());
        stagePlanDom.setLeftAmountComp(buildAmountComp(false));
        stagePlanDom.setReturnedAmountComp(new AmountComp());
        stagePlanDom.setRepaymentDay(getDay("2020-04-05"));
        input.getStagePlanDomList().add(stagePlanDom);

        stagePlanDom = new RtnGoodsStagePlanDom();
        stagePlanDom.setStageNo(3);
        stagePlanDom.setAmountComp(buildAmountComp(false));
        stagePlanDom.setRefundedAmount(0);
        stagePlanDom.setReturnedAmountComp(new AmountComp());
        stagePlanDom.setPaidAmountComp(new AmountComp());
        stagePlanDom.setLeftAmountComp(buildAmountComp(false));
        stagePlanDom.setRepaymentDay(getDay("2020-05-05"));
        input.getStagePlanDomList().add(stagePlanDom);

        input.setTotalStage(input.getStagePlanDomList().size());
        input.setApplyRtnGoodsPrincipal(0);

        return input;
    }

    public static void addStagePlanDom(RtnGoodsTrailInput input,Integer stageNo,String repaymentDay){
        RtnGoodsStagePlanDom stagePlanDom = new RtnGoodsStagePlanDom();
        stagePlanDom.setStageNo(stageNo);
        stagePlanDom.setAmountComp(buildAmountComp(false));
        stagePlanDom.setRefundedAmount(0);
        stagePlanDom.setReturnedAmountComp(new AmountComp());
        stagePlanDom.setPaidAmountComp(new AmountComp());
        stagePlanDom.setLeftAmountComp(buildAmountComp(false));
        stagePlanDom.setRepaymentDay(getDay(repaymentDay));
        input.getStagePlanDomList().add(stagePlanDom);
        input.setTotalStage(input.getStagePlanDomList().size());
    }

    public static void payOffStagePlanDom(RtnGoodsTrailInput input,Integer stageNo){
        RtnGoodsStagePlanDom stagePlanDom = input.getStagePlanDomList().get(stageNo-1);
        stagePlanDom.setPaidAmountComp(buildAmountComp(false));
        stagePlanDom.setLeftAmountComp(new AmountComp());
    }


    public static RtnGoodsTrailInput multiStageBuild(boolean firstStageRepay, String rtnDay, Integer rtnAmount) {
        RtnGoodsTrailInput input = multiStageBaseBuild(firstStageRepay);
        input.setApplyRtnGoodsDay(getDay(rtnDay));
        input.setLoanRtnGoodsPrincipal(rtnAmount);
        return input;

    }

}
