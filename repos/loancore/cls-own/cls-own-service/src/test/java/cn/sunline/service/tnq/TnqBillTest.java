package cn.sunline.service.tnq;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.param.enums.LoanStatusEnum;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.service.structure.SystemStatus;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.service.mock.SystemStatusMock;
import org.apache.commons.lang.time.DateUtils;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Profile;

import java.util.Date;


/**
 * <pre>
 * 订单查询测试类
 * </pre>
 * Created by wangtaotao on 2020/12/24.
 */
@Profile("local")
public class TnqBillTest extends BaseTest {

    @Mock
    private SystemStatusService globalManagementService;

    @Autowired
    @Qualifier("tnqBill")
    private CommonProcessor commonProcessorBill;
    @Autowired
    private SystemStatusMock systemStatusMock;

    @Before
    public void before() {
        Date cutday = new Date();
        SystemStatus systemStatus = new SystemStatus(cutday, DateUtils.addDays(cutday, -1), DateUtils.addDays(cutday, -2));
        systemStatusMock.getSystemStatus(globalManagementService, systemStatus);
    }

    /**
     * 只查询订单条数
     * 1.uid,带订单状态: N,S,F
     * 2.订单号
     * 3.对客订单号
     */
    @Test
    public void queryLoanCount() {
        // 根据uid查询
        TNQBillReq req = new TNQBillReq();
        req.setUid("81d7c261-40f2-4c11-bc94-5ac58612b4b6");
        req.setRange(QueryRange.LC.name());
        req.setStatuses(Lists.newArrayList(LoanStatusEnum.N.name(), LoanStatusEnum.S.name(), LoanStatusEnum.F.name()));
        RespInfo respInfo = commonProcessorBill.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList("BT202202101000080", "BT202202101000081", "BT202202101000082"));
        req1.setRange(QueryRange.LC.name());
        RespInfo respInfo1 = commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQBillReq req2 = new TNQBillReq();
        req2.setCusOrderNos(Lists.newArrayList("316162152222A64467", "316162152222A64680", "316162152222A66284"));
        req2.setRange(QueryRange.LC.name());
        RespInfo respInfo2 = commonProcessorBill.process(req2);
        Assert.assertNotNull(respInfo2);
        Assert.assertEquals("S_000", respInfo2.getRespCode());
    }

    /**
     * 只查询订单条数(包含归档订单)
     * 1.uid,带订单状态: S
     * 2.订单号
     * 3.对客订单号
     */
    @Test
    public void queryLoanCountWithArch() {
        // 根据uid查询
        TNQBillReq req = new TNQBillReq();
        req.setUid("e2c5753b-36a4-42fc-8f81-3d579beb3324");
        req.setRange(QueryRange.LC.name());
        req.setStatuses(Lists.newArrayList(LoanStatusEnum.S.name()));
        RespInfo respInfo = commonProcessorBill.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList("AS202105281000042", "AS202105311000067", "AS202106011000032"));
        req1.setRange(QueryRange.LC.name());
        RespInfo respInfo1 = commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQBillReq req2 = new TNQBillReq();
        req2.setCusOrderNos(Lists.newArrayList("316160614115S62278", "316160614115V62088", "316160614116153139"));
        req2.setRange(QueryRange.LC.name());
        RespInfo respInfo2 = commonProcessorBill.process(req2);
        Assert.assertNotNull(respInfo2);
        Assert.assertEquals("S_000", respInfo2.getRespCode());
    }

    /**
     * 查询订单层数据
     * 1.uid,带订单状态: N,S,F
     * 2.订单号
     * 3.对客订单号
     */
    @Test
    public void queryLoanData() {
        // 根据uid查询
        TNQBillReq req = new TNQBillReq();
        req.setUid("81d7c261-40f2-4c11-bc94-5ac58612b4b6");
        req.setRange(QueryRange.L.name());
        req.setStatuses(Lists.newArrayList(LoanStatusEnum.N.name(), LoanStatusEnum.S.name(), LoanStatusEnum.F.name()));
        RespInfo respInfo = commonProcessorBill.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList("BT202202101000080", "BT202202101000081", "BT202202101000082"));
        req1.setRange(QueryRange.L.name());
        RespInfo respInfo1 = commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQBillReq req2 = new TNQBillReq();
        req2.setCusOrderNos(Lists.newArrayList("316162152222A64467", "316162152222A64680", "316162152222A66284"));
        req2.setRange(QueryRange.L.name());
        RespInfo respInfo2 = commonProcessorBill.process(req2);
        Assert.assertNotNull(respInfo2);
        Assert.assertEquals("S_000", respInfo2.getRespCode());
    }

    /**
     * 查询订单层数据(包含归档订单)
     * 1.uid,带订单状态: S
     * 2.订单号
     * 3.对客订单号
     */
    @Test
    public void queryLoanDataWithArch() {
        // 根据uid查询
        TNQBillReq req = new TNQBillReq();
        req.setUid("e2c5753b-36a4-42fc-8f81-3d579beb3324");
        req.setRange(QueryRange.L.name());
        req.setStatuses(Lists.newArrayList(LoanStatusEnum.S.name()));
        RespInfo respInfo = commonProcessorBill.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList("AS202105281000042", "AS202105311000067", "AS202106011000032"));
        req1.setRange(QueryRange.L.name());
        RespInfo respInfo1 = commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQBillReq req2 = new TNQBillReq();
        req2.setCusOrderNos(Lists.newArrayList("316160614115S62278", "316160614115V62088", "316160614116153139"));
        req2.setRange(QueryRange.L.name());
        RespInfo respInfo2 = commonProcessorBill.process(req2);
        Assert.assertNotNull(respInfo2);
        Assert.assertEquals("S_000", respInfo2.getRespCode());
    }

    /**
     * 查询订单层数据
     * 1.uid,带订单状态: N,S,F
     * 2.订单号
     * 3.对客订单号
     */
    @Test
    public void queryTermData() {
        // 根据uid查询
        TNQBillReq req = new TNQBillReq();
        req.setUid("81d7c261-40f2-4c11-bc94-5ac58612b4b6");
        req.setRange(QueryRange.T.name());
        req.setStatuses(Lists.newArrayList(LoanStatusEnum.N.name(), LoanStatusEnum.S.name(), LoanStatusEnum.F.name()));
        RespInfo respInfo = commonProcessorBill.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList("BT202202101000080", "BT202202101000081", "BT202202101000082"));
        req1.setRange(QueryRange.T.name());
        RespInfo respInfo1 = commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQBillReq req2 = new TNQBillReq();
        req2.setCusOrderNos(Lists.newArrayList("316162152222A64467", "316162152222A64680", "316162152222A66284"));
        req2.setRange(QueryRange.T.name());
        RespInfo respInfo2 = commonProcessorBill.process(req2);
        Assert.assertNotNull(respInfo2);
        Assert.assertEquals("S_000", respInfo2.getRespCode());
    }

    /**
     * 查询订单层数据(包含归档订单)
     * 1.uid,带订单状态: S
     * 2.订单号
     * 3.对客订单号
     */
    @Test
    public void queryTermDataWithArch() {
        // 根据uid查询
        TNQBillReq req = new TNQBillReq();
        req.setUid("e2c5753b-36a4-42fc-8f81-3d579beb3324");
        req.setRange(QueryRange.T.name());
        req.setStatuses(Lists.newArrayList(LoanStatusEnum.S.name()));
        RespInfo respInfo = commonProcessorBill.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList("AS202105281000042", "AS202105311000067", "AS202106011000032"));
        req1.setRange(QueryRange.T.name());
        RespInfo respInfo1 = commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQBillReq req2 = new TNQBillReq();
        req2.setCusOrderNos(Lists.newArrayList("316160614115S62278", "316160614115V62088", "316160614116153139"));
        req2.setRange(QueryRange.T.name());
        RespInfo respInfo2 = commonProcessorBill.process(req2);
        Assert.assertNotNull(respInfo2);
        Assert.assertEquals("S_000", respInfo2.getRespCode());
    }

    @Test
    public void queryTermDataWithFreePay() {
        // 根据订单号查询
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList("BT2206211458118198"));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        LoanInfoNewItem loanInfoNewItem = respInfo.getLoanList().get(0);
        Assert.assertNotNull(loanInfoNewItem.getLastSettleDate());
        Assert.assertNotNull(loanInfoNewItem.getLastSettlePaidInt());
    }

    @Test
    public void queryNegotiateLoan() {
        // 根据订单号查询
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList("CT202007141000125"));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        LoanInfoNewItem loanInfoNewItem = respInfo.getLoanList().get(0);
        Assert.assertNotNull(loanInfoNewItem.getNegotiateStatus());
        Assert.assertNotNull(loanInfoNewItem.getNegotiateDate());
        Assert.assertNotNull(loanInfoNewItem.getNegotiateStagePlanList());
    }

    @Test
    public void querySoldPayoff() {
        // 根据订单号查询
        TNQBillReq req1 = new TNQBillReq();
        req1.setBillNos(Lists.newArrayList("CH202412091000009"));
        req1.setRange(QueryRange.T.name());
        TNQBillResp respInfo1 = (TNQBillResp) commonProcessorBill.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());
        final LoanTermNewItem loanTermNewItem = respInfo1.getLoanList().get(0).getTermList().get(0);
        Assert.assertEquals(loanTermNewItem.getSoldPayoff(), Indicator.Y.name());
        Assert.assertNotNull(loanTermNewItem.getSoldPayoffTime());
    }

}