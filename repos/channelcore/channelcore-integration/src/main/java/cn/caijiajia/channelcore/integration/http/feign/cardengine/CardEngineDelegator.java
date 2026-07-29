package cn.caijiajia.channelcore.integration.http.feign.cardengine;

import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 调用Cardengine应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/30
 */
@Slf4j
@Component("channelCardengineDelegator")
public class CardEngineDelegator {

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;



}
