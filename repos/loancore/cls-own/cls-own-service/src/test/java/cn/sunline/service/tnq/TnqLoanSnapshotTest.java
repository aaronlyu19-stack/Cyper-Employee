package cn.sunline.service.tnq;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotReq;
import cn.sunline.cls.base.service.api.tnq.proto.TnqLoanSnapshotResp;
import cn.sunline.cls.base.service.comm.respcode.TnqRespCode;
import cn.sunline.cls.param.enums.SnapshotType;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.service.structure.SystemStatus;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.mock.SystemStatusMock;
import cn.sunline.service.repay.RepayPrepare;
import com.google.common.collect.Lists;
import org.apache.commons.lang.time.DateUtils;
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
 * 订单快照查询测试类
 * </pre>
 * Created by wangtaotao on 2022/3/9.
 */
@Ignore
public class TnqLoanSnapshotTest extends BaseTest {

    @Autowired
    @Qualifier("tnqLoanSnapshot")
    private CommonProcessor commonProcessorLoanSnapshot;
    @SpyBean
    private SystemStatusService globalManagementService;
    @Autowired
    private SystemStatusMock systemStatusMock;
    @Autowired
    private RepayPrepare repayPrepare;

    @Before
    public void before() {
        Date cutday = new Date();
        SystemStatus systemStatus = new SystemStatus(cutday, DateUtils.addDays(cutday, -1), DateUtils.addDays(cutday, -2));
        systemStatusMock.getSystemStatus(globalManagementService, systemStatus);
    }

    @Test
    public void testTnqLoanSnapshot(){
        LoanInfoNewItem loanInfo = repayPrepare.createOrderLoanInfo();
        TnqLoanSnapshotReq req = new TnqLoanSnapshotReq();
        req.setUid(loanInfo.getUid());
        req.setBillNos(Lists.newArrayList(loanInfo.getBillNo()));
        req.setSnapshotType(SnapshotType.WITHDRAW.name());
        TnqLoanSnapshotResp resp = (TnqLoanSnapshotResp) commonProcessorLoanSnapshot.process(req);
        Assert.assertNotNull(resp);
        Assert.assertEquals(TnqRespCode.TQLS_000.code(), resp.getRespCode());
    }
}
