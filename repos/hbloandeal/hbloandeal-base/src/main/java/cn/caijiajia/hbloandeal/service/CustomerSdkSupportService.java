package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.req.CardIdsForm;
import cn.caijiajia.card.common.resp.*;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.delegator.CardFeignClient;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.common.resp.UserOccupationInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 提供了与客户相关的SDK支持服务
 *
 * @author gyk
 * @date 2024/11/18 3:37 PM
 */
@Slf4j
@Service
public class CustomerSdkSupportService {

    @Autowired
    private LendUpgradeConfigs configs;

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private cn.caijiajia.card.feignclient.CardFeignClient cardFeignClientOriginal;

    @Resource
    private CustomerCardFeignClientProxy cardProxy;

    @Resource
    private CustomerFeignClientProxy proxy;

    @Autowired
    private PersonasFeignClient personasFeignClient;

    /**
     * 根据用户ID获取用户实名信息
     * 该方法根据配置决定是直接通过cardFeignClient获取用户实名信息，还是通过proxy代理获取
     *
     * @param uid 用户ID，用于查询用户实名信息
     * @return UserRealInfo 用户实名信息对象，包含用户的实名认证数据
     */
    public UserRealInfo getUserRealInfo(String uid) {
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return cardFeignClient.getUserRealInfo(uid);
        }
        return proxy.getUserRealInfoByUid(uid);
    }

    /**
     * 根据卡片ID获取卡片信息
     * 该方法根据配置选择直接通过cardFeignClient获取卡片信息，还是通过cardProxy代理获取
     *
     * @param uid    用户ID，用于关联用户和卡片信息
     * @param cardId 卡片ID，用于查询特定卡片的信息
     * @return CardWrapper 包含卡片详细信息的对象
     */
    public CardWrapper getCard(String uid, String cardId) {
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return cardFeignClient.getCard(cardId);
        }
        return cardProxy.getCardByCardId(uid, cardId);
    }

    /**
     * 根据卡片号获取卡片信息
     * 该方法根据配置决定是直接通过cardFeignClient获取卡片信息，还是通过cardProxy代理获取
     *
     * @param uid    用户ID，用于关联用户和卡片信息
     * @param cardNo 卡片号，用于查询特定卡片的信息
     * @return CardWrapper 包含卡片详细信息的对象
     */
    public CardWrapper getCardByCardNo(String uid, String cardNo) {
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return cardFeignClient.getCardByCardNo(cardNo);
        }
        return cardProxy.getCardByCardNo(cardNo, uid, false, false);
    }

    /**
     * 获取用户卡片列表
     * 该方法根据配置选择直接通过cardFeignClient获取卡片列表，还是通过cardProxy代理获取
     * 同时，可以根据功能、卡片类型、状态等参数过滤卡片
     *
     * @param uid       用户ID，用于查询用户的卡片列表
     * @param functions 卡片功能数组，用于过滤卡片
     * @param cardTypes 卡片类型数组，用于过滤卡片
     * @param allStatus 是否获取所有状态的卡片
     * @param withPre   是否包括预发行的卡片
     * @return CardsWrapper 包含用户卡片列表的对象
     */
    public CardsWrapper getCards(String uid, Function[] functions, CardType[] cardTypes,
                                 Boolean allStatus, Boolean withPre) {
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return cardFeignClient.getCards(uid, functions, cardTypes, allStatus);
        }
        return cardProxy.getCards(uid, functions, cardTypes, allStatus, withPre);
    }

    /**
     * 根据卡片号、卡片类型和长度验证获取卡片Bin信息
     * 该方法根据配置决定是直接通过cardFeignClient获取卡片Bin信息，还是通过cardProxy代理获取
     *
     * @param cardNo         卡片号，用于查询卡片Bin信息
     * @param cardType       卡片类型，用于辅助查询卡片Bin信息
     * @param validateLength 是否验证卡片号长度
     * @return CardBinVo 包含卡片Bin信息的对象
     */
    public CardBinVo getCardBin(String cardNo, CardType cardType, Boolean validateLength) {
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return cardFeignClient.getCardBin(cardNo, cardType, validateLength);
        }
        return cardProxy.getCardBin(cardNo, cardType, validateLength);
    }

    /**
     * 获取用户的卡片摘要信息
     * 该方法根据配置选择直接通过cardFeignClient获取卡片摘要信息，还是通过cardProxy代理获取
     *
     * @param uid 用户ID，用于查询用户的卡片摘要信息
     * @return CardBriefsResp 包含用户卡片摘要信息的对象
     */
    public CardBriefsResp getCardBriefs(String uid) {
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return cardFeignClient.getCardBriefs(uid);
        }
        return cardProxy.getCardBriefs(uid);
    }

    /**
     * 根据卡片ID列表获取卡片信息
     * 该方法根据配置决定是直接通过cardFeignClientOriginal获取卡片信息，还是通过cardProxy代理获取
     *
     * @param uid         用户ID，用于关联用户和卡片信息
     * @param cardIdsForm 包含卡片ID列表的表单对象，用于查询多个卡片的信息
     * @return CardsWrapper 包含所查询卡片信息的对象
     */
    public CardsWrapper getCardsByCardIds(String uid, CardIdsForm cardIdsForm) {
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return cardFeignClientOriginal.getCardsByCardIds(cardIdsForm);
        }
        return cardProxy.getCardByCardIds(uid, cardIdsForm.getCardIds());
    }

    /**
     * 根据用户ID获取用户职业信息
     *
     * @param uid 用户ID
     * @return 用户职业信息响应对象
     */
    public UserOccupationInfoResp getUserOccupation(String uid) {
        // 根据配置决定使用正式环境还是灰度环境的接口
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return personasFeignClient.getUserOccupationInfo(uid);
        }
        return proxy.getUserOccupationInfo(uid);
    }

    /**
     * 查询客户信息
     *
     * @param req 客户信息请求对象，包含查询所需参数
     * @return 客户信息响应对象
     */
    public CustomerInfoRes queryCustomerInfo(CustomerInfoReq req) {
        // 根据配置决定使用正式环境还是灰度环境的接口
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return personasFeignClient.queryCustomerInfo(req);
        }
        return proxy.queryCustomerInfo(req);
    }

    /**
     * 获取用户的申请信息
     *
     * @param req 用户申请信息请求对象，包含查询所需参数
     * @return 用户申请信息列表
     */
    public List<UserApplyInfoResp> getUserApplyInfo(UserApplyInfoReq req) {
        // 根据配置决定使用正式环境还是灰度环境的接口
        if (0 == configs.getCcLdSdkGrayConfig()) {
            return personasFeignClient.getUserApplyInfo(req);
        }
        return proxy.getUserApplyInfo(req);
    }
}
