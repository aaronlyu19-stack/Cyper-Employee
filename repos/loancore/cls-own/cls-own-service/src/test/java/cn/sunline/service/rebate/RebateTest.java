package cn.sunline.service.rebate;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfb.proto.*;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.*;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansResp;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static cn.sunline.cls.own.service.tfm.repayPlans.TFMRepayPlansLockTermsCheckFilter.*;

/**
 * <pre>
 * 核心支持返现券相关功能验证
 * </pre>
 * Created by wangtaotao on 2021/6/2.
 */
@Profile("local")
public class RebateTest extends BaseTest {

    @Autowired
    @Qualifier("tfdSetupWithdraw")
    private CommonProcessor tfdSetupWithdraw;
    @Autowired
    @Qualifier("tnqOrder")
    private CommonProcessor tnqOrder;
    @Autowired
    @Qualifier("tfbPPSyn")
    private CommonProcessor tfbPPSyn;
    @Autowired
    @Qualifier("tnqBill")
    private CommonProcessor commonProcessorBill;
    @Autowired
    @Qualifier("tfbTxnAdjReg")
    private CommonProcessor tfbTxnAdjReg;
    @Autowired
    @Qualifier("tfmRepayPlans")
    private CommonProcessor tfmRepayPlans;
    @Autowired
    @Qualifier("tfcRepay")
    private CommonProcessor tfcRepay;
    @Autowired
    @Qualifier("tfbRefundNotice")
    private CommonProcessor tfbRefundNotice;

    /**
     * 1.放款返现:总共三期,首期返现本金:1000\利息:50\担保费:20\提前结清手续费:10
     * 2.返现调账:所有返现成功调减5,应返总额1060
     * 3.还款调整返现:应返本金现减10,应返总额1050
     * 4.还款通知:实返现1050
     * 5.订单查询:查看返现明细
     */
    @Test
    public void test1(){
        // 订单号
        String billNo = btBillNo();
        String exBizOrderId = UUID.randomUUID().toString();
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = loanTestObject("setupwithdraw","订单类等额本息.json",TFDSetupWithdrawReq.class);
        withdrawReq.setApplyNo(SimpleUUIDUtils.generator());
        withdrawReq.setContrNo(SimpleUUIDUtils.generator());
        withdrawReq.getWithdrawReq().setBillNo(billNo);
        withdrawReq.getWithdrawReq().setExBizOrderId(exBizOrderId);
        withdrawReq.getWithdrawReq().setCusOrderNo(SimpleUUIDUtils.generator());
        TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp)tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(tfdSetupWithdrawResp);
        Assert.assertEquals("S_000", tfdSetupWithdrawResp.getRespCode());
        // 查询cls_order
        TNQOrderReq tnqOrderReq = new TNQOrderReq();
        tnqOrderReq.setBillNoList(Lists.newArrayList(billNo));
        TNQOrderResp tnqOrderResp = (TNQOrderResp)tnqOrder.process(tnqOrderReq);
        Assert.assertNotNull(tnqOrderResp);
        Assert.assertEquals("S_000", tnqOrderResp.getRespCode());
        Assert.assertTrue(CollectionUtils.isNotEmpty(tnqOrderResp.getOrderList()));
        Assert.assertEquals(OrderType.WITHDRAW, tnqOrderResp.getOrderList().get(0).getOrderType());
        Assert.assertEquals(new BigDecimal(90000), tnqOrderResp.getOrderList().get(0).getOrderAmt());
        Assert.assertEquals(new BigDecimal(0), tnqOrderResp.getOrderList().get(0).getDealAmt());
        Assert.assertEquals(OrderStatus.J, tnqOrderResp.getOrderList().get(0).getOrderStatus());
        // 支付回调
        TFBPPSynReq tfbppSynReq = loanTestObject("ppsyn", "放款返现.json", TFBPPSynReq.class);
        tfbppSynReq.setBillNo(billNo);
        tfbppSynReq.setExBizOrderId(exBizOrderId);
        List<ScheduleReq> scheduleList = tfbppSynReq.getScheduleList();
        for (int i = 0; i < scheduleList.size(); i++) {
            ScheduleReq scheduleReq = scheduleList.get(i);
            scheduleReq.setTermId(billNo + i);
        }
        PushResp pushResp = (PushResp)tfbPPSyn.process(tfbppSynReq);
        Assert.assertNotNull(pushResp);
        Assert.assertEquals("S_000", pushResp.getRespCode());
        // 查询cls_order
        TNQOrderResp tnqOrderResp1 = (TNQOrderResp)tnqOrder.process(tnqOrderReq);
        Assert.assertNotNull(tnqOrderResp1);
        Assert.assertEquals("S_000", tnqOrderResp1.getRespCode());
        Assert.assertTrue(CollectionUtils.isNotEmpty(tnqOrderResp1.getOrderList()));
        Assert.assertEquals(OrderType.WITHDRAW, tnqOrderResp1.getOrderList().get(0).getOrderType());
        Assert.assertEquals(new BigDecimal(90000), tnqOrderResp1.getOrderList().get(0).getOrderAmt());
        Assert.assertEquals(new BigDecimal(90000), tnqOrderResp1.getOrderList().get(0).getDealAmt());
        Assert.assertEquals(OrderStatus.S, tnqOrderResp1.getOrderList().get(0).getOrderStatus());
        // 查询tnqBill查看返现明细
        ClsTxnContext<TNQBillReq, TNQBillResp> context = new ClsTxnContext<>();
        TNQBillReq req = new TNQBillReq();
        req.setBillNos(Lists.newArrayList(billNo));
        req.setRange("T");
        context.setReqInfo(req);
        TNQBillResp tnqBillResp = (TNQBillResp)commonProcessorBill.process(req);
        LoanTermNewItem loanTermNewItem = tnqBillResp.getLoanList().get(0).getTermList().get(0);
        List<LoanBnpNewItem> bnpList = loanTermNewItem.getBnpList();
        Assert.assertEquals(new BigDecimal(1000), schdTotRebateAmt("PRINCIPAL",bnpList));
        Assert.assertEquals(new BigDecimal(50), schdTotRebateAmt("INTEREST",bnpList));
        Assert.assertEquals(new BigDecimal(20), schdTotRebateAmt("GUARANTEE_FEE",bnpList));
        Assert.assertEquals(new BigDecimal(10), schdTotRebateAmt("ADV_SETTLE_FEE",bnpList));
        // 工单调账所有应还返现减5
        TFBTxnAdjRegReq tfbTxnAdjRegReq = new TFBTxnAdjRegReq();
        List<TxnAdj> txnAdjs = Lists.newArrayList();
        List<String> bnpTypes = Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE");
        for (String bnpType : bnpTypes) {
            TxnAdj txnAdj = new TxnAdj();
            txnAdj.setTxnAmt(new BigDecimal(5));
            txnAdj.setBnpType(bnpType);
            txnAdj.setTxnCode(getTxnCode(bnpType));
            txnAdj.setAuditResult(AuditResult.S);
            txnAdj.setAuditMemo("111");
            txnAdj.setTermId(loanTermNewItem.getTermId());
            txnAdjs.add(txnAdj);
        }
        tfbTxnAdjRegReq.setTxnAdjList(txnAdjs);
        tfbTxnAdjRegReq.setExTxnSeq(exBizOrderId);
        tfbTxnAdjRegReq.setBillNo(billNo);
        KC.threadLocal.setUserId("test");
        TFBTxnAdjRegResp txnAdjRegResp = (TFBTxnAdjRegResp)tfbTxnAdjReg.process(tfbTxnAdjRegReq);
        // 查询tnqBill查看返现明细
        TNQBillResp tnqBillResp1 = (TNQBillResp)commonProcessorBill.process(req);
        List<LoanBnpNewItem> bnpList1 = tnqBillResp1.getLoanList().get(0).getTermList().get(0).getBnpList();
        Assert.assertEquals(new BigDecimal(995), schdTotRebateAmt("PRINCIPAL",bnpList1));
        Assert.assertEquals(new BigDecimal(45), schdTotRebateAmt("INTEREST",bnpList1));
        Assert.assertEquals(new BigDecimal(15), schdTotRebateAmt("GUARANTEE_FEE",bnpList1));
        Assert.assertEquals(new BigDecimal(5), schdTotRebateAmt("ADV_SETTLE_FEE",bnpList1));

        // 锁单
        TFMRepayPlansReq repayPlansReq = new TFMRepayPlansReq();
        repayPlansReq.setUid("cyy000055");
        repayPlansReq.setLockAmount(new BigDecimal(33000));
        repayPlansReq.setBillNoList(Lists.newArrayList(billNo));
        repayPlansReq.setDeductType(DeductType.MANUAL_REPAY);
        repayPlansReq.setOrigExtBizOrderId(exBizOrderId);
        repayPlansReq.setProductGroupType(ProductGroupType.D);
        repayPlansReq.setContrNo(tfdSetupWithdrawResp.getContrNo());
        LockTermDetail lockTermDetail = new LockTermDetail();
        lockTermDetail.setLoanTermDetails(new Gson().toJson(Lists.newArrayList(loanTermNewItem.getTermId())));
        repayPlansReq.setLockTermDetails(new Gson().toJson(lockTermDetail));
        TFMRepayPlansResp repayPlansResp = (TFMRepayPlansResp)tfmRepayPlans.process(repayPlansReq);
        Assert.assertNotNull(repayPlansResp);
        Assert.assertEquals("S_000", repayPlansResp.getRespCode());
        // 入账,将第一期本金还完,并调账应返本金现减10
        RepayIncomeReq repayIncomeReq = new RepayIncomeReq();
        repayIncomeReq.setUid("cyy000055");
        repayIncomeReq.setOrigExtBizOrderId(exBizOrderId);
        repayIncomeReq.setRepayDate(new Date());
        repayIncomeReq.setTotalAmount(new BigDecimal(3300));
        repayIncomeReq.setBillNoList(Lists.newArrayList(billNo));
        IncomeBo incomeBo = new IncomeBo();
        incomeBo.setIncomeNo(1);
        incomeBo.setExtBizOrderId(UUID.randomUUID().toString());
        incomeBo.setAmount(new BigDecimal(3300));
        incomeBo.setChannel("test");
        IncomeOrderTrial incomeOrderTrial1 = loanTestObject("repay", "还款返现.json", IncomeOrderTrial.class);
        List<IncomeOrderTrial> incomeOrderTrials = Lists.newArrayList(incomeOrderTrial1);
        for (IncomeOrderTrial incomeOrderTrial : incomeOrderTrials) {
            incomeOrderTrial.setBillNo(billNo);
            List<IncomePlanTrial> incomePlanTrialList = incomeOrderTrial.getIncomePlanTrialList();
            for (IncomePlanTrial incomePlanTrial : incomePlanTrialList) {
                incomePlanTrial.setTermId(loanTermNewItem.getTermId());
            }
        }
        incomeBo.setIncomeOrderTrialList(incomeOrderTrials);
        List<IncomeBo> repayIncomeBos = Lists.newArrayList(incomeBo);
        repayIncomeReq.setRepayIncomeBos(repayIncomeBos);
        RepayIncomeResp repayIncomeResp = (RepayIncomeResp)tfcRepay.process(repayIncomeReq);
        Assert.assertNotNull(repayIncomeResp);
        Assert.assertEquals("S_000", repayIncomeResp.getRespCode());

        // 查询tnqBill查看返现明细
        TNQBillResp tnqBillResp2 = (TNQBillResp)commonProcessorBill.process(req);
        List<LoanBnpNewItem> bnpList2 = tnqBillResp2.getLoanList().get(0).getTermList().get(0).getBnpList();
        Assert.assertEquals(new BigDecimal(985), schdTotRebateAmt("PRINCIPAL",bnpList2));
        Assert.assertEquals(new BigDecimal(45), schdTotRebateAmt("INTEREST",bnpList2));
        Assert.assertEquals(new BigDecimal(15), schdTotRebateAmt("GUARANTEE_FEE",bnpList2));
        Assert.assertEquals(new BigDecimal(5), schdTotRebateAmt("ADV_SETTLE_FEE",bnpList2));

        // 退款通知

        // 应退
        TFBRefundNoticeReq tfbRefundNoticeReq = loanTestObject("refund", "应退款返现.json", TFBRefundNoticeReq.class);
        tfbRefundNoticeReq.setBillNo(billNo);
        tfbRefundNoticeReq.setRefundSerNo(exBizOrderId);
        List<TFBRefundNoticeReq.RebateDetail> rebateDetails = tfbRefundNoticeReq.getRebateDetails();
        for (TFBRefundNoticeReq.RebateDetail rebateDetail : rebateDetails) {
            rebateDetail.setTermId(loanTermNewItem.getTermId());
        }
        tfbRefundNoticeReq.setRefundAmt(new BigDecimal(1050));
        tfbRefundNotice.process(tfbRefundNoticeReq);
        // 实退
        tfbRefundNoticeReq.setRefundType(RefundType.REFUNDED_REBATE.name());
        tfbRefundNoticeReq.setRefundSerNo(UUID.randomUUID().toString());
        tfbRefundNotice.process(tfbRefundNoticeReq);

        // 查询tnqBill查看返现明细
        TNQBillResp tnqBillResp3 = (TNQBillResp)commonProcessorBill.process(req);
        List<LoanBnpNewItem> bnpList3 = tnqBillResp3.getLoanList().get(0).getTermList().get(0).getBnpList();
        Assert.assertEquals(new BigDecimal(985), schdTotRebateAmt("PRINCIPAL",bnpList3));
        Assert.assertEquals(new BigDecimal(45), schdTotRebateAmt("INTEREST",bnpList3));
        Assert.assertEquals(new BigDecimal(15), schdTotRebateAmt("GUARANTEE_FEE",bnpList3));
        Assert.assertEquals(new BigDecimal(5), schdTotRebateAmt("ADV_SETTLE_FEE",bnpList3));
        Assert.assertEquals(new BigDecimal(985), rebatedAmt("PRINCIPAL",bnpList3));
        Assert.assertEquals(new BigDecimal(45), rebatedAmt("INTEREST",bnpList3));
        Assert.assertEquals(new BigDecimal(15), rebatedAmt("GUARANTEE_FEE",bnpList3));
        Assert.assertEquals(new BigDecimal(5), rebatedAmt("ADV_SETTLE_FEE",bnpList3));
    }

    private String getTxnCode(String bnpType) {
        if ("PRINCIPAL".equals(bnpType)) {
            return TxnCode.G549.name();
        }
        if ("INTEREST".equals(bnpType)) {
            return TxnCode.G551.name();
        }
        if ("GUARANTEE_FEE".equals(bnpType)) {
            return TxnCode.G553.name();
        }
        if ("ADV_SETTLE_FEE".equals(bnpType)) {
            return TxnCode.G555.name();
        }
        return null;
    }

    private BigDecimal schdTotRebateAmt(String bnpType, List<LoanBnpNewItem> bnpList) {
        return bnpList.stream()
                .filter(loanBnpNewItem -> loanBnpNewItem.getBnpType().equals(bnpType))
                .map(LoanBnpNewItem::getSchdTotRebateAmt)
                .findFirst().orElse(BigDecimal.ZERO);
    }
    private BigDecimal rebatedAmt(String bnpType, List<LoanBnpNewItem> bnpList) {
        return bnpList.stream()
                .filter(loanBnpNewItem -> loanBnpNewItem.getBnpType().equals(bnpType))
                .map(LoanBnpNewItem::getRebatedAmt)
                .findFirst().orElse(BigDecimal.ZERO);
    }
}
