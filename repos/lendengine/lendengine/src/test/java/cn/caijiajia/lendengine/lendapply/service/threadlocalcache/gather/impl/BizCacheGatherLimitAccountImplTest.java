package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFieldAdapter;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.service.impl.availabelimit.AvailableLimitServiceImpl;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class BizCacheGatherLimitAccountImplTest {

    @InjectMocks
    private BizCacheGatherLimitAccountImpl bizCacheGatherLimitAccount;

    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;

    @Mock
    private AssetAccountClient assetAccountClient;

    @Mock
    private AvailableLimitServiceImpl availableLimitService;

    @Mock
    private LendPropertyValidator validator;

    @Mock
    private BizFieldAdapter bizFieldAdapter;
    private String uid = "e0902022-cfa0-45e6-963e-de39fd3376f9";
    //{"businessTypes":["CASH"],"requireMarketLimit":false,"uid":"1fa3f73d-a41a-4360-a7fd-ed22766d9ea2"}
    private String limitReturn = "[{\"accountExtendResp\":{},\"accountNo\":\"0112121783404\",\"accountStatus\":\"ACTIVE\",\"assetsType\":\"HEAVY\",\"availableLimit\":500000,\"businessType\":\"CASH\",\"businessTypeName\":\"现金分期-重\",\"channel\":\"HNB\",\"createdDate\":1608284753000,\"customerAvailableAcl\":500000,\"customerCreditAcl\":900000,\"frozen\":false,\"leafAccount\":true,\"lightAvailableAcl\":0,\"lightCreditAcl\":0,\"limit\":900000,\"limitType\":\"CYCLE\",\"parentBusinessType\":\"CASH_LV2\",\"riskAvailableAcl\":500000,\"riskCreditAcl\":900000,\"uid\":\"1fa3f73d-a41a-4360-a7fd-ed22766d9ea2\",\"usedLimit\":400000}]";
    private UserAccountGatherReq userAccountGatherReq;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        userAccountGatherReq = UserAccountGatherReq.builder()
                .uid(uid)
                .accountType(BusinessTypeEnum.CASH.name())
                .userAccType(UserAccTypeCode.HEAVY_ASSET)
                .productCd(BizTypeToProductCdConverter.calcProductCd(null, BizTypeCode.CASH, null, null, null))
                .lendSource(LendSourceCode.HB.name())
                .build();
        when(creditAccountFeignClient.listLimitsV1(any())).thenReturn(JSON.parseArray(limitReturn, GetLimitResp.class));
    }

    @Test
    public void testFetch() {
        UserLimitAccount limitAccount = bizCacheGatherLimitAccount.fetch(userAccountGatherReq);
        System.out.println(JSON.toJSONString(limitAccount));
        assert (limitAccount != null);
    }
}