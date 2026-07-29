package cn.caijiajia.channelcore.difference.fql.conver.lend;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.facade.Request;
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
 * @date 2023/2/9 15:44
 */
public class FqlLendTrialConvertTest {
    @InjectMocks
    private FqlLendTrialConvert convertor;

    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test() {
        Mockito.when(configsUtil.fetchChannelConfigV1(Mockito.anyString())).thenAnswer(invocationOnMock -> {

            ChannelConfig channelConfig = new ChannelConfig();
            LendConfig lendConfig = new LendConfig();
            lendConfig.setStageList(Lists.newArrayList(3, 6, 12));
            lendConfig.setLendProduct("1111");
            channelConfig.setLendConfig(lendConfig);

            ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
            channelBaseConfig.setProductId("11111");
            channelConfig.setChannelBaseConfig(channelBaseConfig);

            return channelConfig;
        });
        String lendTrialRequest="{\"amount\":10000.0,\"creditFlowId\":\"fql_openid_003\",\"openId\":\"fql_openid_003\",\"repayType\":90,\"method\":\"trade.query.preOrderDetail\"}";
        Request request = convertor.convertorToRequest(lendTrialRequest);
        System.out.println(JSON.toJSONString(request));

        Function.values();

    }
}