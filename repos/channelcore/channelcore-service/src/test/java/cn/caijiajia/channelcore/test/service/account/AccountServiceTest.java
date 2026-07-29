package cn.caijiajia.channelcore.test.service.account;

import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.account.FeeRateResp;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.pricing.common.req.UserPricingGetReq;
import cn.caijiajia.pricing.common.vo.StagePricingBo;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class AccountServiceTest extends PowerMockBaseTest {
@InjectMocks
private AccountServiceImpl accountServiceImpl;

    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;
    @Mock
    private LoanDelegator loanDelegator;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private AssetAccountClient assetAccountClient;
    @Mock
    private PricingFeignClient pricingFeignClient;


    @Before
    public void init(){

        GetLimitResp getLimitResp=GetLimitResp.builder()
                .channel("PPD")
                .businessType("API")
                .build();
        List<GetLimitResp> getLimitRespList = new ArrayList<>();
        getLimitRespList.add(getLimitResp);


        JSONObject jsonObject1=new JSONObject();
        jsonObject1.put("stage",1);

        JSONObject jsonObject2=new JSONObject();
        jsonObject2.put("stage",2);

        List<JSONObject> feeRateInfoList=new ArrayList<>();
        feeRateInfoList.add(jsonObject1);
        feeRateInfoList.add(jsonObject2);

        AccountQueryResp accountQueryResp=AccountQueryResp.builder()
                .businessType("API")
                .feeRateInfoList(feeRateInfoList)
                .build();

        List<AccountQueryResp> accountQueryRespList = new ArrayList<>();
        accountQueryRespList.add(accountQueryResp);

        try {
            when(creditAccountFeignClient,"listLimits",any(),any(),any()).thenReturn(getLimitRespList);
            when(creditAccountFeignClient,"listLimitsV1",any()).thenReturn(getLimitRespList);
            when(loanDelegator,"queryAccounts",any()).thenReturn(accountQueryRespList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void getAccounts() throws Exception {
    accountServiceImpl.getAccounts("",Lists.newArrayList());
    }
    @Test
    public void getAccount() throws Exception {
        JSONObject channelParam=new JSONObject();
        String accessType="MOBILE";
        channelParam.put("accessTypeList", Lists.newArrayList(accessType));
        when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);
    accountServiceImpl.getAccount("","");
    }


    @Test
    public void getAccount1() throws Exception {
        JSONObject channelParam=new JSONObject();
        String accessType="MOBILE";
        channelParam.put("accessTypeList", Lists.newArrayList(accessType));
        channelParam.put("lendProduct", "lendProduct");
        when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);


        when(assetAccountClient,"queryAssetAccount",any(),any()).thenReturn("API");


        //查询用户定价
        List<UserLevelPricingBo> pricing = new ArrayList<>();

        List<StagePricingBo> getStagePricingBoList=new ArrayList<>();
        StagePricingBo stagePricingBo1=StagePricingBo.builder()
                .feeType("annualFeeRate")
                .stageNo("1")
                .feeValue(1d)
                .build();

        StagePricingBo stagePricingBo2=StagePricingBo.builder()
                .feeType("annualFeeRate")
                .stageNo("1")
                .feeValue(1d)
                .build();
        getStagePricingBoList.add(stagePricingBo1);
        getStagePricingBoList.add(stagePricingBo2);

        UserLevelPricingBo userLevelPricingBo=UserLevelPricingBo.builder()
                .productCd("lendProduct")
                .stagePricingBoList(getStagePricingBoList)
                .build();
        pricing.add(userLevelPricingBo);

        when(pricingFeignClient,"queryUserLevelPricing",any()).thenReturn(pricing);

        accountServiceImpl.getAccount("","");
    }
}

