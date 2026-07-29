package cn.caijiajia.repayfront.client.delegate;

import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/10/31 17:24
 */
@Service
public class CardEngineFeignClient {

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    public DefaultDebitCardResp getDefaultDebitCard(Map<String,Object> params){
        Map<String,String> map = Maps.newHashMap();
        params.forEach((k,v) -> {
            map.put(k, String.valueOf(v));
        });
        return signDebitCardFeignClient.fetchDefaultDebitCard(map);
    }
}
