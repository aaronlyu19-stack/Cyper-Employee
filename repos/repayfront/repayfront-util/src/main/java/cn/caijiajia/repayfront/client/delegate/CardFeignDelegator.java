package cn.caijiajia.repayfront.client.delegate;

import cn.caijiajia.card.common.resp.CardWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;


@FeignClient(value = "card",path = "/card")
public interface CardFeignDelegator {

    @GetMapping(value = "/cards/{cardId}")
    CardWrapper getCardByCardId(@PathVariable("cardId") String cardId);

    @GetMapping(value = "/card")
    CardWrapper getCardByCardNo(@RequestParam("cardNo") String cardNo);

}
