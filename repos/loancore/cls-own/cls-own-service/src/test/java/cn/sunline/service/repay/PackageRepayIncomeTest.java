package cn.sunline.service.repay;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanOrderItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.*;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayLoanInfo.RepayTermInfo;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.LockTermDetails;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayDetail;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryResp;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/9/1.
 */
@Ignore
public class PackageRepayIncomeTest extends BaseTest {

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
    @Qualifier("packageRepayIncome")
    private CommonProcessor packageRepayIncome;
    @Autowired
    @Qualifier("tntStmtQuery")
    private CommonProcessor tntStmtQuery;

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
        List<String> termIds = loanInfo.getTermList().stream().map(LoanTermNewItem::getTermId).collect(Collectors.toList());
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
            List<LoanTermNewItem> termList = tnqBillResp1.getLoanList().get(0).getTermList();

            for (LoanTermNewItem loanTermNewItem : termList) {
                Assert.assertEquals("Y", loanTermNewItem.getPayFlag());
            }

            // 还款入账
            repayIncome(loanInfo, repayApplyReq);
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
     * 订单制锁单
     * 单订单多分期多账期
     */
    @Test
    public void test2(){
        String billNo = repayPrepare.createBill();
        TNQBillReq tnqBillReq = new TNQBillReq();
        tnqBillReq.setBillNos(Lists.newArrayList(billNo));
        tnqBillReq.setRange("T");
        TNQBillResp tnqBillResp = (TNQBillResp) tnqBill.process(tnqBillReq);

        Assert.assertNotNull(tnqBillResp);
        List<LoanInfoNewItem> loanList = tnqBillResp.getLoanList();
        Assert.assertNotNull(loanList);
        LoanInfoNewItem loanInfo = loanList.get(0);
        List<String> termIds = loanInfo.getTermList().stream().map(LoanTermNewItem::getTermId).collect(Collectors.toList());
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

            List<LoanOrderItem> loanOrders = orderList.stream().filter(loanOrderItem -> StringUtils.isNotBlank(loanOrderItem.getBillNo())).collect(Collectors.toList());
            Assert.assertNotNull(loanOrders);
            for (LoanOrderItem loanOrder : loanOrders) {
                String lockTermDetails = loanOrder.getLockTermDetails();
                List<String> termDetails = parseLockTermDetails(lockTermDetails);
                Assert.assertEquals(1, termDetails.size());
            }

            // 校验分期锁定状态
            TNQBillResp tnqBillResp1 = (TNQBillResp) tnqBill.process(tnqBillReq);
            Assert.assertNotNull(tnqBillResp1);
            Assert.assertNotNull(tnqBillResp1.getLoanList());
            List<LoanTermNewItem> termList = tnqBillResp1.getLoanList().get(0).getTermList();

            for (LoanTermNewItem loanTermNewItem : termList) {
                Assert.assertEquals("Y", loanTermNewItem.getPayFlag());
            }

            // 还款入账
            repayIncome(loanInfo, repayApplyReq);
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
     * 账单制锁单
     * 多账期
     */
    @Test
    public void test3(){
        String billNo = repayPrepare.createBill();
        TNQBillReq tnqBillReq = new TNQBillReq();
        tnqBillReq.setBillNos(Lists.newArrayList(billNo));
        tnqBillReq.setRange("T");
        TNQBillResp tnqBillResp = (TNQBillResp) tnqBill.process(tnqBillReq);

        Assert.assertNotNull(tnqBillResp);
        List<LoanInfoNewItem> loanList = tnqBillResp.getLoanList();
        Assert.assertNotNull(loanList);
        LoanInfoNewItem loanInfo = loanList.get(0);
        List<String> stmtNos = loanInfo.getTermList().stream().map(LoanTermNewItem::getStmtNo).collect(Collectors.toList());
        int sum = loanList.stream().mapToInt(loan -> loan.getUnpaidAmt().intValue()).sum();

        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(sum);
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        repayApplyReq.setLockStmts(stmtNos);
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

            List<LoanOrderItem> loanOrders = orderList.stream().filter(loanOrderItem -> StringUtils.isNotBlank(loanOrderItem.getBillNo())).collect(Collectors.toList());
            Assert.assertNotNull(loanOrders);
            for (LoanOrderItem loanOrder : loanOrders) {
                String lockTermDetails = loanOrder.getLockTermDetails();
                List<String> termDetails = parseLockTermDetails(lockTermDetails);
                Assert.assertEquals(1, termDetails.size());
            }

            // 校验分期锁定状态
            TNQBillResp tnqBillResp1 = (TNQBillResp) tnqBill.process(tnqBillReq);
            Assert.assertNotNull(tnqBillResp1);
            Assert.assertNotNull(tnqBillResp1.getLoanList());
            List<LoanTermNewItem> termList = tnqBillResp1.getLoanList().get(0).getTermList();

            for (LoanTermNewItem loanTermNewItem : termList) {
                Assert.assertEquals("Y", loanTermNewItem.getPayFlag());
            }

            // 还款入账
            repayIncome(loanInfo, repayApplyReq);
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
     * 账单制锁单
     * 多账期指定订单
     */
    @Test
    public void test4(){
        String billNo = repayPrepare.createBill();
        TNQBillReq tnqBillReq = new TNQBillReq();
        tnqBillReq.setBillNos(Lists.newArrayList(billNo));
        tnqBillReq.setRange("T");
        TNQBillResp tnqBillResp = (TNQBillResp) tnqBill.process(tnqBillReq);

        Assert.assertNotNull(tnqBillResp);
        List<LoanInfoNewItem> loanList = tnqBillResp.getLoanList();
        Assert.assertNotNull(loanList);
        LoanInfoNewItem loanInfo = loanList.get(0);
        List<String> stmtNos = loanInfo.getTermList().stream().map(LoanTermNewItem::getStmtNo).collect(Collectors.toList());
        List<String> termIds = loanInfo.getTermList().stream().map(LoanTermNewItem::getTermId).collect(Collectors.toList());

        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(loanInfo.getUnpaidAmt().intValue());
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        repayApplyReq.setLockStmts(stmtNos);
        RepayDetail repayDetail = new RepayDetail();
        repayDetail.setBillNo(loanInfo.getBillNo());
        repayDetail.setLockTermDetails(termIds);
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

            List<LoanOrderItem> loanOrders = orderList.stream().filter(loanOrderItem -> StringUtils.isNotBlank(loanOrderItem.getBillNo())).collect(Collectors.toList());
            Assert.assertNotNull(loanOrders);
            for (LoanOrderItem loanOrder : loanOrders) {
                String lockTermDetails = loanOrder.getLockTermDetails();
                List<String> termDetails = parseLockTermDetails(lockTermDetails);
                Assert.assertEquals(1, termDetails.size());
            }

            // 校验分期锁定状态
            TNQBillResp tnqBillResp1 = (TNQBillResp) tnqBill.process(tnqBillReq);
            Assert.assertNotNull(tnqBillResp1);
            Assert.assertNotNull(tnqBillResp1.getLoanList());
            List<LoanTermNewItem> termList = tnqBillResp1.getLoanList().get(0).getTermList();

            for (LoanTermNewItem loanTermNewItem : termList) {
                Assert.assertEquals("Y", loanTermNewItem.getPayFlag());
            }

            // 还款入账
            repayIncome(loanInfo, repayApplyReq);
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
     * 账单制锁单
     * 全部账期下订单
     */
    @Test
    public void test5(){
        TNTStmtQueryReq tntStmtQueryReq = new TNTStmtQueryReq();
        tntStmtQueryReq.setContrNo("con0000056");
        tntStmtQueryReq.setRepayStatus("U");
        TNTStmtQueryResp tntStmtQueryResp = (TNTStmtQueryResp) tntStmtQuery.process(tntStmtQueryReq);
        int sum = tntStmtQueryResp.getStmtList().stream().mapToInt(stmt -> stmt.getStmtLeftAmt().intValue()).sum();

        String billNo = repayPrepare.createBill();
        TNQBillReq tnqBillReq = new TNQBillReq();
        tnqBillReq.setBillNos(Lists.newArrayList(billNo));
        tnqBillReq.setRange("T");
        TNQBillResp tnqBillResp = (TNQBillResp) tnqBill.process(tnqBillReq);

        Assert.assertNotNull(tnqBillResp);
        List<LoanInfoNewItem> loanList = tnqBillResp.getLoanList();
        Assert.assertNotNull(loanList);
        LoanInfoNewItem loanInfo = loanList.get(0);
        List<String> stmtNos = loanInfo.getTermList().stream().map(LoanTermNewItem::getStmtNo).collect(Collectors.toList());

        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(sum);
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        repayApplyReq.setLockStmts(stmtNos);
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

            List<LoanOrderItem> loanOrders = orderList.stream().filter(loanOrderItem -> StringUtils.isNotBlank(loanOrderItem.getBillNo())).collect(Collectors.toList());
            Assert.assertNotNull(loanOrders);
            for (LoanOrderItem loanOrder : loanOrders) {
                String lockTermDetails = loanOrder.getLockTermDetails();
                List<String> termDetails = parseLockTermDetails(lockTermDetails);
                Assert.assertEquals(1, termDetails.size());
            }

            // 校验分期锁定状态
            TNQBillResp tnqBillResp1 = (TNQBillResp) tnqBill.process(tnqBillReq);
            Assert.assertNotNull(tnqBillResp1);
            Assert.assertNotNull(tnqBillResp1.getLoanList());
            List<LoanTermNewItem> termList = tnqBillResp1.getLoanList().get(0).getTermList();

            for (LoanTermNewItem loanTermNewItem : termList) {
                Assert.assertEquals("Y", loanTermNewItem.getPayFlag());
            }

            // 还款入账
            repayIncome(loanInfo, repayApplyReq);
        } finally {

            // 解锁订单
            TFMCancelRepayPlansReq cancelRepayPlansReq = new TFMCancelRepayPlansReq();
            cancelRepayPlansReq.setOrigExtBizOrderId(repayApplyReq.getOrigExtBizOrderId());
            TFMCancelRepayPlansResp cancelRepayPlansResp = (TFMCancelRepayPlansResp) tfmCancelRepayPlans.process(cancelRepayPlansReq);
            Assert.assertNotNull(cancelRepayPlansResp);
            Assert.assertEquals("S_000", cancelRepayPlansResp.getRespCode());
        }


    }


    private List<String> parseLockTermDetails(String lockTermDetails) {
        List<String> lockTerms = Lists.newArrayList();
        if (cn.sunline.common.StringUtils.isNotBlank(lockTermDetails)) {
            LockTermDetails details = new Gson().fromJson(lockTermDetails, LockTermDetails.class);
            String loanTermDetails = details.getLoanTermDetails();
            if (cn.sunline.common.StringUtils.isNotBlank(loanTermDetails)) {
                List<String> lockDetails = new Gson().fromJson(loanTermDetails, new TypeToken<List<String>>(){}.getType());
                lockTerms.addAll(lockDetails);
            }
        }
        return lockTerms;
    }

    private void repayIncome(LoanInfoNewItem loanInfo, RepayApplyReq repayApplyReq) {
        PackageRepayIncomeReq packageRepayIncomeReq = new PackageRepayIncomeReq();
        packageRepayIncomeReq.setUid(repayApplyReq.getUid());
        packageRepayIncomeReq.setOrigExtBizOrderId(repayApplyReq.getOrigExtBizOrderId());
        packageRepayIncomeReq.setRepayDate(new Date());

        PackageRepayIncome repayIncome = new PackageRepayIncome();
        repayIncome.setTotalAmount(repayApplyReq.getLockAmount());
        repayIncome.setRepayStmts(repayApplyReq.getLockStmts());
        List<RepayDetail> lockLoanList = repayApplyReq.getLockLoanList();
        if (CollectionUtils.isNotEmpty(lockLoanList)) {
            List<RepayLoanInfo> repayLoanInfos = Lists.newArrayList();
            for (RepayDetail detail : lockLoanList) {
                RepayLoanInfo repayLoanInfo = new RepayLoanInfo();
                repayLoanInfo.setBillNo(detail.getBillNo());
                List<String> detailLockTermDetails = detail.getLockTermDetails();
                List<RepayTermInfo> repayTermInfos = Lists.newArrayList();
                for (String detailLockTermDetail : detailLockTermDetails) {
                    RepayTermInfo repayTermInfo = new RepayTermInfo();
                    repayTermInfo.setTermNo(Integer.parseInt(detailLockTermDetail.substring(detailLockTermDetail.length()-1, detailLockTermDetail.length())) + 1);
                    repayTermInfo.setTermId(detailLockTermDetail);
                    repayTermInfos.add(repayTermInfo);
                }
                repayLoanInfo.setRepayTermInfos(repayTermInfos);
                repayLoanInfos.add(repayLoanInfo);
            }
            repayIncome.setRepayLoanInfos(repayLoanInfos);
        }
        IncomeDetail incomeDetail = new IncomeDetail();
        incomeDetail.setIncomeNo(1);
        incomeDetail.setExtBizOrderId(UUID.randomUUID().toString());
        incomeDetail.setChannel("WeChatPay_1495024112");
        incomeDetail.setRepayAmount(repayApplyReq.getLockAmount());
        incomeDetail.setTrialComponents(Arrays.asList(ComponentsEnum.values()));
        repayIncome.setIncomeDetails(Lists.newArrayList(incomeDetail));
        packageRepayIncomeReq.setRepayIncomes(Lists.newArrayList(repayIncome));
        RepayIncomeV2Resp repayIncomeV2Resp = (RepayIncomeV2Resp) packageRepayIncome.process(packageRepayIncomeReq);

        Assert.assertNotNull(repayIncomeV2Resp);
        Assert.assertEquals("S_000", repayIncomeV2Resp.getRespCode());

        // 幂等
        idempotent(packageRepayIncomeReq);
    }

    private void idempotent(PackageRepayIncomeReq repayIncomeV2Req) {
        RepayIncomeV2Resp repayIncomeV2Resp = (RepayIncomeV2Resp) packageRepayIncome.process(repayIncomeV2Req);
        Assert.assertNotNull(repayIncomeV2Resp);
        Assert.assertEquals("S_000", repayIncomeV2Resp.getRespCode());
    }
}
