package cn.caijiajia.channelcore.test.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.account.FeeRateResp;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:27
*/
@Ignore
public class CreditQueryServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private CreditQueryServiceImpl creditQueryServiceImpl;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private IAccountService iAccountService;
    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void init(){
        AccountsResp accountResp =new AccountsResp();
        accountResp.setAvailableLimit(123);
        accountResp.setLimit(321);
        List<FeeRateResp> feeRateInfoList=new ArrayList<>();
        FeeRateResp feeRateResp=new FeeRateResp();
        feeRateResp.setStage(1);
        feeRateInfoList.add(feeRateResp);
        accountResp.setFeeRateInfoList(feeRateInfoList);


        JSONObject channelParam=new JSONObject();
        String accessType="MOBILE";
        channelParam.put("accessTypeList", Lists.newArrayList(accessType));
        channelParam.put("stageList","[1,2,3]");

        try {
            when(iAccountService,"getAccount",any(),any()).thenReturn(accountResp);

            when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Test
    public void creditQuery() throws Exception {
        HttpReqContextLocal.creation();
        when(userApplyWrapMapper,"getUserApply",any(),any()).thenReturn(new UserApply());
        creditQueryServiceImpl.creditQuery("","");
    }
    @Test
    public void getUserApply() throws Exception {
    creditQueryServiceImpl.getUserApply("","");
    }
    @Test
    public void getUserApplyPass() throws Exception {
    creditQueryServiceImpl.getUserApplyPass("","");
    }

    @Test
    public void creditQuery1() throws Exception {
        HttpReqContextLocal.creation();
        when(userApplyWrapMapper,"getUserApply",any(),any()).thenReturn(new UserApply());
        creditQueryServiceImpl.creditQuery("","","");
    }
}

