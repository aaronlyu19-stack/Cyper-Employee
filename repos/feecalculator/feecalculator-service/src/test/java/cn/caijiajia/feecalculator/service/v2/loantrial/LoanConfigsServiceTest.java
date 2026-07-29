package cn.caijiajia.feecalculator.service.v2.loantrial;

import cn.caijiajia.feecalculator.common.bo.config.LoanConfigs;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.configs.ProductConfigService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.ProductService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.lendrule.RepayPlanConfig;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.param.def.OmnibusFeeDetails;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.*;
import cn.sunline.common.enums.Indicator;
import com.alibaba.fastjson.JSONObject;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;

public class LoanConfigsServiceTest {

    @InjectMocks
    private LoanConfigsService loanConfigsService;
    @Mock
    private ProductConfigService productConfigService;
    @Mock
    private ProductService productService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getLoanConfigs(){
        LoanTrialBo loanTrialBo = new LoanTrialBo();
        String productCd = "CASH";
        String productSubCd = "CASH";
        LendRule lendRule = new LendRule();
        lendRule.setRepayPlanConfig(RepayPlanConfig.builder().containWarrantyFee(true).build());
        lendRule.setRate(BigDecimal.valueOf(0.08));
        AccountingProcess accountingProcess = new AccountingProcess();
        // FIXME
        accountingProcess.setFundFeeConfig(AccountingProcess.FundFeeConfig.builder().fundFeeLimit(BigDecimal.valueOf(15.99)).build());

        Product product = new Product();
        product.setProductCd(productCd);
        product.setPenaltyRadix(BucketRadix.CTD_PRIN);

        loanTrialBo.setTotalStage(6);
        loanTrialBo.setLendRule(lendRule);
        loanTrialBo.setProductCd(productCd);
        loanTrialBo.setProductSubCd(productSubCd);
        loanTrialBo.setAccountingProcess(accountingProcess);
        loanTrialBo.setAnnualFeeRate(BigDecimal.valueOf(0.3599));

        loanTrialBo.setProduct(product);

        OmnibusFeeDetails zh = new OmnibusFeeDetails();
        zh.setRateCalculationStandard(RateCalculationStandard.APR);
        zh.setUpperLimitOfRate(UpperLimitOfRate.F);
        Mockito.when(productConfigService.retrieveOmnibusFeeDetails(productCd, productSubCd, OmnibusFeeType.ZH)).thenReturn(zh);
        OmnibusFeeDetails warranty = new OmnibusFeeDetails();
        warranty.setUpperLimitOfRate(UpperLimitOfRate.F);
        Mockito.when(productConfigService.retrieveOmnibusFeeDetails(productCd, productSubCd, OmnibusFeeType.GFD)).thenReturn(warranty);
        OmnibusFeeDetails settle = new OmnibusFeeDetails();
        settle.setRateCalculationStandard(RateCalculationStandard.APR);
        settle.setSettlementCalculationMethod(SettlementCalculationMethod.DAY);
        settle.setOverchargeRefund(Indicator.Y);
        settle.setCostBaffleLimit(CostBaffleLimit.F);
        Mockito.when(productConfigService.retrieveOmnibusFeeDetails(productCd, productSubCd, OmnibusFeeType.ADV)).thenReturn(settle);
        OmnibusFeeDetails interest = new OmnibusFeeDetails();
        interest.setCostBaffleLimit(CostBaffleLimit.F);
        Mockito.when(productConfigService.retrieveOmnibusFeeDetails(productCd, productSubCd, OmnibusFeeType.FX)).thenReturn(interest);

        List<OrderedItem<ComponentsEnum>> lists = Lists.newArrayList();
        Mockito.when(productService.getOrderedItem(Mockito.any())).thenReturn(lists);

        LoanConfigs loanConfigs = loanConfigsService.getLoanConfigs(loanTrialBo);

        System.out.println(JSONObject.toJSONString(loanConfigs));
    }

}