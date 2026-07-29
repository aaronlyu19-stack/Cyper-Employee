package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.common.BusinessTypeLimitConfig;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.defaults.impl.AssetAccountServiceImpl;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 17:52
 */
public class CreditApplyNotifyServiceImplTest {
    @Mock
    private AssetAccountServiceImpl assetAccountService;
    @Mock
    private CreditQueryServiceImpl creditQueryService;
    @Mock
    private CommonService commonService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private Configs configs;
    @Mock
    private RiskBizCoreDelegator riskBizCoreDelegator;
    @InjectMocks
    private CreditApplyNotifyServiceImpl creditApplyNotifyService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testNotify() {

        Mockito.when(assetAccountService.queryProductSub(Mockito.anyString()))
                .thenReturn(Lists.newArrayList());

        Mockito.when(riskBizCoreDelegator.riskAvailablePeriod(Mockito.anyString(),Mockito.anyString(),Mockito.anyString()))
                .thenReturn(Lists.newArrayList(3,6));

        JSONObject channelParam = new JSONObject();
        channelParam.put("productId","1111");
        channelParam.put("stageList", Lists.newArrayList(3,6));

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString()))
                .thenReturn(channelParam);

        List<BusinessTypeLimitConfig> businessTypeLimitConfigs = Lists.newArrayList();
        BusinessTypeLimitConfig businessTypeLimitConfig = new BusinessTypeLimitConfig();
        businessTypeLimitConfig.setBusinessType(BusinessTypeEnum.API_ASSET_TCKJ.name());
        businessTypeLimitConfig.setLastNodeBusinessType(BusinessTypeEnum.API_ASSET_TCKJ.name());
        List<BusinessTypeLimitConfig.LendLimitConfig> lendLimitConfigs = Lists.newArrayList();
        BusinessTypeLimitConfig.LendLimitConfig lendLimitConfig = new BusinessTypeLimitConfig.LendLimitConfig();
        lendLimitConfig.setMaxAmt(1000000);
        lendLimitConfig.setMinAmt(0);
        lendLimitConfig.setTerm(3);

        BusinessTypeLimitConfig.LendLimitConfig lendLimitConfig1 = new BusinessTypeLimitConfig.LendLimitConfig();
        lendLimitConfig1.setMaxAmt(2000000);
        lendLimitConfig1.setMinAmt(0);
        lendLimitConfig1.setTerm(6);

        lendLimitConfigs.add(lendLimitConfig);
        lendLimitConfigs.add(lendLimitConfig1);
        businessTypeLimitConfig.setLendLimitConfigs(lendLimitConfigs);
        businessTypeLimitConfigs.add(businessTypeLimitConfig);
        Mockito.when(configs.getBusinessTypeLimitConfigs())
                .thenReturn(businessTypeLimitConfigs);

        QueryCreditResponse queryCreditResponse = new QueryCreditResponse();
        queryCreditResponse.setExpiryTime(new Date());

        Mockito.when(creditQueryService.creditQuery(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(queryCreditResponse);

        String result = "ACCEPTED";
        String uid = "123";
        String lawid = "456";

        UserApiAccountOutBo userApiAccount = new UserApiAccountOutBo();
        userApiAccount.setAclAvailableLimit(10000);
        userApiAccount.setBusinessType(BusinessTypeEnum.API_ASSET_TCKJ.name());
        userApiAccount.setLastNodeBusinessType(BusinessTypeEnum.API_ASSET_TCKJ.name());


        UserApply userApply = new UserApply();
        userApply.setUpdatedAt(new Date());
        userApply.setUid(uid);
        userApply.setLawid(lawid);
        userApply.setChannel("TCKJ");

        UserApplyLog userApplylog = new UserApplyLog();
        userApplylog.setSerial(String.valueOf(111));

        creditApplyNotifyService.notify(result, userApiAccount, userApply, userApplylog);


    }
}