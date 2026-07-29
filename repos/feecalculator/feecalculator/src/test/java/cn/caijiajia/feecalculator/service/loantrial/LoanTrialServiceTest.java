package cn.caijiajia.feecalculator.service.loantrial;

import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.configs.ProductConfigService;
import cn.caijiajia.feecalculator.service.v2.adjust.AdjustOneInterestService;
import cn.caijiajia.feecalculator.service.v2.coupon.CouponServiceV2;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.feecalculator.service.v2.loantrial.LoanTrialService;
import cn.caijiajia.feecalculator.service.v2.method.RepayMethodFactory;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.lendrule.RepayPlanConfig;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.enums.RepayMethod;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author yinjiaqi
 * @Date 2020/5/19 11:30
 */
public class LoanTrialServiceTest {

    @InjectMocks
    private LoanTrialService loanTrialService;
    @Mock
    private ProductConfigService productConfigService;
    @Mock
    private FundConfigsService fundConfigsService;
    @Mock
    private RepayMethodFactory repayMethodFactory;
    @InjectMocks
    private CouponServiceV2 couponService;
    @Mock
    private AdjustOneInterestService adjustOneInterestService;
    @InjectMocks
    private CalcPlanService calcPlanService;

    private static int PRINCIPAL = 1000000;
    private static int TOTAL_STAGE = 12;
    private static BigDecimal ANNUAL_FEE_RATE = BigDecimal.valueOf(0.35);

    private static Date LEND_DATE = DateUtil.convert2Date("2020-05-19", "yyyy-MM-dd");

    private static BigDecimal capitalIRR = BigDecimal.valueOf(0.08);

    private static LoanTrialBo loanTrialBo;

    private static RepayPlanConfig warrantyFeeConfig = RepayPlanConfig.builder()
            .containWarrantyFee(true)
            .build();

    private static LendRule lendRule = LendRule.builder()
            .rate(capitalIRR.multiply(FunctionTools.ONE_HUNDRED))
            .build();

    private static ProductGroup productGroupCd = new ProductGroup();
    private static ProductSub productSub = new ProductSub();

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        initData();
    }

    private void initData() {
        loanTrialBo = LoanTrialBo.builder()
                .bank("TEST")
                .assetId("TEST")
                .productGroupCd("TEST")
                .productCd("TEST")
                .productSubCd("TEST")
                .principal(PRINCIPAL)
                .totalStage(TOTAL_STAGE)
                .annualFeeRate(ANNUAL_FEE_RATE)
                .businessType("CASH")
                .lendDate(LEND_DATE)
                .build();
//        Mockito.when(repayMethodFactory.getRepayMethodFactory(RepayMethod.AI)).thenReturn(new EqualPrincipalAndInterestService());
//        Mockito.when(repayMethodFactory.getRepayMethodFactory(RepayMethod.OT)).thenReturn(new CalcInterestByDayService());
        Mockito.when( productConfigService.mapProductGroupByCode("TEST")).thenReturn(productGroupCd);
        Mockito.when( productConfigService.mapProductSubByCode("TEST","TEST")).thenReturn(productSub);
    }

    @Test
    public void equalPrincipalAndInterest(){

        productSub.repayMethod = RepayMethod.AI;
        productGroupCd.productGroupType = ProductGroupType.D;

        Mockito.when(fundConfigsService.getLendRule("TEST","TEST", loanTrialBo.getUid())).thenReturn(lendRule);
//        Mockito.when(productConfigService.mapProductByCode("")).thenReturn(newConfigDimension);

//        Mockito.when(couponService.calcTrialStagePlansAndCoupon(Lists.newArrayList(), loanTrialBo, lendRule, productSub)).thenCallRealMethod();
        LoanTrialResp loanTrialResp = loanTrialService.loanTrial(loanTrialBo);

        System.out.println(JSONObject.toJSONString(loanTrialResp));
    }
}
