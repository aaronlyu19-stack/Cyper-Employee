package cn.caijiajia.feecalculator.service.v2.negotiate;

import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.v2.req.negotiate.NegotiateTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.negotiate.NegotiateTrialResp;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.repaytrial.BaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runners.JUnit4;
import org.mockito.InjectMocks;

import java.util.UUID;

public class NegotiateRepaymentServiceTest extends CommonBaseTest {

    @InjectMocks
    private NegotiateRepaymentService negotiateRepaymentService;

    @Test
    public void trial1() {
        NegotiateTrialReq req = NegotiateTrialReq.builder()
                .firstRepaymentDate(DateUtil.conver2Date("20231211"))
                .bizSerial(UUID.randomUUID().toString())
                .negotiateApplyAmount(123451)
                .negotiateStage(3)
                .uid(UUID.randomUUID().toString())
                .build();
        NegotiateTrialResp resp = negotiateRepaymentService.trial(req);
        Assert.assertEquals("[{\"leftAmount\":41150,\"repaymentDate\":1702224000000,\"stageNo\":1,\"totalAmount\":41150},{\"leftAmount\":41150,\"repaymentDate\":1704902400000,\"stageNo\":2,\"totalAmount\":41150},{\"leftAmount\":41151,\"repaymentDate\":1707580800000,\"stageNo\":3,\"totalAmount\":41151}]",
                JSONObject.toJSONString(resp.getNegotiateStagePlanList()));
    }

    @Test
    public void trial2() {
        NegotiateTrialReq req = NegotiateTrialReq.builder()
                .firstRepaymentDate(DateUtil.conver2Date("20231231"))
                .bizSerial(UUID.randomUUID().toString())
                .negotiateApplyAmount(123451)
                .negotiateStage(12)
                .uid(UUID.randomUUID().toString())
                .build();
        NegotiateTrialResp resp = negotiateRepaymentService.trial(req);
        Assert.assertEquals("[{\"leftAmount\":10287,\"repaymentDate\":1703952000000,\"stageNo\":1,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1706630400000,\"stageNo\":2,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1709136000000,\"stageNo\":3,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1711814400000,\"stageNo\":4,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1714406400000,\"stageNo\":5,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1717084800000,\"stageNo\":6,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1719676800000,\"stageNo\":7,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1722355200000,\"stageNo\":8,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1725033600000,\"stageNo\":9,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1727625600000,\"stageNo\":10,\"totalAmount\":10287},{\"leftAmount\":10287,\"repaymentDate\":1730304000000,\"stageNo\":11,\"totalAmount\":10287},{\"leftAmount\":10294,\"repaymentDate\":1732896000000,\"stageNo\":12,\"totalAmount\":10294}]",
                JSONObject.toJSONString(resp.getNegotiateStagePlanList()));
    }
}