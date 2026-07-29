package cn.caijiajia.accountingoperation.bizflow.manualdeduct;

import cn.caijiajia.accountingoperation.bo.trail.TrailCommonReq;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.feecalculator.common.constant.TrialDeductTypeEnum;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV3;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class ManualDeductTrailServiceTest {

    @InjectMocks
    private ManualDeductTrailService manualDeductTrailService;

    @Mock
    private RepayTrialFeignClientV3 repayTrialFeignClientV3;

    @Test
    public void testRepayTrialFeignClientV3() {
        // Setup
        final TrailCommonReq trailCommonReq = new TrailCommonReq(Arrays.asList(new TrailOrderInfo("orderNo", "stagePlanNo", 0)), "uid", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new HashMap<>(), new HashMap<>(), new JSONObject(0, false));
        final List<TrailOrderInfo> orderInfoList = Arrays.asList(new TrailOrderInfo("orderNo", "stagePlanNo", 0));

        // Configure RepayTrialFeignClientV3.repayTrial(...).
        final IncomeOrderTrialFeign incomeOrderTrialFeign = new IncomeOrderTrialFeign();
        incomeOrderTrialFeign.setBillNo("billNo");
        incomeOrderTrialFeign.setEarlySettleAmount(0);
        incomeOrderTrialFeign.setStmtNo("stmtNo");
        incomeOrderTrialFeign.setAmount(0);
        incomeOrderTrialFeign.setLeftAmount(0);
        incomeOrderTrialFeign.setRepayAmount(0);
        final IncomePlanTrialFeign incomePlanTrialFeign = new IncomePlanTrialFeign();
        incomePlanTrialFeign.setTermId("termId");
        incomePlanTrialFeign.setStmtNo("stmtNo");
        incomePlanTrialFeign.setAmount(0);
        incomePlanTrialFeign.setLeftAmount(0);
        incomePlanTrialFeign.setRepayAmount(0);
        incomePlanTrialFeign.setAdjustAmountInfoMap(new HashMap<>());
        incomePlanTrialFeign.setTermNo("termNo");
        incomePlanTrialFeign.setRepayScene("repayScene");
        incomePlanTrialFeign.setSubAdjustAmountInfoMap(new HashMap<>());
        incomeOrderTrialFeign.setIncomePlanTrialList(Arrays.asList(incomePlanTrialFeign));
        incomeOrderTrialFeign.setLoanTerm(0);
        incomeOrderTrialFeign.setLastSettleDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        incomeOrderTrialFeign.setLastSettlePaidInt(0);
        final RepaymentTrialRespV3 repaymentTrialRespV3 = new RepaymentTrialRespV3(Arrays.asList(new RepaymentDetailByDeduct("bizSerial", TrialDeductTypeEnum.OVER_PAY, 0, Arrays.asList(incomeOrderTrialFeign), 0)), new HashMap<>(), new JSONObject(0, false));
        when(repayTrialFeignClientV3.repayTrial(any(RepaymentTrialReqV3.class))).thenReturn(repaymentTrialRespV3);

        // Run the test
        try {
            final RepaymentTrialRespV3 result = manualDeductTrailService.repayTrialFeignClientV3(trailCommonReq, orderInfoList, 0);
        }catch (Exception e){

        }

    }
}