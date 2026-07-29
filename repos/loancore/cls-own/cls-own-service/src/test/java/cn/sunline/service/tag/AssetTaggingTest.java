package cn.sunline.service.tag;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingResp;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.enums.TermDealType;
import cn.sunline.cls.param.proto.tnt.AssetTagging;
import cn.sunline.common.KC;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.service.structure.SystemStatus;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.mock.SystemStatusMock;
import cn.sunline.service.repay.RepayPrepare;
import cn.sunline.service.tnq.ClsLedgerQuery;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.apache.commons.lang.time.DateUtils;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.SpyBean;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * <pre>
 * 资产打标测试类
 * </pre>
 * Created by wangtaotao on 2021/12/6.
 */
public class AssetTaggingTest extends BaseTest {

    @Autowired
    @Qualifier("tnqBill")
    private CommonProcessor tnqBill;
    @Autowired
    @Qualifier("tnmAssetTagging")
    private CommonProcessor tnmAssetTagging;
    @Autowired
    private RepayPrepare repayPrepare;
    @Autowired
    private ClsLedgerQuery clsLedgerQuery;
    @SpyBean
    private SystemStatusService globalManagementService;
    @Autowired
    private SystemStatusMock systemStatusMock;

    /**
     * 订单制-未逾期订单打标
     * 预出让-预出让撤销
     */
    @Test
    public void test1() {
        LoanInfoNewItem loanInfo = repayPrepare.createOrderLoanInfo();

        // 预出让
        TNMAssetTaggingReq req = buildTagReq(loanInfo, TagType.PRE_SOLD, new Date());
        tnmAssetTagging.process(req);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem = checkLoanInfo(loanInfo, StageOrderStatus.WRITE_OFF, AdjustType.TAG);
        // 分期过程标是出让
        Assert.assertFalse(checkTermInfo(loanInfoNewItem, TagType.PRE_SOLD, AdjustType.TAG));

        // 预出让撤销
        TNMAssetTaggingReq req1 = buildTagReq(loanInfo, TagType.PRE_SOLD_REVERT, new Date());
        tnmAssetTagging.process(req1);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem1 = checkLoanInfo(loanInfo, StageOrderStatus.LENDING, AdjustType.TAG);
        // 分期过程标是出让
        Assert.assertFalse(checkTermInfo(loanInfoNewItem1, TagType.PRE_SOLD_REVERT, AdjustType.TAG));
    }

    /**
     * 订单制-未逾期订单打标
     * 预出让-出让
     */
    @Test
    public void test2() {
        LoanInfoNewItem loanInfo = repayPrepare.createOrderLoanInfo();

        // 预出让
        TNMAssetTaggingReq req = buildTagReq(loanInfo, TagType.PRE_SOLD, new Date());
        tnmAssetTagging.process(req);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem = checkLoanInfo(loanInfo, StageOrderStatus.WRITE_OFF, AdjustType.TAG);
        // 分期过程标是出让
        Assert.assertFalse(checkTermInfo(loanInfoNewItem, TagType.PRE_SOLD, AdjustType.TAG));

        // 预出让撤销
        TNMAssetTaggingReq req1 = buildTagReq(loanInfo, TagType.SOLD, new Date());
        tnmAssetTagging.process(req1);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem1 = checkLoanInfo(loanInfo, StageOrderStatus.SOLD, AdjustType.TAG);
        // 分期过程标是出让
        Assert.assertFalse(checkTermInfo(loanInfoNewItem1, TagType.SOLD, AdjustType.TAG));
    }

    /**
     * 订单制-未逾期订单打标
     * 预出让-预出让撤销(首期未出宽限期)
     */
    @Test
    public void test3() {
        LoanInfoNewItem loanInfo = repayPrepare.createOrderLoanInfo();
        Date pmtDueDate = loanInfo.getTermList().get(0).getPmtDueDate();

        // 预出让
        TNMAssetTaggingReq req = buildTagReq(loanInfo, TagType.PRE_SOLD, KC.date.addDays(pmtDueDate, -1));
        tnmAssetTagging.process(req);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem = checkLoanInfo(loanInfo, StageOrderStatus.WRITE_OFF, AdjustType.TAG);
        // 分期过程标是出让
        Assert.assertFalse(checkTermInfo(loanInfoNewItem, TagType.PRE_SOLD, AdjustType.TAG));

        Date cutday = KC.date.addDays(pmtDueDate, 2);
        SystemStatus systemStatus = new SystemStatus(cutday, DateUtils.addDays(cutday, -1), DateUtils.addDays(cutday, -2));
        systemStatusMock.getSystemStatus(globalManagementService, systemStatus);
        // 预出让撤销
        TNMAssetTaggingReq req1 = buildTagReq(loanInfo, TagType.PRE_SOLD_REVERT, KC.date.addDays(pmtDueDate, 1));
        tnmAssetTagging.process(req1);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem1 = checkLoanInfo(loanInfo, StageOrderStatus.EXCEED, AdjustType.INTEREST_AND_LATE_FEE);
    }

    /**
     * 订单制-未逾期订单打标
     * 预出让-预出让撤销(出宽限期)
     */
    @Test
    public void test4() {
        LoanInfoNewItem loanInfo = repayPrepare.createOrderLoanInfo();
        Date pmtDueDate = loanInfo.getTermList().get(0).getPmtDueDate();

        // 预出让
        TNMAssetTaggingReq req = buildTagReq(loanInfo, TagType.PRE_SOLD, KC.date.addDays(pmtDueDate, -1));
        tnmAssetTagging.process(req);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem = checkLoanInfo(loanInfo, StageOrderStatus.WRITE_OFF, AdjustType.TAG);
        // 分期过程标是出让
        Assert.assertFalse(checkTermInfo(loanInfoNewItem, TagType.PRE_SOLD, AdjustType.TAG));

        Date cutday = KC.date.addDays(pmtDueDate, 4);
        SystemStatus systemStatus = new SystemStatus(cutday, DateUtils.addDays(cutday, -1), DateUtils.addDays(cutday, -2));
        systemStatusMock.getSystemStatus(globalManagementService, systemStatus);
        // 预出让撤销
        TNMAssetTaggingReq req1 = buildTagReq(loanInfo, TagType.PRE_SOLD_REVERT, KC.date.addDays(pmtDueDate, 1));
        tnmAssetTagging.process(req1);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem1 = checkLoanInfo(loanInfo, StageOrderStatus.EXCEED, AdjustType.INTEREST_AND_LATE_FEE);
    }

    /**
     * 订单制-未逾期订单打标
     * 预出让-预出让撤销(逾期超90天)
     */
    @Test
    public void test5() {
        LoanInfoNewItem loanInfo = repayPrepare.createOrderLoanInfo();
        Date pmtDueDate = loanInfo.getTermList().get(0).getPmtDueDate();

        // 预出让
        TNMAssetTaggingReq req = buildTagReq(loanInfo, TagType.PRE_SOLD, KC.date.addDays(pmtDueDate, -1));
        tnmAssetTagging.process(req);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem = checkLoanInfo(loanInfo, StageOrderStatus.WRITE_OFF, AdjustType.TAG);
        // 分期过程标是出让
        Assert.assertFalse(checkTermInfo(loanInfoNewItem, TagType.PRE_SOLD, AdjustType.TAG));

        Date cutday = KC.date.addDays(pmtDueDate, 95);
        SystemStatus systemStatus = new SystemStatus(cutday, DateUtils.addDays(cutday, -1), DateUtils.addDays(cutday, -2));
        systemStatusMock.getSystemStatus(globalManagementService, systemStatus);
        // 预出让撤销
        TNMAssetTaggingReq req1 = buildTagReq(loanInfo, TagType.PRE_SOLD_REVERT, KC.date.addDays(pmtDueDate, 1));
        tnmAssetTagging.process(req1);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem1 = checkLoanInfo(loanInfo, StageOrderStatus.EXCEED, AdjustType.INTEREST_AND_LATE_FEE);
    }

    /**
     * 协商还款互斥标
     */
    @Test
    public void test6() {
        LoanInfoNewItem loanInfo = repayPrepare.getLoanInfoNewItem("CH202401021000016");
        Date pmtDueDate = loanInfo.getTermList().get(0).getPmtDueDate();

        // 预出让
        TNMAssetTaggingReq req = buildTagReq(loanInfo, TagType.PRE_SOLD, KC.date.addDays(pmtDueDate, -1));
        tnmAssetTagging.process(req);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem = checkLoanInfo(loanInfo, StageOrderStatus.WRITE_OFF, AdjustType.TAG);
        // 分期过程标是出让
        Assert.assertFalse(checkTermInfo(loanInfoNewItem, TagType.PRE_SOLD, AdjustType.TAG));

        // 协商还款
        req = buildTagReq(loanInfo, TagType.FPN_NEGOTIATE, KC.date.addDays(pmtDueDate, -1));
        TNMAssetTaggingResp resp = (TNMAssetTaggingResp) tnmAssetTagging.process(req);
        Assert.assertEquals(RespCode.E_003.name(), resp.getRespCode());

        // 预出让撤销
        Date cutday = KC.date.addDays(pmtDueDate, 95);
        SystemStatus systemStatus = new SystemStatus(cutday, DateUtils.addDays(cutday, -1), DateUtils.addDays(cutday, -2));
        systemStatusMock.getSystemStatus(globalManagementService, systemStatus);
        TNMAssetTaggingReq req1 = buildTagReq(loanInfo, TagType.PRE_SOLD_REVERT, KC.date.addDays(pmtDueDate, 1));
        tnmAssetTagging.process(req1);
        // 订单状态为核销
        LoanInfoNewItem loanInfoNewItem1 = checkLoanInfo(loanInfo, StageOrderStatus.EXCEED, AdjustType.INTEREST_AND_LATE_FEE);

        // 协商还款
        req = buildTagReq(loanInfo, TagType.FPN_NEGOTIATE, KC.date.addDays(pmtDueDate, -1));
        resp = (TNMAssetTaggingResp) tnmAssetTagging.process(req);
        Assert.assertEquals(RespCode.S_000.name(), resp.getRespCode());

        // 再出让
        req = buildTagReq(loanInfo, TagType.PRE_SOLD, KC.date.addDays(pmtDueDate, -1));
        resp = (TNMAssetTaggingResp) tnmAssetTagging.process(req);
        Assert.assertEquals(RespCode.E_003.name(), resp.getRespCode());

        // 协商还款撤销
        req = buildTagReq(loanInfo, TagType.FPN_NEGOTIATE_REVERT, KC.date.addDays(pmtDueDate, -1));
        resp = (TNMAssetTaggingResp) tnmAssetTagging.process(req);
        Assert.assertEquals(RespCode.S_000.name(), resp.getRespCode());

        // 再出让
        req = buildTagReq(loanInfo, TagType.PRE_SOLD, KC.date.addDays(pmtDueDate, -1));
        resp = (TNMAssetTaggingResp) tnmAssetTagging.process(req);
        Assert.assertEquals(RespCode.S_000.name(), resp.getRespCode());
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

    /**
     * 校验分期
     * 1. 分期过程标类型
     * 2. 分期台账日志
     * 3. 分期termDealType
     *
     * @param loanInfoNewItem
     * @param tagType
     * @return
     */
    private boolean checkTermInfo(LoanInfoNewItem loanInfoNewItem, TagType tagType, AdjustType adjustType) {
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        boolean termTagNotMatch = termList.stream().anyMatch(term -> !tagType.name().equals(term.getProcessTagType()));
        boolean termLogNotMatch = termList.stream().map(term -> clsLedgerQuery.queryClsTermLog(loanInfoNewItem.getBillNo(), term.getTermId()))
                .anyMatch(termLog -> !adjustType.equals(termLog.getAdjustType()));
        boolean termDealTypeNotMatch = termList.stream().map(term -> clsLedgerQuery.queryClsTerm(loanInfoNewItem.getBillNo(), term.getTermId()))
                .anyMatch(clsTerm -> !checkTermDealType(clsTerm, tagType));
        return termTagNotMatch || termLogNotMatch || termDealTypeNotMatch;
    }

    private boolean checkTermDealType(ClsTerm clsTerm, TagType tagType) {
        switch (tagType) {
            case PRE_SOLD:
            case SOLD:
                return TermDealType.S.equals(clsTerm.getTermDealType());
            case PRE_SOLD_REVERT:
                return clsTerm.getTermDealType() == null;
            default:
                return true;
        }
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
            assetTagging.setTagContent("{}");
            assetTagging.setTagTime(tagDate);
            assetTaggings.add(assetTagging);
        }
        req.setAssetTaggingList(assetTaggings);
        return req;
    }

}
