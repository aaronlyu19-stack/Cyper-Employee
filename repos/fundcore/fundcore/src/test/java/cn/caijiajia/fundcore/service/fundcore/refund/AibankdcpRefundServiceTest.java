package cn.caijiajia.fundcore.service.fundcore.refund;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

public class AibankdcpRefundServiceTest extends BaseMockTest {

    @InjectMocks
    private AibankdcpRefundService aibankdcpRefundService;

    @Mock
    private StagePlanService stagePlanService;

    @Test
    public void test() {
        String respInfo = "{\"bank\":\"AIBANKDCP\",\"bizSerial\":\"6cc8bfe1-7b71-4399-9bb1-5fbf64cdef64-EP202101261000115\",\"ext\":\"{\\\"refundType\\\":\\\"REFUND_PART\\\",\\\"expectHoldTime\\\":\\\"2021-03-06\\\",\\\"refundTime\\\":\\\"2021-02-06\\\"}\",\"notifyPlans\":[{\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":32946,\"merchantFee\":0,\"prepaymentFee\":0,\"principle\":1056,\"realRepayAmount\":1056,\"stageNo\":1,\"stageOrderNo\":\"EP202101261000115\",\"status\":\"LENDING\",\"totalAmount\":1056,\"warrantyFee\":0},{\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":32946,\"merchantFee\":0,\"prepaymentFee\":0,\"principle\":1056,\"realRepayAmount\":1056,\"stageNo\":2,\"stageOrderNo\":\"EP202101261000115\",\"status\":\"LENDING\",\"totalAmount\":1056,\"warrantyFee\":0},{\"fee\":0,\"interest\":0,\"lateFee\":0,\"leftAmount\":32946,\"merchantFee\":0,\"prepaymentFee\":0,\"principle\":1056,\"realRepayAmount\":1056,\"stageNo\":3,\"stageOrderNo\":\"EP202101261000115\",\"status\":\"PAY_OFF\",\"totalAmount\":1056,\"warrantyFee\":0}],\"repaymentDate\":1612144909136,\"stageOrderNo\":\"EP202101261000115\",\"type\":\"REFUND\",\"uid\":\"f5d4a22d-62b1-4b77-a447-b030d9654650\"}";

        DbKeyThreadlocalStore.setBankThreadLocal("AIBANKDCP");
        IncomeNotify incomeNotifyInfo = JSONObject.parseObject(respInfo, IncomeNotify.class);

//        List<StagePlan> stagePlans = this.stagePlanService.getStagePlanByStageOrderNo("EP202101261000115");
//
        List<StagePlan> all = new ArrayList<>();
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setHbStatus(StagePlanStatus.LENDING.name());
        stagePlan1.setFundStatus(StagePlanStatus.LENDING.name());
        stagePlan1.setStageNo(1);
        StagePlan stagePlan2 = new StagePlan();
        stagePlan2.setHbStatus(StagePlanStatus.LENDING.name());
        stagePlan2.setFundStatus(StagePlanStatus.LENDING.name());
        stagePlan2.setStageNo(2);
        StagePlan stagePlan3 = new StagePlan();
        stagePlan3.setHbStatus(StagePlanStatus.LENDING.name());
        stagePlan3.setFundStatus(StagePlanStatus.LENDING.name());
        stagePlan3.setStageNo(3);
        all.add(stagePlan1);
        all.add(stagePlan2);
        all.add(stagePlan3);

        List<Integer> stageOfPasteTag = this.aibankdcpRefundService.getStageOfPasteTag(incomeNotifyInfo, all, false);

        System.out.println(JSON.toJSONString(stageOfPasteTag));
    }
}
