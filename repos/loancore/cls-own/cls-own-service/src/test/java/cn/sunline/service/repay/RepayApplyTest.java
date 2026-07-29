package cn.sunline.service.repay;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanOrderItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.LockTermDetails;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayDetail;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.proto.tnt.AssetTagging;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.tnq.ClsLedgerQuery;
import cn.sunline.yer.dictionary.enums.AdjustType;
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
public class RepayApplyTest extends BaseTest {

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
    @Qualifier("tnmAssetTagging")
    private CommonProcessor tnmAssetTagging;
    @Autowired
    private ClsLedgerQuery clsLedgerQuery;

    @Test
    public void repayAfterPreSold(){
        LoanInfoNewItem loanInfo = repayPrepare.createOrderLoanInfo();
        // 预出让
        TNMAssetTaggingReq req = buildTagReq(loanInfo, TagType.PRE_SOLD, new Date());
        tnmAssetTagging.process(req);
        // 订单状态为核销
        loanInfo = checkLoanInfo(loanInfo, StageOrderStatus.WRITE_OFF, AdjustType.TAG);
        List<String> termIds = loanInfo.getTermList().stream().map(LoanTermNewItem::getTermId).collect(Collectors.toList());
        // 锁单
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(loanInfo.getUnpaidAmt().intValue());
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        RepayDetail repayDetail = new RepayDetail();
        repayDetail.setBillNo(loanInfo.getBillNo());
        repayDetail.setLockTermDetails(termIds);
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetail));
        RepayApplyResp repayApplyResp = (RepayApplyResp) repayApply.process(repayApplyReq);
        Assert.assertNotNull(repayApplyResp);
        // 校验锁单失败
        Assert.assertEquals(SuccessType.N.name(), repayApplyResp.getSuccessInd());
    }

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

            // 幂等
            idempotent(repayApplyReq);

            // 查询锁单流水号
            TNQOrderReq tnqOrderReq = new TNQOrderReq();
            tnqOrderReq.setExTxnSeq(repayApplyReq.getOrigExtBizOrderId());
            TNQOrderResp tnqOrderResp = (TNQOrderResp)tnqOrder.process(tnqOrderReq);
            Assert.assertNotNull(tnqOrderResp);
            List<LoanOrderItem> orderList = tnqOrderResp.getOrderList();
            Assert.assertNotNull(orderList);
            Assert.assertEquals(2, orderList.size());

            LoanOrderItem loanOrder = orderList.stream().filter(loanOrderItem -> StringUtils.isNotBlank(loanOrderItem.getBillNo())).findFirst().orElse(null);
            Assert.assertNotNull(loanOrder);
            String lockTermDetails = loanOrder.getLockTermDetails();

            List<String> termDetails = parseLockTermDetails(lockTermDetails);
            Assert.assertEquals(3, termDetails.size());

            // 校验分期锁定状态
            TNQBillResp tnqBillResp1 = (TNQBillResp) tnqBill.process(tnqBillReq);
            Assert.assertNotNull(tnqBillResp1);
            Assert.assertNotNull(tnqBillResp1.getLoanList());
            List<LoanTermNewItem> termList = tnqBillResp1.getLoanList().get(0).getTermList();

            for (LoanTermNewItem loanTermNewItem : termList) {
                Assert.assertEquals("Y", loanTermNewItem.getPayFlag());
            }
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

            // 幂等
            idempotent(repayApplyReq);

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

        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(loanInfo.getUid());
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(loanInfo.getUnpaidAmt().intValue());
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        repayApplyReq.setLockStmts(stmtNos);
        try {

            RepayApplyResp repayApplyResp = (RepayApplyResp) repayApply.process(repayApplyReq);

            Assert.assertNotNull(repayApplyResp);
            Assert.assertEquals(SuccessType.Y.name(), repayApplyResp.getSuccessInd());

            // 幂等
            idempotent(repayApplyReq);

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

            // 幂等
            idempotent(repayApplyReq);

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
     * 中原订单:BT202112281000092
     * 跳期直接锁:BT2021122810000920301
     */
    @Test
    public void zyxfSkipCheckRepayApplyTest(){
        String billNo = "BT202112281000092";
        String uid = "b42ee4fc-8543-4984-98c2-4a5d8b78c83e";
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(uid);
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(2000);
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        RepayDetail repayDetail = new RepayDetail();
        repayDetail.setBillNo(billNo);
        repayDetail.setLockTermDetails(Lists.newArrayList("BT2021122810000920301"));
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetail));
        RepayApplyResp repayApplyResp = (RepayApplyResp) repayApply.process(repayApplyReq);
        Assert.assertNotNull(repayApplyResp);
        Assert.assertEquals(SuccessType.Y.name(), repayApplyResp.getSuccessInd());
        // 解锁订单
        TFMCancelRepayPlansReq cancelRepayPlansReq = new TFMCancelRepayPlansReq();
        cancelRepayPlansReq.setOrigExtBizOrderId(repayApplyReq.getOrigExtBizOrderId());
        TFMCancelRepayPlansResp cancelRepayPlansResp = (TFMCancelRepayPlansResp) tfmCancelRepayPlans.process(cancelRepayPlansReq);
        Assert.assertNotNull(cancelRepayPlansResp);
        Assert.assertEquals("S_000", cancelRepayPlansResp.getRespCode());
    }

    /**
     * 中原订单:BT220210512426125
     * 跳期直接锁:BT2202105124261251
     */
    @Test
    public void skipCheckRepayApplyTest(){
        String billNo = "BT220210512426125";
        String uid = "cyy000055";
        // 构建锁单请求
        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(uid);
        repayApplyReq.setOrigExtBizOrderId(UUID.randomUUID().toString());
        repayApplyReq.setLockAmount(2000);
        repayApplyReq.setDeductType(DeductType.MANUAL_REPAY);
        RepayDetail repayDetail = new RepayDetail();
        repayDetail.setBillNo(billNo);
        repayDetail.setLockTermDetails(Lists.newArrayList("BT2202105124261251"));
        repayApplyReq.setLockLoanList(Lists.newArrayList(repayDetail));
        RepayApplyResp repayApplyResp = (RepayApplyResp) repayApply.process(repayApplyReq);
        Assert.assertNotNull(repayApplyResp);
        Assert.assertEquals(SuccessType.N.name(), repayApplyResp.getSuccessInd());
    }


    private void idempotent(RepayApplyReq repayApplyReq) {
        RepayApplyResp repayApplyResp = (RepayApplyResp) repayApply.process(repayApplyReq);
        Assert.assertNotNull(repayApplyResp);
        Assert.assertEquals(SuccessType.Y.name(), repayApplyResp.getSuccessInd());
        Assert.assertEquals(repayApplyReq.getOrigExtBizOrderId(), repayApplyResp.getOrigExtBizOrderId());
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

    private TNMAssetTaggingReq buildTagReq(LoanInfoNewItem loanInfo, TagType tagType, Date tagDate) {
        TNMAssetTaggingReq req = new TNMAssetTaggingReq();
        req.setBillNo(loanInfo.getBillNo());
        req.setBatchNo(UUID.randomUUID().toString());
        List<AssetTagging> assetTaggings = Lists.newArrayList();
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        for (LoanTermNewItem loanTermNewItem : termList) {
            AssetTagging assetTagging = new AssetTagging();
            assetTagging.setTermId(loanTermNewItem.getTermId());
            assetTagging.setTagType(tagType.name());
            assetTagging.setTagKind(tagType.getTagKind());
            assetTagging.setTagContent("test");
            assetTagging.setTagTime(tagDate);
            assetTaggings.add(assetTagging);
        }
        req.setAssetTaggingList(assetTaggings);
        return req;
    }

    /**
     * 校验订单
     * 1. 订单状态
     * 2. 订单台账日志
     *
     * @param loanInfo
     * @return
     */
    private LoanInfoNewItem checkLoanInfo(LoanInfoNewItem loanInfo, StageOrderStatus stageOrderStatus, AdjustType adjustType) {
        LoanInfoNewItem loanInfoNewItem = repayPrepare.getLoanInfoNewItem(loanInfo.getBillNo());
        Assert.assertNotNull(loanInfoNewItem);
        Assert.assertEquals(stageOrderStatus.name(), loanInfoNewItem.getLendStatus());
        ClsLoanLog clsLoanLog = clsLedgerQuery.queryClsLoanLog(loanInfo.getBillNo());
        Assert.assertEquals(adjustType, clsLoanLog.getAdjustType());
        return loanInfoNewItem;
    }
}
