package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.conditioncomputestarter.util.StringUtil;
import cn.caijiajia.feecalculator.bo.FundTrialResp;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.configs.ProductConfigService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Ignore
public class OverUpperLimitRateTest extends BaseTest {

    @Autowired
    private LoanTrialController loanTrialController;

    @MockBean
    private FundConfigsService fundConfigsService;

    @MockBean
    private ProductConfigService productConfigService;

    @MockBean
    private BankGateWayClient bankGateWayClient;

    private static final String lendType;

    private static final String PATH = "case_data/lend";

    private static final Map<String, LendConfig> lendConfigMap = Maps.newHashMap();

    static LendRule warrantyFee_05;
    static LendRule warrantyFee_073;
    static {
        warrantyFee_05 = JSONObject.parseObject("{\"assetRepayCardConfig\":false,\"bankCardType\":\"[\\\"debit\\\"]\",\"bankIcon\":\"1\",\"borrowingAmountLimit\":\"all\",\"bottom\":true,\"capitalLendTrial\":false,\"cooperationState\":\"online\",\"couponType\":\"INTEREST_DISCOUNT_COUPON,FIXED_RATE_COUPON,INTEREST\",\"creditQuotaTransmission\":{\"transmissionType\":\"CUSTOMER_LOAN_AMOUT\"},\"creditRules\":\"signle\",\"displayNameToGuest\":\"盛京银行\",\"effectiveBalanceMap\":{\"INTEREST_DISCOUNT_COUPON\":[\"WARRANTY_FEE\"],\"FIXED_RATE_COUPON\":[\"WARRANTY_FEE\"],\"INTEREST\":[\"WARRANTY_FEE\"]},\"financialProducts\":\"[\\\"BUSINESS_LOAN\\\",\\\"BALANCE_TRANSFER\\\",\\\"CASH\\\",\\\"HUGE_LOAN\\\",\\\"API_ASSET_SELF\\\"]\",\"fundDarkPeriod\":{\"darkEndTime\":\"09:00\",\"darkPeriod\":true,\"darkStartTime\":\"22:00\"},\"jointModeling\":false,\"lendingAging\":10,\"loanSuccessRate\":90.00,\"loanUseConfigs\":[],\"multiLendFundDarkPeriod\":[{\"darkPeriod\":false}],\"multiRepayFundDarkPeriod\":[{\"darkPeriod\":false}],\"overdueReportPBC\":false,\"periodAmountMapping\":[{\"maxAmt\":30000,\"minAmt\":500,\"period\":3},{\"maxAmt\":30000,\"minAmt\":500,\"period\":6},{\"maxAmt\":30000,\"minAmt\":500,\"period\":12}],\"progressiveUnit\":\"oneCent\",\"protocolPaymentConfig\":false,\"queryPbccrc\":false,\"rate\":7.30,\"recommendStage\":\"\",\"repayCouponEffectiveBalance\":[],\"repayCouponTypeList\":[],\"repayPlanConfig\":{\"containWarrantyFee\":true,\"nearGearsCalFee\":false,\"nearGearsRate\":[35.99],\"rechargeType\":\"PRINCIPAL_INTEREST_RECHARGE\",\"repayDayRelationToGuest\":\"ADVANCE_ONE_DAY\"},\"repaymentDarkPeriod\":{\"darkPeriod\":false},\"reportAD\":false,\"sparkingStrategy\":{\"sparkingStrategyKey\":\"PF-20210609103202198\"},\"specialProductFlow\":\"[\\\"noRequest\\\"]\",\"strategy\":{\"yiDunStrategyKey\":\"FUND_JDJR_RGBKQAES\"},\"supportCards\":true,\"supportExtendPeriod\":true,\"supportLoanAndPay\":false,\"supportPolling\":true}", LendRule.class);
        warrantyFee_05.setRate(BigDecimal.valueOf(5));

        warrantyFee_073 = JSONObject.parseObject("{\"assetRepayCardConfig\":false,\"bankCardType\":\"[\\\"debit\\\"]\",\"bankIcon\":\"1\",\"borrowingAmountLimit\":\"all\",\"bottom\":true,\"capitalLendTrial\":false,\"cooperationState\":\"online\",\"couponType\":\"INTEREST_DISCOUNT_COUPON,FIXED_RATE_COUPON,INTEREST\",\"creditQuotaTransmission\":{\"transmissionType\":\"CUSTOMER_LOAN_AMOUT\"},\"creditRules\":\"signle\",\"displayNameToGuest\":\"盛京银行\",\"effectiveBalanceMap\":{\"INTEREST_DISCOUNT_COUPON\":[\"WARRANTY_FEE\"],\"FIXED_RATE_COUPON\":[\"WARRANTY_FEE\"],\"INTEREST\":[\"WARRANTY_FEE\"]},\"financialProducts\":\"[\\\"BUSINESS_LOAN\\\",\\\"BALANCE_TRANSFER\\\",\\\"CASH\\\",\\\"HUGE_LOAN\\\",\\\"API_ASSET_SELF\\\"]\",\"fundDarkPeriod\":{\"darkEndTime\":\"09:00\",\"darkPeriod\":true,\"darkStartTime\":\"22:00\"},\"jointModeling\":false,\"lendingAging\":10,\"loanSuccessRate\":90.00,\"loanUseConfigs\":[],\"multiLendFundDarkPeriod\":[{\"darkPeriod\":false}],\"multiRepayFundDarkPeriod\":[{\"darkPeriod\":false}],\"overdueReportPBC\":false,\"periodAmountMapping\":[{\"maxAmt\":30000,\"minAmt\":500,\"period\":3},{\"maxAmt\":30000,\"minAmt\":500,\"period\":6},{\"maxAmt\":30000,\"minAmt\":500,\"period\":12}],\"progressiveUnit\":\"oneCent\",\"protocolPaymentConfig\":false,\"queryPbccrc\":false,\"rate\":7.30,\"recommendStage\":\"\",\"repayCouponEffectiveBalance\":[],\"repayCouponTypeList\":[],\"repayPlanConfig\":{\"containWarrantyFee\":true,\"nearGearsCalFee\":false,\"nearGearsRate\":[35.99],\"rechargeType\":\"PRINCIPAL_INTEREST_RECHARGE\",\"repayDayRelationToGuest\":\"ADVANCE_ONE_DAY\"},\"repaymentDarkPeriod\":{\"darkPeriod\":false},\"reportAD\":false,\"sparkingStrategy\":{\"sparkingStrategyKey\":\"PF-20210609103202198\"},\"specialProductFlow\":\"[\\\"noRequest\\\"]\",\"strategy\":{\"yiDunStrategyKey\":\"FUND_JDJR_RGBKQAES\"},\"supportCards\":true,\"supportExtendPeriod\":true,\"supportLoanAndPay\":false,\"supportPolling\":true}", LendRule.class);
        warrantyFee_073.setRate(BigDecimal.valueOf(7.3));

        lendConfigMap.put("01", LendConfig.builder().lendReq(1).lendResp(1).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        lendType = "01";
    }

//    {
//        "annualFeeRate":0.07,
//            "assetId":"XZTRUST_1",
//            "bank":"XZTRUST",
//            "businessType":"CASH",
//            "lendDate":1618477768118,
//            "principal":100000,
//            "productCd":"CASH",
//            "productGroupCd":"CASH_GROUP",
//            "productSubCd":"CASH_3",
//            "totalStage":3,
//            "uid":"2caf7405-0506-4b83-83be-1046deccc566"
//    }

    @Test
    public void loanTrialAll() {
        List<String> respMsg = Lists.newArrayList();
        Mockito.when(fundConfigsService.getLendRule(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<LendRule>) invocationOnMock -> warrantyFee_073);

        int principal = 50000;
        BigDecimal annualFeeRate = BigDecimal.valueOf(0.3599);

        List<Integer> totalStages = Lists.newArrayList(3,6,9,12,18,24);

        while (principal <= 200000) {
            for (Integer totalStage : totalStages) {
                String msg = checkOverLimitRate(principal, annualFeeRate, totalStage);
                if (StringUtil.isNotEmpty(msg)) {
                    respMsg.add(msg);
                }
            }
            principal += 100;
        }
        System.out.println(respMsg);
    }

    @Test
    public void loanTrial(){
        Mockito.when(fundConfigsService.getLendRule(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<LendRule>) invocationOnMock -> warrantyFee_073);
        int principal = 50000;
        BigDecimal annualFeeRate = BigDecimal.valueOf(0.3599);
        Integer totalStage = 3;
        System.out.println(checkOverLimitRate(principal, annualFeeRate, totalStage));
    }

    public String checkOverLimitRate(int principal, BigDecimal annualFeeRate, Integer totalStage) {
        LoanTrialReq loanTrialReq = LoanTrialReq.builder()
                .totalStage(totalStage)
                .principal(principal)
                .annualFeeRate(annualFeeRate)
                .lendDate(new Date())
                .businessType("CASH")
                .productGroupCd("CASH_GROUP")
                .productCd("CASH")
                .productSubCd("CASH_3")
                .bank("XZTRUST")
                .assetId("XZTRUST_1")
                .uid("12eqwdas")
                .build();

        LoanTrialResp loanTrialResp = loanTrialController.getLoanTrial(loanTrialReq);
        BigDecimal realRate = loanTrialResp.getRealAnnualFeeRate();

        try {
            Assert.assertFalse(String.format("超36,principal:%s,stage:%s,反算利率:%s,", principal, totalStage, realRate), FunctionTools.overUpperLimit(realRate));
        } catch (Throwable e) {
            return e.getMessage();
        }
        return null;
    }

    @Before
    public void setup() {
        Mockito.when(fundConfigsService.getAccountingProcess(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<AccountingProcess>) invocationOnMock ->
                        getAccountingProcess(invocationOnMock.getArgument(0), invocationOnMock.getArgument(1))
                );

        Mockito.when(productConfigService.mapProductGroupByCode(Mockito.anyString()))
                .thenAnswer((Answer<ProductGroup>) invocationOnMock ->
                        mapProductGroupByCode(invocationOnMock.getArgument(0))
                );

        Mockito.when(productConfigService.mapProductByCode(Mockito.anyString()))
                .thenAnswer((Answer<Product>) invocationOnMock ->
                        mapProductByCode(invocationOnMock.getArgument(0))
                );

        Mockito.when(productConfigService.mapProductSubByCode(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<ProductSub>) invocationOnMock ->
                        mapProductSubByCode(invocationOnMock.getArgument(0), invocationOnMock.getArgument(1))
                );
        Mockito.when(bankGateWayClient.queryStageOrderTrialInfo(Mockito.any(LoanTrialBo.class)))
                .thenAnswer((Answer<List<BankStagePlan>>) invocationOnMock ->
                        queryStageOrderTrialInfo((LoanTrialBo) invocationOnMock.getArgument(0))
                );

    }

    private List<BankStagePlan> queryStageOrderTrialInfo(LoanTrialBo argument) {
        return loadTestObjArray(PATH, "fund_trial_resp.json", FundTrialResp.class).get(lendConfigMap.get(lendType).getFundTrial()).getStagePlanList();
    }

    private LendRule getLendRule(String bank, String assetId) {
        return loadTestObjArray(PATH + "/config", "lend_rule.json", LendRule.class).get(lendConfigMap.get(lendType).getLendRule());
    }

    private ProductSub mapProductSubByCode(Object argument, Object argument1) {
        return loadTestObjArray(PATH + "/config", "product_sub.json", ProductSub.class).get(lendConfigMap.get(lendType).getProductSub());
    }

    private Product mapProductByCode(Object argument) {
        return loadTestObjArray(PATH + "/config", "product.json", Product.class).get(lendConfigMap.get(lendType).getProduct());
    }

    private ProductGroup mapProductGroupByCode(Object argument) {
        return loadTestObjArray(PATH + "/config", "product_group.json", ProductGroup.class).get(lendConfigMap.get(lendType).getProductGroup());
    }

    private AccountingProcess getAccountingProcess(Object argument, Object argument1) {
        return loadTestObjArray(PATH + "/config", "accounting_process.json", AccountingProcess.class).get(lendConfigMap.get(lendType).getAccountingProcess());
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    private static class LendConfig {
        private Integer lendReq;
        private Integer lendResp;
        private Integer lendRule;
        private Integer accountingProcess;
        private Integer productSub;
        private Integer productGroup;
        private Integer product;
        private Integer fundTrial;
    }
}
