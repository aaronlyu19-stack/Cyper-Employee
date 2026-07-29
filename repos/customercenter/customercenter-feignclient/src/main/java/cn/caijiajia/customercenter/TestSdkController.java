package cn.caijiajia.customercenter;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.*;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import io.swagger.annotations.Api;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 测试Sdk,上线删除
 *
 * @author 黄昊
 * @date 2024/10/15 9:49 AM
 */
@RestController
@Api(tags = "测试Sdk,上线删除")
public class TestSdkController {

    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @GetMapping(value = "/testGetCardBin")
    public CardBinVo testGetCardBin(String cardNo, CardType cardType, Boolean validateLength) {
        return customerCardFeignClientProxy.getCardBin(cardNo, cardType, validateLength);
    }

    @GetMapping(value = "/testGetCardByCardId")
    public CardWrapper getCardByCardId(String uid, String cardId) {
        return customerCardFeignClientProxy.getCardByCardId(uid, cardId);
    }

    @GetMapping(value = "/testGetCardByCardIds")
    public CardsWrapper getCardByCardIds(String uid, String cardId) {
        List<String> cardIds = Arrays.asList(cardId.split(","));
        return customerCardFeignClientProxy.getCardByCardIds(uid, cardIds);
    }

    @GetMapping(value = "/testGetCardByCardNo")
    public CardWrapper getCardByCardNo(String cardNo, String uid, boolean withPre, boolean withClosedUser) {
        return customerCardFeignClientProxy.getCardByCardNo(cardNo, uid, withPre, withClosedUser);
    }

    @GetMapping(value = "/testGetCards")
    public CardsWrapper getCards(String uid, String function, String cardType, Boolean allStatus, Boolean withPre) {
        Function[] functionList = null;
        CardType[] cardTypeList = null;
        if (StringUtils.isNotBlank(function)) {
            functionList = Arrays.stream(function.split(",")).map(Function::valueOf).toArray(Function[]::new);
        }
        if (StringUtils.isNotBlank(cardType)) {
            cardTypeList = Arrays.stream(cardType.split(",")).map(CardType::valueOf).toArray(CardType[]::new);
        }
        return customerCardFeignClientProxy.getCards(uid, functionList, cardTypeList, allStatus, withPre);
    }

    @GetMapping(value = "/testGetCardBriefs")
    public CardBriefsResp getCardBriefs(String uid) {
        return customerCardFeignClientProxy.getCardBriefs(uid);
    }

    @GetMapping(value = "/testGetCardBriefsV2")
    public CardBriefsResp getCardBriefsV2(String uid, Boolean onlyPre) {
        return customerCardFeignClientProxy.getCardBriefsV2(uid, onlyPre);
    }

    @GetMapping(value = "/testGetCardBinds")
    public CardBriefsResp getCardBinds(String uid) {
        return customerCardFeignClientProxy.getCardBinds(uid);
    }

    @GetMapping(value = "/testGetCardBindsV2")
    public CardBriefsResp getCardBindsV2(String uid) {
        return customerCardFeignClientProxy.getCardBindsV2(uid);
    }

    @GetMapping(value = "/testGetBindOrUnbindInfo")
    public List<CardBindRecordResp> getBindOrUnbindInfo(String uid) {
        return customerCardFeignClientProxy.getBindOrUnbindInfo(uid);
    }

    @GetMapping(value = "/testGetAllCardByUid")
    public AllCardResp getAllCardByUid(String uid) {
        return customerCardFeignClientProxy.getAllCardByUid(uid);
    }

    @GetMapping(value = "/testCardBinPaged")
    public List<CardBinVo> getCardBinPaged(int page, int pageSize) {
        return customerCardFeignClientProxy.getCardBinPaged(page, pageSize);
    }
}
