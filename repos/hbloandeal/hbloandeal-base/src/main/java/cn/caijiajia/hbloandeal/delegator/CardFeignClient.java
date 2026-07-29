package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.req.CardForm;
import cn.caijiajia.card.common.req.CardInfoForm;
import cn.caijiajia.card.common.req.PreBindCardForm;
import cn.caijiajia.card.common.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "card", path = "/card")
public interface CardFeignClient {

    /**
     * 获取用户实名信息
     *
     * @param uid
     * @return
     */
    @GetMapping("/users/{uid}")
    UserRealInfo getUserInfoByUid(@PathVariable("uid") String uid);

    /**
     * 根据 cardNo 获取已绑卡片详情
     *
     * @param cardNo
     * @return
     */
    @GetMapping("/card")
    CardWrapper getCardByCardNo(@RequestParam("cardNo") String cardNo);

    /**
     * 根据 cardId 获取已绑卡片详情
     *
     * @param cardId
     * @return
     */
    @GetMapping("/cards/{cardId}")
    CardWrapper getCard(@PathVariable("cardId") String cardId);

    /**
     * 获取用户所有关联的卡，包括未实名时绑的卡
     *
     * @param uid
     * @return
     */
    @GetMapping("/cardbriefs/{uid}")
    CardBriefsResp getCardBriefs(@PathVariable("uid") String uid);

    /**
     * 获取 CardBin
     *
     * @param cardNo
     * @param cardType
     * @param validateLength
     * @return
     */
    @GetMapping("/cardbin")
    CardBinVo getCardBin(@RequestParam("cardNo") String cardNo, @RequestParam("cardType") CardType cardType, @RequestParam(value = "validateLength", required = false) Boolean validateLength);

    /**
     * 根据 uid 等参数获取卡片详情
     *
     * @param uid
     * @param functions
     * @param cardTypes
     * @param allStatus
     * @return
     */
    @GetMapping("/cards")
    CardsWrapper getCards(@RequestParam("uid") String uid, @RequestParam(value = "functions", required = false) Function[] functions, @RequestParam(value = "cardTypes", required = false) CardType[] cardTypes, @RequestParam(value = "allStatus", required = false) Boolean allStatus);

    @GetMapping("/users/{uid}")
    UserRealInfo getUserRealInfo(@PathVariable("uid") String uid);

    @GetMapping("/cards/{cardId}")
    CardWrapper getCardByCardId(@PathVariable("cardId") String cardId);

    /**
     * todo 测试需注意请求是否有问题
     * @param cardId
     * @param cardInfoForm
     */
    @PutMapping("/cards/{cardId}")
    void putCard(@PathVariable("cardId") String cardId, CardInfoForm cardInfoForm);

    /**
     * todo 测试需注意请求是否有问题
     * @param cardForm
     * @return
     */
    @PutMapping("/prebindcards")
    PutCardResp preBindCard(@RequestBody PreBindCardForm cardForm);

    @PutMapping("/cards")
    PutCardResp bindCard(@RequestBody CardForm cardForm);
}
