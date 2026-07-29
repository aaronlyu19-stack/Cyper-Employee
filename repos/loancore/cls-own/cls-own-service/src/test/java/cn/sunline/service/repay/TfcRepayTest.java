package cn.sunline.service.repay;

import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentStagePlanV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.req.TrialDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanOrderItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeBo;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayIncomeReq;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayIncomeResp;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepaymentDetail;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayDetail;
import cn.sunline.cls.own.service.delegator.FeecalculatorEnhanceDelegator;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/9/2.
 */
@Ignore
public class TfcRepayTest extends BaseTest {

    @Autowired
    private RepayPrepare repayPrepare;
    @Autowired
    @Qualifier("repayApply")
    private CommonProcessor repayApply;
    @Autowired
    @Qualifier("tnqBill")
    private CommonProcessor tnqBill;
    @Autowired
    @Qualifier("tnqOrder")
    private CommonProcessor tnqOrder;
    @Autowired
    @Qualifier("tfcRepay")
    private CommonProcessor tfcRepay;
    @Autowired
    private FeecalculatorEnhanceDelegator feecalculatorDelegator;
    @Autowired
    @Qualifier("tfmCancelRepayPlans")
    private CommonProcessor tfmCancelRepayPlans;

    /**
     * 订单制锁单
     * 单订单多分期
     */
    @Test
    public void test1(){
        String billNo = repayPrepare.createOrder();
        TNQBillReq tnqBillReq = new TNQBillReq();
        tnqBillReq.setBillNos(Lists.newArrayList(billNo));
        tnqBillReq.setRange("T");
        TNQBillResp tnqBillResp = (TNQBillResp) tnqBill.process(tnqBillReq);

        Assert.assertNotNull(tnqBillResp);
        List<LoanInfoNewItem> loanList = tnqBillResp.getLoanList();
        Assert.assertNotNull(loanList);
        LoanInfoNewItem loanInfo = loanList.get(0);
        String termId = loanInfo.getTermList().stream().map(LoanTermNewItem::getTermId).findFirst().orElse(null);
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(loanInfo.getUnpaidAmt().intValue());
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        RepayDetail repayDetail = new RepayDetail();
        repayDetail.setBillNo(loanInfo.getBillNo());
        repayDetail.setLockTermDetails(Lists.newArrayList(termId));
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetail));

        try {
            RepayApplyResp repayApplyResp = (RepayApplyResp) repayApply.process(repayApplyReq);

            Assert.assertNotNull(repayApplyResp);
            Assert.assertEquals(SuccessType.Y.name(), repayApplyResp.getSuccessInd());


            // 查询锁单流水号
            TNQOrderReq tnqOrderReq = new TNQOrderReq();
            tnqOrderReq.setExTxnSeq(repayApplyReq.getOrigExtBizOrderId());
            TNQOrderResp tnqOrderResp = (TNQOrderResp)tnqOrder.process(tnqOrderReq);
            Assert.assertNotNull(tnqOrderResp);
            List<LoanOrderItem> orderList = tnqOrderResp.getOrderList();
            Assert.assertNotNull(orderList);

            LoanOrderItem loanOrder = orderList.stream().filter(loanOrderItem -> StringUtils.isNotBlank(loanOrderItem.getBillNo())).findFirst().orElse(null);
            Assert.assertNotNull(loanOrder);


            // 校验分期锁定状态
            TNQBillResp tnqBillResp1 = (TNQBillResp) tnqBill.process(tnqBillReq);
            Assert.assertNotNull(tnqBillResp1);
            Assert.assertNotNull(tnqBillResp1.getLoanList());

            // 还款入账
            RepayIncomeReq repayIncomeReq = new RepayIncomeReq();
            repayIncomeReq.setUid(repayApplyReq.getUid());
            repayIncomeReq.setOrigExtBizOrderId(repayApplyReq.getOrigExtBizOrderId());
            repayIncomeReq.setRepayDate(new Date());
            repayIncomeReq.setTotalAmount(loanInfo.getUnpaidAmt());
            repayIncomeReq.setBillNoList(Lists.newArrayList(loanInfo.getBillNo()));
            String extBizOrderId = UUID.randomUUID().toString();
            IncomeBo incomeBo = new IncomeBo();
            incomeBo.setIncomeNo(1);
            incomeBo.setExtBizOrderId(extBizOrderId);
            incomeBo.setAmount(loanInfo.getUnpaidAmt());
            incomeBo.setChannel("WeChatPay_1495024112");
            RepaymentTrialReqV3 repaymentTrialReqV3 = buildRepaymentTrialReqV3(repayIncomeReq, loanInfo, extBizOrderId);
            RepaymentTrialRespV3 repaymentTrialRespV3 = feecalculatorDelegator.repayTrial(repaymentTrialReqV3);
            List<RepaymentDetailByDeduct> repaymentDetailByDeducts = repaymentTrialRespV3.getRepaymentDetailByDeducts();
            List<RepaymentDetail> repaymentDetails = convertRepayDetail(repaymentDetailByDeducts);
            Map<String, RepaymentDetail> repaymentDetailByDeductsGroup = repaymentDetails.stream().collect(Collectors.toMap(RepaymentDetail::getBizSerial, repaymentDetail -> repaymentDetail));
            RepaymentDetail repaymentDetail = repaymentDetailByDeductsGroup.get(extBizOrderId);
            List<IncomeOrderTrial> repaymentOrderInfos = repaymentDetail.getRepaymentOrderInfos();
            incomeBo.setIncomeOrderTrialList(repaymentOrderInfos);
            repayIncomeReq.setRepayIncomeBos(Lists.newArrayList(incomeBo));
            // 检验参数非负: 需要检验将开关打开
            this.makeNegativeCase(repayIncomeReq, true);
            RepayIncomeResp repayIncomeResp = (RepayIncomeResp) tfcRepay.process(repayIncomeReq);
            Assert.assertNotNull(repayIncomeResp);
            Assert.assertEquals("S_000", repayIncomeResp.getRespCode());
        } finally {
            // 解锁订单
            TFMCancelRepayPlansReq cancelRepayPlansReq = new TFMCancelRepayPlansReq();
            cancelRepayPlansReq.setOrigExtBizOrderId(repayApplyReq.getOrigExtBizOrderId());
            TFMCancelRepayPlansResp cancelRepayPlansResp = (TFMCancelRepayPlansResp) tfmCancelRepayPlans.process(cancelRepayPlansReq);
            Assert.assertNotNull(cancelRepayPlansResp);
            Assert.assertEquals("S_000", cancelRepayPlansResp.getRespCode());
        }

    }

    /**
     * 试算RepaymentDetailByDeduct对象映射RepaymentDetail
     *
     * @param repaymentDetailByDeducts
     * @return
     */
    private List<RepaymentDetail> convertRepayDetail(List<RepaymentDetailByDeduct> repaymentDetailByDeducts) {
        Gson gson = new Gson();
        return gson.fromJson(gson.toJson(repaymentDetailByDeducts), new TypeToken<List<RepaymentDetail>>() {
        }.getType());
    }

    /**
     * 构建订单制入账试算请求
     *
     * @param req
     * @param loanInfo
     * @param extBizOrderId
     * @return
     */
    private RepaymentTrialReqV3 buildRepaymentTrialReqV3(RepayIncomeReq req, LoanInfoNewItem loanInfo, String extBizOrderId) {
        RepaymentTrialReqV3 repaymentTrialReqV3 = new RepaymentTrialReqV3();
        repaymentTrialReqV3.setRepayDate(req.getRepayDate());
        repaymentTrialReqV3.setTrialType(TrialTypeEnum.BY_AMOUNT);
        repaymentTrialReqV3.setTrialDeducts(convertTrialDeduct(loanInfo, extBizOrderId));
        repaymentTrialReqV3.setRepayAmount(req.getTotalAmount().intValue());
        repaymentTrialReqV3.setOrderList(buildRepaymentOrder(loanInfo));

        return repaymentTrialReqV3;
    }

    /**
     * 映射试算RepaymentOrder
     *
     * @param loanInfo
     * @return
     */
    private List<RepaymentOrderV3> buildRepaymentOrder(LoanInfoNewItem loanInfo) {
        List<RepaymentOrderV3> repaymentOrderV3s = Lists.newArrayList();
        RepaymentOrderV3 repaymentOrderV3 = new RepaymentOrderV3();
        repaymentOrderV3.setOrderNo(loanInfo.getBillNo());
        repaymentOrderV3.setUid(loanInfo.getUid());
        repaymentOrderV3.setRepayStagePlanList(convertRepayStagePlan(loanInfo.getTermList()));
        repaymentOrderV3s.add(repaymentOrderV3);
        return repaymentOrderV3s;
    }

    /**
     * 映射试算RepaymentStagePlan
     *
     * @param repayTermInfos
     * @return
     */
    private List<RepaymentStagePlanV3> convertRepayStagePlan(List<LoanTermNewItem> repayTermInfos) {
        List<RepaymentStagePlanV3> repaymentStagePlanV3s = Lists.newArrayList();
        for (LoanTermNewItem repayTermInfo : repayTermInfos) {
            RepaymentStagePlanV3 repaymentStagePlanV3 = new RepaymentStagePlanV3();
            repaymentStagePlanV3.setStagePlanNo(repayTermInfo.getTermId());
            repaymentStagePlanV3.setStageNo(Integer.valueOf(repayTermInfo.getTermNo()));
            repaymentStagePlanV3s.add(repaymentStagePlanV3);
        }
        return repaymentStagePlanV3s;
    }


    /**
     * 转换试算单
     *
     * @return
     */
    private List<TrialDeduct> convertTrialDeduct(LoanInfoNewItem loanInfo, String extBizOrderId) {
        List<TrialDeduct> trialDeducts = Lists.newArrayList();
        TrialDeduct trialDeduct = new TrialDeduct();
        trialDeduct.setBizSerial(extBizOrderId);
        trialDeduct.setTrialAmount(loanInfo.getUnpaidAmt().intValue());
        trialDeduct.setTrialComponents(Arrays.asList(ComponentsEnum.values()));
        trialDeduct.setOrder(1);
        trialDeducts.add(trialDeduct);
        return trialDeducts;
    }

    /**
     * 制造不合规还款入账参数
     * @param repayIncomeReq
     * @param isOn
     */
    private void makeNegativeCase(RepayIncomeReq repayIncomeReq, boolean isOn) {
        if (!isOn) return;
        repayIncomeReq.setTotalAmount(new BigDecimal("-12"));
        // repayIncomeReq.getRepayIncomeBos().get(0).setAmount(new BigDecimal("-12"));
        // repayIncomeReq.getRepayIncomeBos().get(0).getIncomeOrderTrialList().get(0).setAmount(new BigDecimal("-12"));
        // repayIncomeReq.getRepayIncomeBos().get(0).getIncomeOrderTrialList().get(0).setRepayAmount(new BigDecimal("-12"));
        // repayIncomeReq.getRepayIncomeBos().get(0).getIncomeOrderTrialList().get(0).setLeftAmount(new BigDecimal("-12"));
        // repayIncomeReq.getRepayIncomeBos().get(0).getIncomeOrderTrialList().get(0).setEarlySettleAmount(new BigDecimal("-12"));
        // repayIncomeReq.getRepayIncomeBos().get(0).getIncomeOrderTrialList().get(0).getIncomePlanTrialList().get(0).setAmount(new BigDecimal("-12"));
        // repayIncomeReq.getRepayIncomeBos().get(0).getIncomeOrderTrialList().get(0).getIncomePlanTrialList().get(0).setRepayAmount(new BigDecimal("-12"));
        // repayIncomeReq.getRepayIncomeBos().get(0).getIncomeOrderTrialList().get(0).getIncomePlanTrialList().get(0).setLeftAmount(new BigDecimal("-12"));

    }
}
