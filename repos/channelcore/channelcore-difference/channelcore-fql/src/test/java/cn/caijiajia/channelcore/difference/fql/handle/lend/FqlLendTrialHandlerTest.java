package cn.caijiajia.channelcore.difference.fql.handle.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendTrialHandlerService;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendTrialResponse;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/4/4 17:14
 */
public class FqlLendTrialHandlerTest {

    @InjectMocks
    private FqlLendTrialHandler handler;
    @Mock
    private LendTrialHandlerService lendTrialHandlerService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private RiskBizCoreDelegator riskBizCoreDelegator;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);

        LendConfig lendConfig = new LendConfig();
        lendConfig.setStageList(Lists.newArrayList(3,6,12));
        channelConfig.setLendConfig(lendConfig);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);

    }

    @Test
    public void verifyParameter() {

    }

    @Test
    public void handle() {

        Mockito.when(lendTrialHandlerService.handle(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"actualAmount\":1000000,\"assetBank\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankAreas\":[\"福建省/厦门市\",\"福建省/福州市\",\"福建市/泉州市\",\"福建其他城市\",\"以上都不是\"],\"rateDesc\":\"您的核批月利率为1.23%，每月等额本息还款。\",\"remark\":\"本金10000.0元，利息110.2元\",\"repayAmount\":1036872,\"repayPlans\":[{\"amount\":345624,\"dueTime\":1683043200000,\"fee\":5500,\"periodNo\":1,\"principal\":331507,\"warrantyFee\":8617},{\"amount\":345624,\"dueTime\":1685721600000,\"fee\":3677,\"periodNo\":2,\"principal\":333330,\"warrantyFee\":8617},{\"amount\":345624,\"dueTime\":1688313600000,\"fee\":1843,\"periodNo\":3,\"principal\":335163,\"warrantyFee\":8618}],\"requestNo\":\"487321251de2485e9796e65ab04eff58\",\"result\":\"S\",\"userId\":\"fql_openid_003\"}";
                    return JSON.parseObject(result, LendTrialResponse.class);
                }).thenAnswer(invocationOnMock -> {
                    String result = "{\"actualAmount\":1000000,\"assetBank\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankAreas\":[\"福建省/厦门市\",\"福建省/福州市\",\"福建市/泉州市\",\"福建其他城市\",\"以上都不是\"],\"rateDesc\":\"您的核批月利率为1.18%，每月等额本息还款。\",\"remark\":\"本金10000.0元，利息225.78元\",\"repayAmount\":1071125,\"repayPlans\":[{\"amount\":178521,\"dueTime\":1683043200000,\"fee\":6417,\"periodNo\":1,\"principal\":164013,\"warrantyFee\":8091},{\"amount\":178521,\"dueTime\":1685721600000,\"fee\":5364,\"periodNo\":2,\"principal\":165066,\"warrantyFee\":8091},{\"amount\":178521,\"dueTime\":1688313600000,\"fee\":4305,\"periodNo\":3,\"principal\":166125,\"warrantyFee\":8091},{\"amount\":178521,\"dueTime\":1690992000000,\"fee\":3239,\"periodNo\":4,\"principal\":167191,\"warrantyFee\":8091},{\"amount\":178521,\"dueTime\":1693670400000,\"fee\":2166,\"periodNo\":5,\"principal\":168264,\"warrantyFee\":8091},{\"amount\":178520,\"dueTime\":1696262400000,\"fee\":1087,\"periodNo\":6,\"principal\":169341,\"warrantyFee\":8092}],\"requestNo\":\"487321251de2485e9796e65ab04eff58\",\"result\":\"S\",\"userId\":\"fql_openid_003\"}";
                    return JSON.parseObject(result, LendTrialResponse.class);
                }).thenAnswer(invocationOnMock -> {
                    String result = "{\"actualAmount\":1000000,\"assetBank\":\"HTBANK\",\"bank\":\"HTBANK\",\"bankAreas\":[\"福建省/厦门市\",\"福建省/福州市\",\"福建市/泉州市\",\"福建其他城市\",\"以上都不是\"],\"rateDesc\":\"您的核批月利率为1.71%，每月等额本息还款。\",\"remark\":\"本金10000.0元，利息483.04元\",\"repayAmount\":1205485,\"repayPlans\":[{\"amount\":100457,\"dueTime\":1683043200000,\"fee\":7333,\"periodNo\":1,\"principal\":80026,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1685721600000,\"fee\":6746,\"periodNo\":2,\"principal\":80613,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1688313600000,\"fee\":6155,\"periodNo\":3,\"principal\":81204,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1690992000000,\"fee\":5560,\"periodNo\":4,\"principal\":81799,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1693670400000,\"fee\":4960,\"periodNo\":5,\"principal\":82399,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1696262400000,\"fee\":4356,\"periodNo\":6,\"principal\":83003,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1698940800000,\"fee\":3747,\"periodNo\":7,\"principal\":83612,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1701532800000,\"fee\":3134,\"periodNo\":8,\"principal\":84225,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1704211200000,\"fee\":2516,\"periodNo\":9,\"principal\":84843,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1706889600000,\"fee\":1894,\"periodNo\":10,\"principal\":85465,\"warrantyFee\":13098},{\"amount\":100457,\"dueTime\":1709395200000,\"fee\":1267,\"periodNo\":11,\"principal\":86092,\"warrantyFee\":13098},{\"amount\":100458,\"dueTime\":1712073600000,\"fee\":636,\"periodNo\":12,\"principal\":86719,\"warrantyFee\":13103}],\"requestNo\":\"487321251de2485e9796e65ab04eff58\",\"result\":\"S\",\"userId\":\"fql_openid_003\"}";
                    return JSON.parseObject(result, LendTrialResponse.class);
                });

        Mockito.when(riskBizCoreDelegator.riskAvailablePeriod(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> Lists.newArrayList(3, 6, 12));

        Mockito.when(userApplyWrapMapper.getUserApplyPassByCuidNoStatus(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"FQL\",\"createdAt\":1680580671000,\"creditLimit\":10000000,\"cuid\":\"fql_openid_003\",\"firstBusType\":\"API_ASSET\",\"id\":39697,\"lawid\":\"d98d64c5-4dd5-49ae-990a-312948c11852\",\"lightLimit\":0,\"serial\":\"fql_openid_003\",\"status\":\"ACCEPTED\",\"uid\":\"34504b58-2b6d-49d9-afbd-f9c88d7758c5\",\"updatedAt\":1680594006000}";
                    return JSON.parseObject(result, UserApply.class);
                });

        Mockito.when(configsUtil.filterRiskPeriodChannels(Mockito.anyString())).thenAnswer(invocationOnMock -> true);

        Mockito.when(configsUtil.fetchChannelConfigV1(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            ChannelConfig channelConfig = new ChannelConfig();
            LendConfig lendConfig = new LendConfig();
            lendConfig.setStageList(Lists.newArrayList(3, 6, 12));
            channelConfig.setLendConfig(lendConfig);
            return channelConfig;
        });

        String request = "{\"amount\":1000000,\"productId\":\"fqlchannel\",\"requestNo\":\"9e9996a6305c4cbda14cfa21e8c643c8\",\"stage\":3,\"termUnit\":2,\"userId\":\"fql_openid_003\"}";
        FqlLendTrialResponse fqlLendTrialResponse = handler.handle(JSON.parseObject(request, LendTrialRequest.class));
        System.out.println(JSON.toJSONString(fqlLendTrialResponse));
    }
}