package cn.sunline.service.maintest.adjust;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.util.LoanInfoMapping;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegResp;
import cn.sunline.cls.own.service.api.tfb.proto.TxnAdj;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.cls.param.enums.BnpTypeEnum;
import cn.sunline.cls.param.enums.SubBnpTypeEnum;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.maintest.withdraw.WithDrawService;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <pre>
 * 工单调账相关单元测试
 * </pre>
 * Created by wangtaotao on 2022/7/18.
 */
@Ignore
public class TnxAdjTest extends BaseTest {

    @Autowired
    @Qualifier("tfbTxnAdjReg")
    private CommonProcessor tfbTxnAdjReg;
    @Autowired
    @Qualifier("tnqBill")
    private CommonProcessor commonProcessorBill;
    @Autowired
    private WithDrawService withDrawService;

    @Value("classpath:withdraw/订单制放款有保费.json")
    private Resource orderWithDrawWithGuar;
    @Value("classpath:ppsyn/订单制放款有保费.json")
    private Resource orderPpsynWithGuar;
    @Value("classpath:withdraw/订单制返现.json")
    private Resource orderWithDrawWithRebate;
    @Value("classpath:ppsyn/订单制返现.json")
    private Resource orderPpsynWithRebate;
    @Value("classpath:withdraw/订单制放款双保费.json")
    private Resource orderWithDrawWithSubGuar;
    @Value("classpath:ppsyn/订单制放款双保费.json")
    private Resource orderPpsynWithSubGuar;

    /**
     * 本金、利息、担保费相关成分调增
     */
    @Test
    public void normalAdjUpTest() {
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithGuar, orderPpsynWithGuar);
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList(billNo));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        LoanInfoNewItem loanInfoNewItem = respInfo.getLoanList().get(0);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        List<TxnAdj> txnAdjList = Lists.newArrayList();
        for (LoanTermNewItem loanTermNewItem : termList) {
            txnAdjList.add(geneTxn(100, BucketConstants.PRINCIPAL, TxnCode.G205.name(), "本金调增", loanTermNewItem.getTermId()));
            txnAdjList.add(geneTxn(10, BucketConstants.INTEREST, TxnCode.G207.name(), "利息调增", loanTermNewItem.getTermId()));
            txnAdjList.add(geneTxn(20, BucketConstants.GUARANTEE_FEE, TxnCode.G547.name(), "担保费调增", loanTermNewItem.getTermId()));
        }
        TFBTxnAdjRegReq adjRegReq = new TFBTxnAdjRegReq();
        adjRegReq.setTxnAdjList(txnAdjList);
        adjRegReq.setExTxnSeq(UUID.randomUUID().toString());
        adjRegReq.setBillNo(billNo);
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        KC.threadLocal.setUserId(Constants.USER_ID);
        TFBTxnAdjRegResp adjRegResp = (TFBTxnAdjRegResp) tfbTxnAdjReg.process(adjRegReq);
        Assert.assertNotNull(adjRegResp);
        Assert.assertEquals("S_000", adjRegResp.getRespCode());

        TNQBillReq req2 = new TNQBillReq();
        req2.setBillNos(Lists.newArrayList(billNo));
        req2.setRange(QueryRange.T.name());
        TNQBillResp respInfo2 = (TNQBillResp) commonProcessorBill.process(req2);
        List<LoanTermNewItem> termList1 = respInfo2.getLoanList().get(0).getTermList();
        for (LoanTermNewItem loanTermNewItem : termList1) {
            this.checkTermAmt(loanTermNewItem);
            Assert.assertEquals(-100, LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.PRINCIPAL, loanTermNewItem).intValue());
            Assert.assertEquals(-10, LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.INTEREST, loanTermNewItem).intValue());
            Assert.assertEquals(-20, LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.GUARANTEE_FEE, loanTermNewItem).intValue());
        }
        TNQBillResp respInfo1 = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());
        String termReduceAdjust = respInfo1.getLoanList().stream().map(LoanInfoNewItem::getTermList).flatMap(Collection::stream).map(LoanTermNewItem::getTermReduceAdjust).collect(Collectors.joining(","));
        Assert.assertEquals("N,N,N",termReduceAdjust);
    }

    /**
     * 本金、利息、担保费相关成分调减
     */
    @Test
    public void normalAdjDownTest() {
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithGuar, orderPpsynWithGuar);
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList(billNo));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        LoanInfoNewItem loanInfoNewItem = respInfo.getLoanList().get(0);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        List<TxnAdj> txnAdjList = Lists.newArrayList();
        for (LoanTermNewItem loanTermNewItem : termList) {
            txnAdjList.add(geneTxn(-100, BucketConstants.PRINCIPAL, TxnCode.G206.name(), "本金调减", loanTermNewItem.getTermId()));
            txnAdjList.add(geneTxn(-10, BucketConstants.INTEREST, TxnCode.G208.name(), "利息调减", loanTermNewItem.getTermId()));
            txnAdjList.add(geneTxn(-20, BucketConstants.GUARANTEE_FEE, TxnCode.G548.name(), "担保费调减", loanTermNewItem.getTermId()));
        }
        TFBTxnAdjRegReq adjRegReq = new TFBTxnAdjRegReq();
        adjRegReq.setTxnAdjList(txnAdjList);
        adjRegReq.setExTxnSeq(UUID.randomUUID().toString());
        adjRegReq.setBillNo(billNo);
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        KC.threadLocal.setUserId(Constants.USER_ID);
        TFBTxnAdjRegResp adjRegResp = (TFBTxnAdjRegResp) tfbTxnAdjReg.process(adjRegReq);
        Assert.assertNotNull(adjRegResp);
        Assert.assertEquals("S_000", adjRegResp.getRespCode());

        TNQBillReq req2 = new TNQBillReq();
        req2.setBillNos(Lists.newArrayList(billNo));
        req2.setRange(QueryRange.T.name());
        TNQBillResp respInfo2 = (TNQBillResp) commonProcessorBill.process(req2);
        List<LoanTermNewItem> termList1 = respInfo2.getLoanList().get(0).getTermList();
        for (LoanTermNewItem loanTermNewItem : termList1) {
            this.checkTermAmt(loanTermNewItem);
            Assert.assertEquals(100, LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.PRINCIPAL, loanTermNewItem).intValue());
            Assert.assertEquals(10, LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.INTEREST, loanTermNewItem).intValue());
            Assert.assertEquals(20, LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.GUARANTEE_FEE, loanTermNewItem).intValue());
        }
        TNQBillResp respInfo1 = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());
        String termReduceAdjust = respInfo1.getLoanList().stream().map(LoanInfoNewItem::getTermList).flatMap(Collection::stream).map(LoanTermNewItem::getTermReduceAdjust).collect(Collectors.joining(","));
        Assert.assertEquals("Y,Y,Y",termReduceAdjust);
    }

    /**
     * 利息、担保费相关返现成分调增
     */
    @Test
    public void rebateAdjUpTest() {
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithRebate, orderPpsynWithRebate);
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList(billNo));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        LoanInfoNewItem loanInfoNewItem = respInfo.getLoanList().get(0);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        List<TxnAdj> txnAdjList = Lists.newArrayList();
        LoanTermNewItem loanTermNewItem = termList.get(0);
        BigDecimal termOrigRebatedAmt = loanTermNewItem.getSchdTotRebateAmt();
        txnAdjList.add(geneTxn(10, BucketConstants.INTEREST, TxnCode.G551.name(), "返现利息调增", loanTermNewItem.getTermId()));
        txnAdjList.add(geneTxn(20, BucketConstants.GUARANTEE_FEE, TxnCode.G553.name(), "返现担保费调增", loanTermNewItem.getTermId()));
        TFBTxnAdjRegReq adjRegReq = new TFBTxnAdjRegReq();
        adjRegReq.setTxnAdjList(txnAdjList);
        adjRegReq.setExTxnSeq(UUID.randomUUID().toString());
        adjRegReq.setBillNo(billNo);
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        KC.threadLocal.setUserId(Constants.USER_ID);
        TFBTxnAdjRegResp adjRegResp = (TFBTxnAdjRegResp) tfbTxnAdjReg.process(adjRegReq);
        Assert.assertNotNull(adjRegResp);
        Assert.assertEquals("S_000", adjRegResp.getRespCode());

        TNQBillReq req2 = new TNQBillReq();
        req2.setBillNos(Lists.newArrayList(billNo));
        req2.setRange(QueryRange.T.name());
        TNQBillResp respInfo2 = (TNQBillResp) commonProcessorBill.process(req2);
        List<LoanTermNewItem> termList1 = respInfo2.getLoanList().get(0).getTermList();
        termList1.forEach(this::checkTermAmt);
        LoanTermNewItem loanTermNewItem1 = termList1.get(0);
        BigDecimal termRebatedAmt = loanTermNewItem1.getSchdTotRebateAmt();
        Assert.assertEquals(30, termRebatedAmt.subtract(termOrigRebatedAmt).intValue());
        TNQBillResp respInfo1 = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());
        String termReduceAdjust = respInfo1.getLoanList().stream().map(LoanInfoNewItem::getTermList).flatMap(Collection::stream).map(LoanTermNewItem::getTermReduceAdjust).collect(Collectors.joining(","));
        Assert.assertEquals("N,N,N,N,N,N",termReduceAdjust);
    }

    /**
     * 利息、担保费相关返现成分调减
     */
    @Test
    public void rebateAdjDownTest() {
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithRebate, orderPpsynWithRebate);
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList(billNo));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        LoanInfoNewItem loanInfoNewItem = respInfo.getLoanList().get(0);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        List<TxnAdj> txnAdjList = Lists.newArrayList();
        LoanTermNewItem loanTermNewItem = termList.get(0);
        BigDecimal termOrigRebatedAmt = loanTermNewItem.getSchdTotRebateAmt();
        txnAdjList.add(geneTxn(-10, BucketConstants.INTEREST, TxnCode.G552.name(), "返现利息调减", loanTermNewItem.getTermId()));
        txnAdjList.add(geneTxn(-20, BucketConstants.GUARANTEE_FEE, TxnCode.G554.name(), "返现担保费调减", loanTermNewItem.getTermId()));
        TFBTxnAdjRegReq adjRegReq = new TFBTxnAdjRegReq();
        adjRegReq.setTxnAdjList(txnAdjList);
        adjRegReq.setExTxnSeq(UUID.randomUUID().toString());
        adjRegReq.setBillNo(billNo);
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        KC.threadLocal.setUserId(Constants.USER_ID);
        TFBTxnAdjRegResp adjRegResp = (TFBTxnAdjRegResp) tfbTxnAdjReg.process(adjRegReq);
        Assert.assertNotNull(adjRegResp);
        Assert.assertEquals("S_000", adjRegResp.getRespCode());

        TNQBillReq req2 = new TNQBillReq();
        req2.setBillNos(Lists.newArrayList(billNo));
        req2.setRange(QueryRange.T.name());
        TNQBillResp respInfo2 = (TNQBillResp) commonProcessorBill.process(req2);
        List<LoanTermNewItem> termList1 = respInfo2.getLoanList().get(0).getTermList();
        termList1.forEach(this::checkTermAmt);
        LoanTermNewItem loanTermNewItem1 = termList1.get(0);
        BigDecimal termRebatedAmt = loanTermNewItem1.getSchdTotRebateAmt();
        Assert.assertEquals(-30, termRebatedAmt.subtract(termOrigRebatedAmt).intValue());
        TNQBillResp respInfo1 = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());
        String termReduceAdjust = respInfo1.getLoanList().stream().map(LoanInfoNewItem::getTermList).flatMap(Collection::stream).map(LoanTermNewItem::getTermReduceAdjust).collect(Collectors.joining(","));
        Assert.assertEquals("N,N,N,N,N,N",termReduceAdjust);
    }

    /**
     * 担保费子成分调增
     */
    @Test
    public void subGuarAdjUpTest() {
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithSubGuar, orderPpsynWithSubGuar);
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList(billNo));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        LoanInfoNewItem loanInfoNewItem = respInfo.getLoanList().get(0);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        List<TxnAdj> txnAdjList = Lists.newArrayList();
        for (LoanTermNewItem loanTermNewItem : termList) {
            txnAdjList.add(geneTxn(100, BucketConstants.GUARANTEE_FEE, TxnCode.G557.name(), "担保费-切点内子成分调增", loanTermNewItem.getTermId()));
            txnAdjList.add(geneTxn(10, BucketConstants.GUARANTEE_FEE, TxnCode.G559.name(), "担保费-切点外子成分调增", loanTermNewItem.getTermId()));
            txnAdjList.add(geneTxn(110, BucketConstants.GUARANTEE_FEE, TxnCode.G547.name(), "担保费调增", loanTermNewItem.getTermId()));
        }
        TFBTxnAdjRegReq adjRegReq = new TFBTxnAdjRegReq();
        adjRegReq.setTxnAdjList(txnAdjList);
        adjRegReq.setExTxnSeq(UUID.randomUUID().toString());
        adjRegReq.setBillNo(billNo);
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        KC.threadLocal.setUserId(Constants.USER_ID);
        TFBTxnAdjRegResp adjRegResp = (TFBTxnAdjRegResp) tfbTxnAdjReg.process(adjRegReq);
        Assert.assertNotNull(adjRegResp);
        Assert.assertEquals("S_000", adjRegResp.getRespCode());

        TNQBillReq req2 = new TNQBillReq();
        req2.setBillNos(Lists.newArrayList(billNo));
        req2.setRange(QueryRange.T.name());
        TNQBillResp respInfo2 = (TNQBillResp) commonProcessorBill.process(req2);
        List<LoanTermNewItem> termList1 = respInfo2.getLoanList().get(0).getTermList();
        for (LoanTermNewItem loanTermNewItem : termList1) {
            this.checkTermAmt(loanTermNewItem);
            Assert.assertEquals(-100, LoanInfoMapping.getSubBnpAdjAmt(SubBnpTypeEnum.GUARANTEE_FEE_IN, loanTermNewItem).intValue());
            Assert.assertEquals(-10, LoanInfoMapping.getSubBnpAdjAmt(SubBnpTypeEnum.GUARANTEE_FEE_OUT, loanTermNewItem).intValue());
        }
        TNQBillResp respInfo1 = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());
        String termReduceAdjust = respInfo1.getLoanList().stream().map(LoanInfoNewItem::getTermList).flatMap(Collection::stream).map(LoanTermNewItem::getTermReduceAdjust).collect(Collectors.joining(","));
        Assert.assertEquals("N,N,N",termReduceAdjust);
    }

    /**
     * 担保费子成分调减
     */
    @Test
    public void subGuarAdjDownTest() {
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithSubGuar, orderPpsynWithSubGuar);
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList(billNo));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        LoanInfoNewItem loanInfoNewItem = respInfo.getLoanList().get(0);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        List<TxnAdj> txnAdjList = Lists.newArrayList();
        for (LoanTermNewItem loanTermNewItem : termList) {
            txnAdjList.add(geneTxn(-100, BucketConstants.GUARANTEE_FEE, TxnCode.G558.name(), "担保费-切点内子成分调减", loanTermNewItem.getTermId()));
            txnAdjList.add(geneTxn(-10, BucketConstants.GUARANTEE_FEE, TxnCode.G560.name(), "担保费-切点外子成分调减", loanTermNewItem.getTermId()));
            txnAdjList.add(geneTxn(-110, BucketConstants.GUARANTEE_FEE, TxnCode.G548.name(), "担保费调减", loanTermNewItem.getTermId()));
        }
        TFBTxnAdjRegReq adjRegReq = new TFBTxnAdjRegReq();
        adjRegReq.setTxnAdjList(txnAdjList);
        adjRegReq.setExTxnSeq(UUID.randomUUID().toString());
        adjRegReq.setBillNo(billNo);
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        KC.threadLocal.setUserId(Constants.USER_ID);
        TFBTxnAdjRegResp adjRegResp = (TFBTxnAdjRegResp) tfbTxnAdjReg.process(adjRegReq);
        Assert.assertNotNull(adjRegResp);
        Assert.assertEquals("S_000", adjRegResp.getRespCode());

        TNQBillReq req2 = new TNQBillReq();
        req2.setBillNos(Lists.newArrayList(billNo));
        req2.setRange(QueryRange.T.name());
        TNQBillResp respInfo2 = (TNQBillResp) commonProcessorBill.process(req2);
        List<LoanTermNewItem> termList1 = respInfo2.getLoanList().get(0).getTermList();
        for (LoanTermNewItem loanTermNewItem : termList1) {
            this.checkTermAmt(loanTermNewItem);
            Assert.assertEquals(100, LoanInfoMapping.getSubBnpAdjAmt(SubBnpTypeEnum.GUARANTEE_FEE_IN, loanTermNewItem).intValue());
            Assert.assertEquals(10, LoanInfoMapping.getSubBnpAdjAmt(SubBnpTypeEnum.GUARANTEE_FEE_OUT, loanTermNewItem).intValue());
        }
        TNQBillResp respInfo1 = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());
        String termReduceAdjust = respInfo1.getLoanList().stream().map(LoanInfoNewItem::getTermList).flatMap(Collection::stream).map(LoanTermNewItem::getTermReduceAdjust).collect(Collectors.joining(","));
        Assert.assertEquals("Y,Y,Y",termReduceAdjust);
    }

    /**
     * 分期金额校验
     * 原始=应还+减免+调账
     * 应还=已还+未还+已退-溢缴
     *
     * @param loanTermNewItem
     */
    private void checkTermAmt(LoanTermNewItem loanTermNewItem) {
        BigDecimal termOrigSchdAmt = LoanInfoMapping.getTermOrigSchdAmt(loanTermNewItem);
        BigDecimal termSchdTotalAmt = LoanInfoMapping.getTermSchdTotalAmt(loanTermNewItem);
        BigDecimal termAmt = termSchdTotalAmt.add(LoanInfoMapping.getTermAdjAmt(loanTermNewItem)).add(LoanInfoMapping.getTermCoupAmt(loanTermNewItem));
        BigDecimal add = MathUtil.add(LoanInfoMapping.getTermPaidAmt(loanTermNewItem), LoanInfoMapping.getTermLeftAmt(loanTermNewItem), LoanInfoMapping.getTermRefundAmt(loanTermNewItem));
        Integer subtract = MathUtil.subtract(MathUtil.intValue(add), MathUtil.intValue(loanTermNewItem.getReturnDepositBal()));
        Assert.assertEquals(termOrigSchdAmt, termAmt);
        Assert.assertEquals(MathUtil.intValue(termSchdTotalAmt), subtract);
    }

    /**
     * 生成调账明细
     *
     * @param txnAmt
     * @param bnpType
     * @param txnCode
     * @param auditMemo
     * @param termId
     * @return
     */
    private TxnAdj geneTxn(Integer txnAmt, String bnpType, String txnCode, String auditMemo, String termId) {
        TxnAdj txnAdj = new TxnAdj();
        txnAdj.setTxnAmt(new BigDecimal(txnAmt));
        txnAdj.setBnpType(bnpType);
        txnAdj.setTxnCode(txnCode);
        txnAdj.setAuditResult(AuditResult.S);
        txnAdj.setAuditMemo(auditMemo);
        txnAdj.setTermId(termId);
        return txnAdj;
    }
}
