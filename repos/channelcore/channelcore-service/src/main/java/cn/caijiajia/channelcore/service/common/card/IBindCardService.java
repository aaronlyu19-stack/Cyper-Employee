package cn.caijiajia.channelcore.service.common.card;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.Card;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.payment.common.resp.ValidationResultResp;

import java.util.Map;

/**
 * @author xun.wang
 * @description IBindCardService
 * @date 2020/6/3 4:17 下午
 */
public interface IBindCardService extends Card {
    /**
     * 开始绑卡流程
     * @param channel
     * @param facts
     * @param requstParam
     * @return
     */
    BizflowResp<BizContext> startBindCardBizFlow(String channel, Map<String,Object> facts, BizContext requstParam);
    /**
     * 验卡
     * @param cardInBo
     * @return
     */
    boolean verifyCard(BindCardInBo cardInBo);
    /**
     * 验卡
     * @param cardInBo
     * @return
     */
    ValidationResultResp verifyCardV2(BindCardInBo cardInBo);
    /**
     * 绑卡
     * @param cardInBo
     * @return
     */
    boolean bindCard(BindCardInBo cardInBo);
    /**
     * 绑卡
     * @param cardInBo
     * @return
     */
    boolean bindCardV2(BindCardInBo cardInBo);
    /**
     * 无uid绑卡
     * @param cardInBo 绑卡对象
     * @return boolean
     */
    boolean bindCardWithoutUid(BindCardInBo cardInBo);

    /**
     * 设置默认卡
     * @return
     */
    boolean setDefaultCard(String cuid,String channel,String cardNo);

    /**
     * 发送签约短信
     * @param bindCardInBo
     * @return
     */
    String sendCardSigningCode(BindCardInBo bindCardInBo);

    /**
     * 发送签约短信
     * @param bindCardInBo
     * @return
     */
    String sendCardSigningCodeV2(BindCardInBo bindCardInBo);

    /**
     * 无uid发送签约短信
     * @param bindCardInBo 绑卡对象
     * @return String
     */
    String sendCardSigningCodeWithoutUid(BindCardInBo bindCardInBo);

    /**
     * 轻资产发送签约短信
     * @param bindCardInBo
     * @return
     */
    String sendLightCardSigningCode(BindCardInBo bindCardInBo);

    /**
     * 卡签约
     * @param cardSigningInBo
     * @return
     */
    boolean cardSigning(CardSigningInBo cardSigningInBo);
    /**
     * 卡签约
     * @param cardSigningInBo
     * @return
     */
    boolean cardSigningV2(CardSigningInBo cardSigningInBo);
    /**
     * 无uid卡签约
     * @param cardSigningInBo 绑卡签约对象
     * @return boolean
     */
    boolean cardSigningWithoutUid(CardSigningInBo cardSigningInBo);
    /**
     * <strong>借款提交绑卡流程</strong>
     * </br> * 此接口幂等
     * </br> * 签约状态默认‘已签约’
     * @param cardInBo
     * @return
     */
    String idempCompelBindCard (BindCardInBo cardInBo) throws ServiceException;

    /**
     * 根据用户信息尝试绑定银行卡。
     * 此方法通过调用银行的无验证码绑定接口来绑定银行卡。它首先检查用户是否已经绑定了银行卡，
     * 如果已经绑定，则直接返回绑定信息。如果没有绑定，则构造必要的请求参数，
     * 调用银行接口进行绑定，并保存绑定结果。
     *
     * @param cardInBo 包含用户绑定银行卡所需信息的对象。
     * @return 绑定银行卡后返回的卡ID。
     */
    String idempCompelBindCardV2 (BindCardInBo cardInBo) throws ServiceException;

    /**
     * 设置默认卡
     * @return
     */
    void setDefaultAndSignStatus(BindCard bindCard, CardSigningInBo signingInBo);

    /**
     * 获取银行卡
     * 兼容上游绑卡未传时,通过bankCode映射
     * @param bankName
     * @param bankCode
     * @return
     */
    String getBankName(String bankName, String bankCode);

    /**
     * 检查卡是否已签约资金包任一支付通道
     *
     * @param uid     用户id
     * @param cardNo  银行卡号(首次绑卡时可能没有cardId,要用卡号)
     * @param bank    银行
     * @param assetId 资金包
     * @return 是否签约
     */
    boolean checkCardSignAnyContract(String uid, String cardNo, String bank, String assetId);

    /**
     * 更新无uid绑卡场景数据
     *
     * @param channel 渠道
     * @param uid     用户id
     * @param cuid    渠道用户id
     */
    void updateCardWithoutUid(String channel, String uid, String cuid);
}
