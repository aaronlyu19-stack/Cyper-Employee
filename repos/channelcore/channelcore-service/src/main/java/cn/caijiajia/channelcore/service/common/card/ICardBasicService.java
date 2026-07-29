package cn.caijiajia.channelcore.service.common.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.service.Card;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInfoBo;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;

import java.util.List;

public interface ICardBasicService extends Card {

    BindCard queryByCuidAndChannelAndCardNo(String cuid, String channel, String bankCardNo);

    BindCard queryByCuidAndChannelAndSerial(String cuid, String channel, String serial);

    BindCard queryByCuidAndChannelAndCardNoAndAssetBank(String cuid, String channel, String bankCardNo, String assetBank);

    CardWrapper getCardByCardNo(String channel,String cardNo);

    CardWrapper getCardByCardId(String channel,String cardId);

    /**
     * 查询用户卡列表
     *
     * @param cuid
     * @param channel
     * @param bankCardType
     * @return
     */
    List<BindCard> getUserCards(String cuid, String channel, String bankCardType, CardSignStatusEnum signStatus);

    /**
     * 根据用户ID获取用户绑定的银行卡信息
     *
     * @param uid 用户ID，唯一标识用户
     * @param channel 渠道，表示用户绑定银行卡的渠道信息
     * @param bankCardType 银行卡类型，用于筛选特定类型的银行卡
     * @param signStatus 卡签名状态枚举，用于筛选银行卡的签名状态
     * @return 返回符合条件的用户绑定银行卡信息列表
     */
    List<BindCard> getUserCardsByUid(String uid, String channel, String bankCardType, CardSignStatusEnum signStatus);

    List<BindCard> getUserCards(String cuid, String channel, String bankCardType);

    void dealBindCardResultFromBizFlow(ProcessContext<BizContext> processContext, BizContext bizContext);

    BindCard queryByCuidAndChannelAndAssetBankAndSignStatus(String cuid, String channel, String assetBank, String signStatus);

    BindCard queryByCuidAndChannelAndSignStatus(String cuid, String channel, String signStatus);

    BindCard queryByCuidAndChannelAndCardId(String cuid, String channel, String cardId);

    /**
     * 查询用户卡列表
     *
     * @param uid
     * @return
     */
    QueryCardResponse getUserCards(String uid);

    void updateCardId(Long id, String cardId);

    /**
     * 更新 用户姓名
     *
     * @param id   主键id
     * @param name 姓名
     */
    void updateNameById(Long id, String name);

    /**
     * 根据CUID、渠道、卡ID、资产银行和签约状态查询绑定卡信息。
     *
     * 本方法通过调用bindCardWrapMapper的相应方法，查询特定条件下的绑定卡信息。
     * 这些条件包括CUID（用户标识）、渠道、卡ID、资产银行和签约状态，以此来精确定位到特定的绑定卡。
     *
     * @param cuid 用户标识，用于查询绑定卡的用户身份。
     * @param channel 渠道标识，用于区分不同的业务渠道。
     * @param cardId 卡的唯一标识，用于查询特定的卡信息。
     * @param assetBank 资产银行标识，用于指定卡所关联的资产银行。
     * @param signStatus 签约状态，用于查询签约或未签约的卡信息。
     * @return 返回符合条件的绑定卡信息，如果不存在，则返回null。
     */
    BindCard queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(String cuid, String channel,String cardId, String assetBank, String signStatus);

    /**
     * 更新卡状态为解绑并添加日志
     * @param serial 解绑卡流水号
     * @param channel 渠道
     * @param cuid 渠道uid
     * @param cardNo 卡号
     */
    void updateCardStatusAndSaveLog(String serial,String channel,String cuid,String cardNo);

    /**
     * 验证卡Bin是否支持
     * @param verifyCardBinSupportBo 验证卡Bin是否支持
     * @return VerifyCardBinSupportBo
     */
    BindCardInfoBo verifySupportBankInfo(BindCardInfoBo verifyCardBinSupportBo);
}
