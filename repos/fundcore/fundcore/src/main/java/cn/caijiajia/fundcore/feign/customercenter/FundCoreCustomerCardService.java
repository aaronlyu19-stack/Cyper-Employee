package cn.caijiajia.fundcore.feign.customercenter;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.util.RemoteCallConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 获取新客户中心的客户卡信息
 *
 * @author 黄士民
 * @date 2024/11/12 14:05
 */
@Slf4j
@Service
public class FundCoreCustomerCardService {

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Autowired
    private FundCoreCustomerInfoService fundCoreCustomerInfoService;

    /**
     * 获取用户卡信息列表
     * @param uid 用户uid
     * @param functions 功能类型
     * @param cardTypes 卡类型
     * @param allStatus 是否查询所有状态
     * @param withPre 是否查询预激活卡
     * @return 用户卡信息列表
     */
    public List<CustomerCardInfoBo> getCardInfoList(String uid, Function[] functions, CardType[] cardTypes, Boolean allStatus, Boolean withPre) {
        CardsWrapper cardsWrapper = customerCardFeignClientProxy.getCards(uid, functions, cardTypes, allStatus, withPre);
        if (cardsWrapper != null && cardsWrapper.getCards() != null && !cardsWrapper.getCards().isEmpty()) {
            return cardsWrapper.getCards().stream().map(cardVo -> {
                CustomerCardInfoBo customerCardInfoBo = new CustomerCardInfoBo();
                BeanUtils.copyProperties(cardVo, customerCardInfoBo);
                return customerCardInfoBo;
            }).collect(Collectors.toList());
        }
        return null;
    }

    /**
     * 获取用户uid + 卡类型获取卡信息，只返回第一个即可
     *
     * @param uid 用户uid
     * @return 用户卡信息
     */
    public CustomerCardInfoBo getCardInfoFindOne(String uid) {
        CardType[] cardTypes = new cn.caijiajia.card.common.constant.CardType[]{CardType.DEBIT};
        CardsWrapper cardsWrapper = customerCardFeignClientProxy.getCards(uid, null, cardTypes, false, null);
        if (cardsWrapper != null && cardsWrapper.getCards() != null && !cardsWrapper.getCards().isEmpty()) {
            CardVo cardVo = cardsWrapper.getCards().get(0);
            CustomerCardInfoBo customerCardInfoBo = new CustomerCardInfoBo();
            BeanUtils.copyProperties(cardVo, customerCardInfoBo);
            return customerCardInfoBo;
        }
        return null;
    }

    /**
     * 根据卡号 + uid, 获取用户卡信息
     * @param uid uid
     * @param cardNo 卡号
     * @return 用户卡信息
     */
    public CustomerCardInfoBo getCardByCardNo(String uid, String cardNo) {
        if (StringUtils.isBlank(cardNo)) {
            log.info("卡号为空，跳过获取银行卡信息, uid={}", uid);
            return null;
        }
        Supplier<CardWrapper> cardByCardIdSupplier = () -> customerCardFeignClientProxy.getCardByCardNo(cardNo, uid, null, true);
        return RemoteCallConvertUtil.callAndCopyByBeanUtilsWithNested(
                new Object[]{uid, cardNo},
                "uid={}, cardNo={}",
                cardByCardIdSupplier,
                CardWrapper::getCard,
                CustomerCardInfoBo.class,
                "customercenter.getCardByCardNo获取银行卡信息异常"
        );
    }

    /**
     * 根据卡号 + uid，获取用户卡信息
     *
     * @param uid 用户uid
     * @param cardNo 卡号
     * @param withPre 是否查询预激活卡
     * @param withClosedUser 是否查询已关闭用户
     * @return 用户卡信息
     */
    public CustomerCardInfoBo getCardByCardNo(String uid, String cardNo, Boolean withPre, Boolean withClosedUser) {
        if (StringUtils.isBlank(cardNo)) {
            log.info("卡号为空，跳过获取银行卡信息, uid={}", uid);
            return null;
        }
        Supplier<CardWrapper> cardByCardIdSupplier = () -> customerCardFeignClientProxy.getCardByCardNo(cardNo, uid, withPre, withClosedUser);
        return RemoteCallConvertUtil.callAndCopyByBeanUtilsWithNested(
                new Object[]{uid, cardNo},
                "uid={}, cardNo={}",
                cardByCardIdSupplier,
                CardWrapper::getCard,
                CustomerCardInfoBo.class,
                "customercenter.getCardByCardNo获取银行卡信息异常"
        );
    }

    /**
     * 根据卡ID + uid，获取用户卡信息
     * @param uid uid
     * @param cardId 卡ID
     * @return 用户卡信息
     */
    public CustomerCardInfoBo getCardByCardId(String uid, String cardId) {
        Supplier<CardWrapper> cardByCardIdSupplier = () -> customerCardFeignClientProxy.getCardByCardId(uid, cardId);
        return RemoteCallConvertUtil.callAndCopyByBeanUtilsWithNested(
                new Object[]{uid, cardId},
                "uid={}, cardId={}",
                cardByCardIdSupplier,
                CardWrapper::getCard,
                CustomerCardInfoBo.class,
                "customercenter.getCardByCardId获取银行卡信息异常"
        );
    }

    /**
     * 获取用户手机号 优先获取卡绑定的手机号兜底使用客户中心的手机号 SPEL表达式在用
     * r_fundcore_r_xwyh_card_info 在用
     * @param uid uid
     * @return 用户手机号
     */
    public Map<String, String> getCreditMobile(String uid) {
        Map<String, String> creditMobile = new HashMap<>();
        CustomerCardInfoBo cardInfoFindOne = getCardInfoFindOne(uid);
        String mobile = null;
        if (cardInfoFindOne != null && StringUtils.isNotBlank(cardInfoFindOne.getMobile())) {
            mobile = cardInfoFindOne.getMobile();
        }
        CustomerMainDto customerMainDto = fundCoreCustomerInfoService.queryCustomerMainInfo(uid);
        if (customerMainDto != null) {
            mobile = customerMainDto.getLatestMobile();
        }
        creditMobile.put("creditMobile", mobile);
        creditMobile.put("mobile", mobile);
        return creditMobile;
    }
}
