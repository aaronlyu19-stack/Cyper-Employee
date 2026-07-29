package cn.sunline.service.maintest.repay;

import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.StmtInquirer;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanOrderItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.*;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayDetail;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.repay.RepayPrepare;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 〈一句话功能简述〉<br>
 *
 * @author 18048474
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
@Service
public class RepayService {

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
    @Qualifier("tfmCancelRepayPlans")
    private CommonProcessor tfmCancelRepayPlans;
    @Autowired
    @Qualifier("repayIncome")
    private CommonProcessor repayIncome;
    @Autowired
    @Qualifier("tntStmtQuery")
    private CommonProcessor tntStmtQuery;
    @Autowired
    private StmtInquirer stmtInquirer;
    @Autowired
    private LoanInquirer loanInquirer;

    /**
     * 单账单
     * @param stmtNo
     */
    public void repayWithStmt(String uid, String stmtNo){
        List<ClsTerm> clsTerms = loanInquirer.findUnSettleTermByUidAndStmtNo(uid, Lists.newArrayList(stmtNo));
        int sum = clsTerms.stream().mapToInt(term -> term.getUnpaidAmt().intValue()).sum();
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(uid);
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(sum);
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        repayApplyReq.setLockStmts(Lists.newArrayList(stmtNo));
        Map<String, List<ClsTerm>> termMap = clsTerms.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        List<RepayDetail> repayDetails = Lists.newArrayList();
        termMap.forEach((key, value) -> {
            RepayDetail repayDetail = new RepayDetail();
            repayDetail.setBillNo(key);
            List<String> termIds = value.stream().map(ClsTerm::getTermId).collect(Collectors.toList());
            repayDetail.setLockTermDetails(termIds);
            repayDetails.add(repayDetail);
        });
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetails));
        // 还款
        this.repay(repayApplyReq, null);
    }

    /**
     * 多账单
     * @param stmtNos
     */
    public void repayWithStmt(String uid, List<String> stmtNos){
        List<ClsTerm> clsTerms = loanInquirer.findUnSettleTermByUidAndStmtNo(uid, stmtNos);
        int sum = clsTerms.stream().mapToInt(term -> term.getUnpaidAmt().intValue()).sum();
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(uid);
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(sum);
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        repayApplyReq.setLockStmts(stmtNos);
        Map<String, List<ClsTerm>> termMap = clsTerms.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        List<RepayDetail> repayDetails = Lists.newArrayList();
        termMap.forEach((key, value) -> {
            RepayDetail repayDetail = new RepayDetail();
            repayDetail.setBillNo(key);
            List<String> termIds = value.stream().map(ClsTerm::getTermId).collect(Collectors.toList());
            repayDetail.setLockTermDetails(termIds);
            repayDetails.add(repayDetail);
        });
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetails));
        // 还款
        this.repay(repayApplyReq, null);
    }

    /**
     * 单账单
     * 部分还款
     * @param stmtNo
     */
    public void repayPartWithStmt(String uid, String stmtNo){
        List<ClsTerm> clsTerms = loanInquirer.findUnSettleTermByUidAndStmtNo(uid, Lists.newArrayList(stmtNo));
        int sum = clsTerms.get(0).getUnpaidPrin().intValue();
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(uid);
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(sum);
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        repayApplyReq.setLockStmts(Lists.newArrayList(stmtNo));
        Map<String, List<ClsTerm>> termMap = clsTerms.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        List<RepayDetail> repayDetails = Lists.newArrayList();
        termMap.forEach((key, value) -> {
            RepayDetail repayDetail = new RepayDetail();
            repayDetail.setBillNo(key);
            List<String> termIds = value.stream().map(ClsTerm::getTermId).collect(Collectors.toList());
            repayDetail.setLockTermDetails(termIds);
            repayDetails.add(repayDetail);
        });
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetails));
        // 还款
        this.repay(repayApplyReq, null);
    }

    /**
     * 多账单
     * 部分还款
     * @param stmtNos
     */
    public void repayPartWithStmt(String uid, List<String> stmtNos){
        List<ClsTerm> clsTerms = loanInquirer.findUnSettleTermByUidAndStmtNo(uid, stmtNos);
        int sum = clsTerms.get(0).getUnpaidPrin().intValue();
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(uid);
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(sum);
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        repayApplyReq.setLockStmts(stmtNos);
        Map<String, List<ClsTerm>> termMap = clsTerms.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        List<RepayDetail> repayDetails = Lists.newArrayList();
        termMap.forEach((key, value) -> {
            RepayDetail repayDetail = new RepayDetail();
            repayDetail.setBillNo(key);
            List<String> termIds = value.stream().map(ClsTerm::getTermId).collect(Collectors.toList());
            repayDetail.setLockTermDetails(termIds);
            repayDetails.add(repayDetail);
        });
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetails));
        // 还款
        this.repay(repayApplyReq, null);
    }

    /**
     * 按订单全额还款
     * 还所有剩余期
     *
     * @param billNo
     */
    public void repay(String billNo) {
        LoanInfoNewItem loanInfo = repayPrepare.getLoanInfoNewItem(billNo);
        List<String> termIds = loanInfo.getTermList().stream()
                .filter(term -> !term.getTermStatus().isEnd())
                .map(LoanTermNewItem::getTermId).collect(Collectors.toList());
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(loanInfo.getUnpaidAmt().intValue());
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        RepayDetail repayDetail = new RepayDetail();
        repayDetail.setBillNo(loanInfo.getBillNo());
        repayDetail.setLockTermDetails(termIds);
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetail));
        // 还款
        this.repay(repayApplyReq, null);
    }

    /**
     * 按订单部分还款
     * 只还首期
     *
     * @param billNo
     */
    public void repayPart(String billNo) {
        LoanInfoNewItem loanInfo = repayPrepare.getLoanInfoNewItem(billNo);
        LoanTermNewItem termInfo = loanInfo.getTermList().stream().filter(term -> !term.getTermStatus().isEnd()).findFirst().get();
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(loanInfo.getUnpaidAmt().intValue());
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        RepayDetail repayDetail = new RepayDetail();
        repayDetail.setBillNo(loanInfo.getBillNo());
        repayDetail.setLockTermDetails(Lists.newArrayList(termInfo.getTermId()));
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetail));
        // 还款
        this.repay(repayApplyReq,null);
    }

    /**
     * 按订单全额还款
     * 还所有剩余期
     *
     * @param billNo
     */
    public void repayWithCoupon(String billNo, RepayCoupon repayCoupon) {
        LoanInfoNewItem loanInfo = repayPrepare.getLoanInfoNewItem(billNo);
        List<String> termIds = loanInfo.getTermList().stream()
                .filter(term -> !term.getTermStatus().isEnd())
                .map(LoanTermNewItem::getTermId).collect(Collectors.toList());
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(loanInfo.getUnpaidAmt().intValue());
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        RepayDetail repayDetail = new RepayDetail();
        repayDetail.setBillNo(loanInfo.getBillNo());
        repayDetail.setLockTermDetails(termIds);
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetail));
        // 还款
        this.repay(repayApplyReq, repayCoupon);
    }

    /**
     * 按订单部分还款
     * 只还首期
     *
     * @param billNo
     */
    public void repayPartWithCoupon(String billNo, RepayCoupon repayCoupon) {
        LoanInfoNewItem loanInfo = repayPrepare.getLoanInfoNewItem(billNo);
        LoanTermNewItem termInfo = loanInfo.getTermList().get(0);
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(loanInfo.getUnpaidAmt().intValue());
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        RepayDetail repayDetail = new RepayDetail();
        repayDetail.setBillNo(loanInfo.getBillNo());
        repayDetail.setLockTermDetails(Lists.newArrayList(termInfo.getTermId()));
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetail));
        // 还款
        this.repay(repayApplyReq, repayCoupon);
    }

    /**
     * 还款流程
     *
     * @param repayApplyReq
     */
    private void repay(RepayApplyReq repayApplyReq, RepayCoupon repayCoupon) {
        try {
            RepayApplyResp repayApplyResp = (RepayApplyResp) repayApply.process(repayApplyReq);
            Assert.assertNotNull(repayApplyResp);
            Assert.assertEquals(SuccessType.Y.name(), repayApplyResp.getSuccessInd());

            // 查询锁单流水号
            TNQOrderReq tnqOrderReq = new TNQOrderReq();
            tnqOrderReq.setExTxnSeq(repayApplyReq.getOrigExtBizOrderId());
            TNQOrderResp tnqOrderResp = (TNQOrderResp) tnqOrder.process(tnqOrderReq);
            Assert.assertNotNull(tnqOrderResp);
            List<LoanOrderItem> orderList = tnqOrderResp.getOrderList();
            Assert.assertNotNull(orderList);

            LoanOrderItem loanOrder = orderList.stream().filter(loanOrderItem -> StringUtils.isNotBlank(loanOrderItem.getBillNo())).findFirst().orElse(null);
            Assert.assertNotNull(loanOrder);

            // 校验分期锁定状态
            TNQBillReq tnqBillReq = new TNQBillReq();
            List<String> billNos = repayApplyReq.getLockLoanList().stream().map(RepayDetail::getBillNo).collect(Collectors.toList());
            tnqBillReq.setBillNos(Lists.newArrayList(billNos));
            tnqBillReq.setRange("T");
            TNQBillResp tnqBillResp1 = (TNQBillResp) tnqBill.process(tnqBillReq);
            Assert.assertNotNull(tnqBillResp1);
            Assert.assertNotNull(tnqBillResp1.getLoanList());
            List<LoanTermNewItem> termList = tnqBillResp1.getLoanList().get(0).getTermList();
            List<String> termIds = repayApplyReq.getLockLoanList().stream()
                    .map(RepayDetail::getLockTermDetails)
                    .flatMap(Collection::stream)
                    .distinct().collect(Collectors.toList());
            for (LoanTermNewItem loanTermNewItem : termList) {
                if (termIds.contains(loanTermNewItem.getTermId())){
                    Assert.assertEquals("Y", loanTermNewItem.getPayFlag());
                }
            }
            // 还款入账
            repayIncome(repayApplyReq, repayCoupon);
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
     * 还款入账
     *
     * @param repayApplyReq
     */
    private void repayIncome(RepayApplyReq repayApplyReq, RepayCoupon repayCoupon) {
        RepayIncomeV2Req repayIncomeV2Req = new RepayIncomeV2Req();
        repayIncomeV2Req.setUid(repayApplyReq.getUid());
        repayIncomeV2Req.setOrigExtBizOrderId(repayApplyReq.getOrigExtBizOrderId());
        repayIncomeV2Req.setRepayDate(new Date());
        repayIncomeV2Req.setTotalAmount(repayApplyReq.getLockAmount());
        repayIncomeV2Req.setRepayStmts(repayApplyReq.getLockStmts());
        if (repayCoupon != null){
            repayIncomeV2Req.setRepayCoupon(repayCoupon);
        }
        List<RepayDetail> lockLoanList = repayApplyReq.getLockLoanList();
        if (CollectionUtils.isNotEmpty(lockLoanList)) {
            List<RepayLoanInfo> repayLoanInfos = Lists.newArrayList();
            for (RepayDetail detail : lockLoanList) {
                RepayLoanInfo repayLoanInfo = new RepayLoanInfo();
                repayLoanInfo.setBillNo(detail.getBillNo());
                List<String> detailLockTermDetails = detail.getLockTermDetails();
                List<RepayLoanInfo.RepayTermInfo> repayTermInfos = Lists.newArrayList();
                for (String detailLockTermDetail : detailLockTermDetails) {
                    RepayLoanInfo.RepayTermInfo repayTermInfo = new RepayLoanInfo.RepayTermInfo();
                    repayTermInfo.setTermNo(Integer.parseInt(detailLockTermDetail.substring(detailLockTermDetail.length() - 1, detailLockTermDetail.length())) + 1);
                    repayTermInfo.setTermId(detailLockTermDetail);
                    repayTermInfos.add(repayTermInfo);
                }
                repayLoanInfo.setRepayTermInfos(repayTermInfos);
                // 提前还当期时打开
                repayLoanInfo.setFundTag("HOLD");
                repayLoanInfos.add(repayLoanInfo);
            }
            repayIncomeV2Req.setRepayLoanInfos(repayLoanInfos);
        }
        IncomeDetail incomeDetail = new IncomeDetail();
        incomeDetail.setIncomeNo(1);
        incomeDetail.setExtBizOrderId(UUID.randomUUID().toString());
        incomeDetail.setChannel("WeChatPay_1495024112");
        incomeDetail.setRepayAmount(repayApplyReq.getLockAmount());
        incomeDetail.setTrialComponents(Arrays.asList(ComponentsEnum.values()));
        repayIncomeV2Req.setIncomeDetails(Lists.newArrayList(incomeDetail));
        Map<String, RepaymentLoanResult> repaymentLoanResults = new HashMap<>();
        RepaymentLoanResult repaymentLoanResult = new RepaymentLoanResult();
        repaymentLoanResult.setBillNo(lockLoanList.get(0).getBillNo());
        repaymentLoanResult.setRecalculateStagePlan(true);
        repaymentLoanResults.put(repaymentLoanResult.getBillNo(), repaymentLoanResult);
        // 提前还当期时打开
        repayIncomeV2Req.setRepaymentLoanResults(repaymentLoanResults);
        RepayIncomeV2Resp repayIncomeV2Resp = (RepayIncomeV2Resp) repayIncome.process(repayIncomeV2Req);

        Assert.assertNotNull(repayIncomeV2Resp);
        Assert.assertEquals("S_000", repayIncomeV2Resp.getRespCode());

        // 幂等
        idempotent(repayIncomeV2Req);
    }

    /**
     * 还款幂等
     *
     * @param repayIncomeV2Req
     */
    private void idempotent(RepayIncomeV2Req repayIncomeV2Req) {
        RepayIncomeV2Resp repayIncomeV2Resp = (RepayIncomeV2Resp) repayIncome.process(repayIncomeV2Req);
        Assert.assertNotNull(repayIncomeV2Resp);
        Assert.assertEquals("S_000", repayIncomeV2Resp.getRespCode());
    }
}
