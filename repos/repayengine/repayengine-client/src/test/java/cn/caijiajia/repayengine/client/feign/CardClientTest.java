package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;

/**
 * 单测
 *
 * @author: wuqingwu
 * @create: 2024/11/12 16:48
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CardClientTest {

    @InjectMocks
    private CardClient cardClient;
    @Mock
    private CardFeignClient cardFeignClient;
    @Mock
    private CardUserFeignClient cardUserFeignClient;
    @Mock
    private GrayApiConfigs grayApiConfigs;
    @Mock
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Mock
    private CustomerFeignClientProxy customerFeignClientProxy;

    /**
     * 根据卡id查询
     */
    @Test
    public void getCardByCardId(){
        Mockito.when(cardFeignClient.getCard(Mockito.anyString())).thenReturn(CardWrapper.builder().build());

        //灰度外查询
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        cardClient.getCardByCardId("uid","cardId");

        //灰度内查询
        HashMap<Object, Object> map = Maps.newHashMap();
        map.put(CommonConst.CARD, Lists.newArrayList("uid"));
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        Mockito.when(customerCardFeignClientProxy.getCardByCardId(Mockito.anyString(),Mockito.anyString())).thenReturn(CardWrapper.builder().build());
        CardWrapper cardByCardId = cardClient.getCardByCardId("uid", "cardId");
        Assert.assertNotNull(cardByCardId);

    }

    /**
     * 获取用户实名信息
     */
    @Test
    public void getUserRealInfo(){
        Mockito.when(cardUserFeignClient.getUserInfoByUid(Mockito.anyString())).thenReturn(UserRealInfo.builder().build());

        //灰度外查询
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        cardClient.getUserRealInfo("uid");

        //灰度内查询
        HashMap<Object, Object> map = Maps.newHashMap();
        map.put(CommonConst.CARD, Lists.newArrayList("uid"));
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        Mockito.when(customerFeignClientProxy.getUserRealInfoByUid(Mockito.anyString())).thenReturn(UserRealInfo.builder().build());
        cardClient.getUserRealInfo("uid");

    }


    /**
     * 根据卡号查询
     */
    @Test
    public void getCardByCardNo(){
        Mockito.when(cardFeignClient.getCardByCardNo(Mockito.anyString(),Mockito.anyString(),Mockito.any())).thenReturn(CardWrapper.builder().build());

        //灰度外查询
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        cardClient.getCardByCardNo("uid","cardNo");

        //灰度内查询
        HashMap<Object, Object> map = Maps.newHashMap();
        map.put(CommonConst.CARD, Lists.newArrayList("uid"));
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        Mockito.when(customerCardFeignClientProxy.getCardByCardNo(Mockito.anyString(),Mockito.anyString(),Mockito.anyBoolean(),Mockito.anyBoolean())).thenReturn(CardWrapper.builder().build());
        cardClient.getCardByCardNo("uid","cardNo");

    }

}
