package cn.caijiajia.channelcore.integration.http.feign.card;

import cn.caijiajia.card.common.resp.CardWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "card", path = "/card")
public interface CardDelegator {

    /**
     * 根据 cardNo 获取已绑卡片详情
     *
     * @param cardNo
     * @return
     */
    @RequestMapping(value = "/card", method = RequestMethod.GET)
    CardWrapper getCardByCardNo(@RequestParam("cardNo") String cardNo, @RequestParam(value = "uid", required = false) String uid, @RequestParam(value = "withPre", required = false) Boolean withPre);

    /**
     * 根据 cardId 获取已绑卡片详情
     *
     * @param cardId
     * @return
     */
    @RequestMapping(value = "/cards/{cardId}", method = RequestMethod.GET)
    CardWrapper getCard(@PathVariable("cardId") String cardId);
}
