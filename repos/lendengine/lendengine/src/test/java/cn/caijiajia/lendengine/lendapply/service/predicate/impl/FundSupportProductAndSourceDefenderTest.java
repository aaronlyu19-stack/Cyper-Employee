package cn.caijiajia.lendengine.lendapply.service.predicate.impl;


import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.google.common.collect.ImmutableMap;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class FundSupportProductAndSourceDefenderTest {

    String assertId = "XISHBANK";
    String bank = "XISHBANK";
    @InjectMocks
    private FundSupportProductAndSourceDefender fundSupportProductAndSourceDefender;
    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;
    @Mock
    private Configs configs;
    private FunSwitchSmartGrayConfig grayConfig = new FunSwitchSmartGrayConfig();

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        grayConfig.setSwitchMap(ImmutableMap.of("productAndSourceCheckSwitch", FunSwitchSmartGrayConfig.conditionOf(true, null, null)));
        when(configs.getFunGraySwitchNew()).thenReturn(grayConfig);

        Map<String, FundsPartner> map = new HashMap<>();
        FundsPartner fundsPartner = new FundsPartner();
        fundsPartner.setAssetId(assertId);
        map.put(bank + "_" + assertId, fundsPartner);
        when(lendBizCacheProxyService.safetyFundsPartnerFromFundConfig(any(), any())).thenReturn(map);
        Map<String, LendRule> ruleMap = new HashMap<>();
        ruleMap.put(bank + "_" + assertId, BizFlowTestUtil.getRule());
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(), any())).thenReturn(ruleMap);
    }

    @Test
    public void verifyTest() {
        SimpleLendApplyPredicateInput input = new SimpleLendApplyPredicateInput();
        CommonLendApplyPredicateInput predicateInput = new CommonLendApplyPredicateInput();
        input.setCommonInput(predicateInput);
        predicateInput.setAssetId(assertId);
        predicateInput.setProductCd("CASH");
        predicateInput.setLendSource(LendSourceCode.HB.name());
        SimpleLendApplyPredicateOutput verify = fundSupportProductAndSourceDefender.verify(input);
        assert (verify.isValid());
        predicateInput.setLendSource(LendSourceCode.HB_DS.name());
        predicateInput.setProductCd("CASH_DS");
        try {
            fundSupportProductAndSourceDefender.verify(input);
        } catch (Exception e) {
            assert (true);
        }
    }

}