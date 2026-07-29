package cn.caijiajia.fundcore.feign.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardsWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "card", path = "/card")
public interface CardFeignClient {

    /**
     * 根据 uid 等参数获取卡片详情
     *
     * @param uid
     *
     * @param cardTypes
     * @return
     */
    @GetMapping(value = "/cards")
    CardsWrapper getCards(@RequestParam("uid") String uid, @RequestParam(value = "cardTypes",required = false) CardType[] cardTypes);

}
