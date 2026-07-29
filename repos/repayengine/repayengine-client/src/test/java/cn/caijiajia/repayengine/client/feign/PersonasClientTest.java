package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;

/**
 * 单测
 *
 * @author: wuqingwu
 * @create: 2024/11/13 17:10
 */

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class PersonasClientTest {

    @InjectMocks
    private PersonasClient personasClient;
    @Mock
    private PersonasFeignClient personasFeignClient;
    @Mock
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Mock
    private GrayApiConfigs grayApiConfigs;


    @Test
    public void getCustomerInfoByUid(){

        Mockito.when(personasFeignClient.queryCustomerInfo(Mockito.any())).thenReturn(CustomerInfoRes.builder().build());

        //灰度外查询
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        personasClient.getCustomerInfoByUid("uid");

        //灰度内查询
        HashMap<Object, Object> map = Maps.newHashMap();
        map.put(CommonConst.PERSONAS, Lists.newArrayList("uid"));
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        Mockito.when(customerFeignClientProxy.queryCustomerInfo(Mockito.any())).thenReturn(CustomerInfoRes.builder().build());
        personasClient.getCustomerInfoByUid("uid");
    }

    @Test
    public void getUserApplyInfoByUid(){

        Mockito.when(personasFeignClient.getUserApplyInfo(Mockito.any())).thenReturn(Lists.newArrayList());

        //灰度外查询
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        personasClient.getUserApplyInfoByUid("uid");

        //灰度内查询
        HashMap<Object, Object> map = Maps.newHashMap();
        map.put(CommonConst.PERSONAS, Lists.newArrayList("uid"));
        Mockito.when(grayApiConfigs.getGrayCustomercenterUidConfigMap()).thenReturn(Maps.newHashMap());
        Mockito.when(customerFeignClientProxy.getUserApplyInfo(Mockito.any())).thenReturn(Lists.newArrayList());
        personasClient.getUserApplyInfoByUid("uid");
    }

}
