package cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service;


import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.feignclient.CampaignLoanFeignClient;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.service.CustomerStrategyV4CacheOperationImpl;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Resp;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class CustomerStrategyV4ServiceTest {

    @InjectMocks
    private CustomerStrategyV4Service customerStrategyV4Service;

    @Mock
    private LoanCoreService loanCoreService;

    @Mock
    private CampaignLoanFeignClient planMatchFeignClient;

    @Mock
    private ConfigFunctions configFunctions;

    @Mock
    private CustomerStrategyV4CacheOperationImpl customerStrategyV4CacheOperation;

    private CustomerStrategyV4Req req;
    private final String planJson = "{\"code\":200,\"data\":{\"availableLimit\":500000,\"loanPlan\":[{\"cornerMark\":\"\",\"optionalPeriodList\":[],\"priority\":1,\"recommendedPeriodList\":[{\"cornerMark\":\"推荐\",\"loanAmountLimitMax\":500000,\"loanAmountLimitMin\":50000,\"pattern\":1,\"periodCode\":12,\"periodName\":\"十二期\",\"preferredMethod\":\"推荐\",\"priority\":1,\"recommendRemark\":\"借款期限越长，还款压力越小\"},{\"cornerMark\":\"\",\"loanAmountLimitMax\":500000,\"loanAmountLimitMin\":50000,\"pattern\":1,\"periodCode\":6,\"periodName\":\"六期\",\"preferredMethod\":\"推荐\",\"priority\":2,\"recommendRemark\":\"\"},{\"cornerMark\":\"\",\"loanAmountLimitMax\":500000,\"loanAmountLimitMin\":50000,\"pattern\":1,\"periodCode\":3,\"periodName\":\"三期\",\"preferredMethod\":\"推荐\",\"priority\":3,\"recommendRemark\":\"3期单笔最高可借26000\"}],\"remark\":\"提前还款正常计息,综合年化成本{nominalCost}\",\"repaymentMethodCode\":\"PLAN_REPAY\",\"repaymentMethodName\":\"分期还款\"}]},\"message\":\"SUCCESS\"}";

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        CommonResp resp = JSON.parseObject(planJson, CommonResp.class);
        req = new CustomerStrategyV4Req();
        req.setBizSerial("ace0da82-3a33-46bd-b81f-4c068caafbb6");
        req.setUid("1fa3f73d-a41a-4360-a7fd-ed22766d9ea2");
        req.setBizType(BizTypeCode.CASH);
        req.setAvailableLimitSupplier(500000);
        when(planMatchFeignClient.getUserLoanPlanV2(any(), any(), any(), any(), any())).thenReturn(resp);
    }

    @Test
    public void testFetchCustomerStrategyV2ForLendMatchV2() {
        LendRouteV4Config lendRouteV4Config = new LendRouteV4Config();
        lendRouteV4Config.defaultIfEmpty();
        CustomerStrategyV4Resp resp = customerStrategyV4Service.fetchCustomerStrategyV2ForLendMatchV2(req, lendRouteV4Config);
        System.out.println(JSON.toJSONString(resp));
        assert (resp != null);
    }
}