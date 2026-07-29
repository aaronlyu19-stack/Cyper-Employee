package cn.caijiajia.feecalculator.service.loantrial;

import cn.caijiajia.feecalculator.ApplicationTest;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.v2.bo.AccountConfig;
import cn.caijiajia.feecalculator.common.v2.bo.CalcTrialPlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanDetail;
import cn.caijiajia.feecalculator.service.v2.method.impl.TradePlanCalcService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
/**
 * @author yinjiaqi
 * @Date 2020/5/19 11:30
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationTest.class})
@ActiveProfiles("local")
@Ignore
public class LoanTrialServiceTest2 {

    @Autowired
    private TradePlanCalcService equalPrincipalAndInterestAndAdjust;

    private static int PRINCIPAL = 100000;
    private static int TOTAL_STAGE = 3;
    private static BigDecimal ANNUAL_FEE_RATE = BigDecimal.valueOf(0.2399);

    private static Date LEND_DATE = DateUtil.convert2Date("2020-01-01", "yyyy-MM-dd");

    private static AccountConfig accountConfig = AccountConfig.builder()
            .outAccountDay(1)
            .repayDay(10)
            .build();

    @Test
    public void equalPrincipalAndInterest(){
        CalcTrialPlanBo calcTrialPlanBo = new CalcTrialPlanBo();
        calcTrialPlanBo.setPrincipal(PRINCIPAL);
        calcTrialPlanBo.setStage(TOTAL_STAGE);
        calcTrialPlanBo.setLendDate(LEND_DATE);
        calcTrialPlanBo.setAnnualFeeRate(ANNUAL_FEE_RATE);
        calcTrialPlanBo.setAccountConfig(accountConfig);

        List<TrialPlanDetail> trialPlanDetails = equalPrincipalAndInterestAndAdjust.trialPlans(calcTrialPlanBo);

        assertEquals(trialPlanDetails.size(), calcTrialPlanBo.getStage());
        assertEquals(trialPlanDetails.stream().mapToInt(TrialPlanDetail::getPrincipal).sum(), calcTrialPlanBo.getPrincipal());
        assertEquals(trialPlanDetails.size(), calcTrialPlanBo.getStage());
        assertEquals(trialPlanDetails.size(), calcTrialPlanBo.getStage());


        System.out.println(JSONObject.toJSONString(trialPlanDetails));
    }
}
