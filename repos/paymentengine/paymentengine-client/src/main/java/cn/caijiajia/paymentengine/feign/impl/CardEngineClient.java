package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.cardengine.common.req.BindDefaultDebitCardReq;
import cn.caijiajia.cardengine.common.resp.BindDefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/07 16:00
 */
@Component
@Slf4j
public class CardEngineClient {

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;


    /**
     * 根据资方设置默认储蓄卡
     * 不传资方信息则设置数禾默认卡
     * @param req
     */
    public BindDefaultDebitCardResp bindDefaultDebitCard(BindDefaultDebitCardReq req) {
        return signDebitCardFeignClient.bindDefaultDebitCard(req);
    }
}
