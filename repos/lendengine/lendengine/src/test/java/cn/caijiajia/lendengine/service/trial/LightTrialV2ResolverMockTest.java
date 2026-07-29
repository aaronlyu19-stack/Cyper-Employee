package cn.caijiajia.lendengine.service.trial;

import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialLightAssetResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.client.delegator.FeeCalculatorDelegator;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.impl.trial.resolver.LightTrialV2Resolver;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.compress.utils.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author handian
 * @Date 2022/5/30 14:50
 * @Description:
 */
public class LightTrialV2ResolverMockTest extends BaseMockTest {

    @InjectMocks
    private LightTrialV2Resolver resolver;

    @Mock
    private LoanTrialFeignClient loanTrialFeignClient;

    @Mock
    private FeeCalculatorDelegator delegator;

    @Mock
    private Configs configs;

    @Test
    public void test() {
        TrialInput input = new TrialInput();
        input.setAssetBank(BankEnum.TCQZC.name());
        input.setAssetProductId(BankEnum.TCQZC.name());
        input.setUid("abc");
        input.setBizType(BizTypeCode.CASH);
        input.setLendAmount(100000);
        input.setStage(3);
        LoanTrialLightAssetResp resp = new LoanTrialLightAssetResp();
        resp.setAnnualFeeRate(BigDecimal.ONE);
        resp.setAssetId(BankEnum.TCQZC.name());
        resp.setBank(BankEnum.TCQZC.name());
        resp.setFeeRateDsp("這是一個測試");
        resp.setLendDate(new Date());
        resp.setPrincipal(100000);
        resp.setTotalAmount(100000);
        resp.setTotalCutInterestRates(0);
        resp.setTotalStage(3);
        resp.setUid("abc");

        List<TrialPlanLightAssetDetail> trialStagePlans = Lists.newArrayList();
        for (int i = 0; i < 5; i++) {
            TrialPlanLightAssetDetail detail = TrialPlanLightAssetDetail.builder()
                    .cutInterestRates(i)
                    .merchantFee(i)
                    .interest(i)
                    .principal(i)
                    .stageNo(i)
                    .repaymentDate(new Date())
                    .warrantyFee(i)
                    .build();
            trialStagePlans.add(detail);
        }
        resp.setTrialStagePlans(trialStagePlans);
        Mockito.when(loanTrialFeignClient.lightLoanTrial(Mockito.any())).thenReturn(resp);
        Mockito.when(delegator.calcPlanIRR(Mockito.any())).thenReturn(CalcPlanIrrResp.builder()
                .nameAnnualFeeRate(BigDecimal.ONE)
                .realAnnualFeeRate(BigDecimal.ONE)
                .build()
        );
        TrialOutput trial = resolver.trial(input);
        Assert.assertNotNull(trial);
    }
}
