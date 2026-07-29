package cn.caijiajia.channelcore.integration.http.feign.paymentengine;

import cn.caijiajia.paymentengine.common.request.UnBindCardReq;
import cn.caijiajia.paymentengine.common.response.UnBindCardResp;
import cn.caijiajia.paymentengine.feignclient.UnBindCardFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 解绑卡
 */
@Service
public class UnBindCardFeignDelegator {

    @Autowired
    private UnBindCardFeignClient unBindCardFeignClient;

    /**
     * 解绑卡
     * @param req req
     * @return UnBindCardResp
     */
    public UnBindCardResp unbindCard(UnBindCardReq req){
        return unBindCardFeignClient.unBindCard(req);
    }
}
