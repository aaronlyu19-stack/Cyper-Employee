package cn.sunline.service.tnq;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractResp;
import cn.sunline.cls.base.service.tnq.contract.TNQContractConstants;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.param.enums.LoanStatus;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.SpyBean;

import java.util.Date;


/**
 * <pre>
 * 订单查询测试类
 * </pre>
 * Created by wangtaotao on 2020/12/24.
 */
@Ignore
public class TnqContractlTest extends BaseTest {

    @SpyBean
    private SystemStatusService globalManagementService;

    @Autowired
    @Qualifier("tnqContract")
    private CommonProcessor tnqContract;
    @Autowired
    private SystemStatusMock systemStatusMock;

    @Before
    public void before() {
        Date cutday = new Date();
        SystemStatus systemStatus = new SystemStatus(cutday, DateUtils.addDays(cutday, -1), DateUtils.addDays(cutday, -2));
        systemStatusMock.getSystemStatus(globalManagementService, systemStatus);
    }

    /**
     * 只查询订单条数,只支持按uid查询
     * 1.uid不能为空
     * 2.支持businessType和status,不支持其他参数
     * 带订单状态: S,N
     * 带渠道: abc
     */
    @Test
    public void queryLoanCount() {
        // 根据uid查询
        TNQContractReq req = new TNQContractReq();
        req.setUid("81d7c261-40f2-4c11-bc94-5ac58612b4b6");
        req.setRange(QueryRange.L.name());
        req.setExtendField(TNQContractConstants.QUERY_LOAN_COUNT);
        req.setStatuses(Lists.newArrayList(LoanStatus.N, LoanStatus.S));
        req.setChannel("abc");
        RespInfo respInfo = tnqContract.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
    }

    /**
     * 只查询订单条数(包含归档订单)
     * 1.uid不能为空
     * 2.支持businessType和status,不支持其他参数
     * 带订单状态: S,N
     * 带渠道: abc
     */
    @Test
    public void queryLoanCountWithArch() {
        // 根据uid查询
        TNQContractReq req = new TNQContractReq();
        req.setUid("e2c5753b-36a4-42fc-8f81-3d579beb3324");
        req.setRange(QueryRange.L.name());
        req.setExtendField(TNQContractConstants.QUERY_LOAN_COUNT);
        req.setStatuses(Lists.newArrayList(LoanStatus.N, LoanStatus.S));
        req.setChannel("abc");
        RespInfo respInfo = tnqContract.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
    }

    /**
     * 合同查询,只支持按uid查询
     * 1.uid不能为空
     * 2.支持businessType,channel和productGroupCd,不支持其他参数
     * 带businessType: BT_GROUP,DCP_GROUP
     */
    @Test
    public void queryContractData() {
        // 根据uid查询
        TNQContractReq req = new TNQContractReq();
        req.setUid("81d7c261-40f2-4c11-bc94-5ac58612b4b6");
        req.setRange(QueryRange.C.name());
        req.setBusinessTypes(Lists.newArrayList("BALANCE_TRANSFER", "ENJOY_PAY"));
        RespInfo respInfo = tnqContract.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
    }

    /**
     * 只查询订单条数(包含归档订单)
     * 1.uid不能为空
     * 2.支持businessType和status,不支持其他参数
     * 带订单状态: S,N
     * 带渠道: abc
     */
    @Test
    public void queryContractDataWithArch() {
        // 根据uid查询
        TNQContractReq req = new TNQContractReq();
        req.setUid("e2c5753b-36a4-42fc-8f81-3d579beb3324");
        req.setRange(QueryRange.C.name());
        req.setBusinessTypes(Lists.newArrayList("BALANCE_TRANSFER", "ENJOY_PAY"));
        RespInfo respInfo = tnqContract.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
    }

    /**
     * 查询订单层数据
     * 1.uid,带订单状态: N,S
     * 2.订单号
     * 3.对客订单号
     */
    @Test
    public void queryLoanData() {
        // 根据uid查询
        TNQContractReq req = new TNQContractReq();
        req.setUid("81d7c261-40f2-4c11-bc94-5ac58612b4b6");
        req.setRange(QueryRange.L.name());
        req.setStatuses(Lists.newArrayList(LoanStatus.N, LoanStatus.S));
        RespInfo respInfo = tnqContract.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQContractReq req1 = new TNQContractReq();
        req1.setBillNos(Lists.newArrayList("BT202202101000080", "BT202202101000081", "BT202202101000082"));
        req1.setRange(QueryRange.L.name());
        RespInfo respInfo1 = tnqContract.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQContractReq req2 = new TNQContractReq();
        req2.setCusOrderNos(Lists.newArrayList("316162152222A64467", "316162152222A64680", "316162152222A66284"));
        req2.setRange(QueryRange.L.name());
        RespInfo respInfo2 = tnqContract.process(req2);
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
        TNQContractReq req = new TNQContractReq();
        req.setUid("e2c5753b-36a4-42fc-8f81-3d579beb3324");
        req.setRange(QueryRange.L.name());
        req.setStatuses(Lists.newArrayList(LoanStatus.S));
        RespInfo respInfo = tnqContract.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQContractReq req1 = new TNQContractReq();
        req1.setBillNos(Lists.newArrayList("AS202105281000042", "AS202105311000067", "AS202106011000032"));
        req1.setRange(QueryRange.L.name());
        RespInfo respInfo1 = tnqContract.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQContractReq req2 = new TNQContractReq();
        req2.setCusOrderNos(Lists.newArrayList("316160614115S62278", "316160614115V62088", "316160614116153139"));
        req2.setRange(QueryRange.L.name());
        RespInfo respInfo2 = tnqContract.process(req2);
        Assert.assertNotNull(respInfo2);
        Assert.assertEquals("S_000", respInfo2.getRespCode());
    }

    /**
     * 查询订单层数据
     * 1.uid,带订单状态: N,S
     * 2.订单号
     * 3.对客订单号
     */
    @Test
    public void queryTermData() {
        // 根据uid查询
        TNQContractReq req = new TNQContractReq();
        req.setUid("81d7c261-40f2-4c11-bc94-5ac58612b4b6");
        req.setRange(QueryRange.T.name());
        req.setStatuses(Lists.newArrayList(LoanStatus.N, LoanStatus.S));
        RespInfo respInfo = tnqContract.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQContractReq req1 = new TNQContractReq();
        req1.setBillNos(Lists.newArrayList("BT202202101000080", "BT202202101000081", "BT202202101000082"));
        req1.setRange(QueryRange.T.name());
        RespInfo respInfo1 = tnqContract.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQContractReq req2 = new TNQContractReq();
        req2.setCusOrderNos(Lists.newArrayList("316162152222A64467", "316162152222A64680", "316162152222A66284"));
        req2.setRange(QueryRange.T.name());
        RespInfo respInfo2 = tnqContract.process(req2);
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
        TNQContractReq req = new TNQContractReq();
        req.setUid("e2c5753b-36a4-42fc-8f81-3d579beb3324");
        req.setRange(QueryRange.T.name());
        req.setStatuses(Lists.newArrayList(LoanStatus.S));
        RespInfo respInfo = tnqContract.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());

        // 根据订单号查询
        TNQContractReq req1 = new TNQContractReq();
        req1.setBillNos(Lists.newArrayList("AS202105281000042", "AS202105311000067", "AS202106011000032"));
        req1.setRange(QueryRange.T.name());
        RespInfo respInfo1 = tnqContract.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());

        // 根据对客订单号查询
        TNQContractReq req2 = new TNQContractReq();
        req2.setCusOrderNos(Lists.newArrayList("316160614115S62278", "316160614115V62088", "316160614116153139"));
        req2.setRange(QueryRange.T.name());
        RespInfo respInfo2 = tnqContract.process(req2);
        Assert.assertNotNull(respInfo2);
        Assert.assertEquals("S_000", respInfo2.getRespCode());
    }

    @Test
    public void queryTermDataWithFreePay() {
        // 根据订单号查询
        TNQContractReq req1 = new TNQContractReq();
        req1.setBillNos(Lists.newArrayList("BT2206211458118198"));
        req1.setRange(QueryRange.T.name());
        TNQContractResp respInfo1 = (TNQContractResp) tnqContract.process(req1);
        Assert.assertNotNull(respInfo1);
        Assert.assertEquals("S_000", respInfo1.getRespCode());
        LoanInfoItem loanInfoItem = respInfo1.getContrList().get(0).getLoanList().get(0);
        Assert.assertNotNull(loanInfoItem.getLastSettleDate());
        Assert.assertNotNull(loanInfoItem.getLastSettlePaidInt());
    }
}