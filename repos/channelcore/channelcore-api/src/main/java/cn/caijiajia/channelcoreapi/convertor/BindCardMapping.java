package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.api.handler.bean.card.UnBindCardResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.*;
import cn.caijiajia.channelcoreapi.domain.card.*;
import cn.caijiajia.channelcoreapi.domain.payment.PaymentContractBO;
import cn.caijiajia.channelcoreapi.processor.bindcard.BindCardContext;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.resp.ChannelContractInfoResp;
import cn.caijiajia.paymentengine.common.request.*;
import cn.caijiajia.paymentengine.common.response.*;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import cn.caijiajia.paymentengine.common.vo.CardTransVo;
import cn.caijiajia.paymentengine.common.vo.SignCardVo;
import cn.caijiajia.vcode.common.req.SendVCodeReq;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 绑卡参数对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {CardTypeEnum.class},
        uses = CommonMapping.class)
public interface BindCardMapping {

    BindCardMapping INSTANCE = Mappers.getMapper(BindCardMapping.class);

    /**
     * 绑定银行卡请求对象转换
     *
     * @param bindCardReq 绑卡请求
     * @return BindCardContext
     */
    @Mappings({
            @Mapping(target = "bindCardBO", source = "bindCardReq")
    })
    BindCardContext convertBindCardContext(BindCardReq bindCardReq);

    BindCardConfirmBO convertConfirmBindCardBO(BindCardConfirmReq bindCardConfirmReq);

    /**
     * 绑卡响应对象转换
     *
     * @param bindCardBO 绑卡对象
     * @return BindCardResp
     */
    BindCardResp convertBindCardResp(BindCardBO bindCardBO);

    /**
     * 重发验证码响应对象转换
     *
     * @param bindCardBO 绑卡对象
     * @return ReSendVerifyCodeResp
     */
    ReSendVerifyCodeResp convertReSendVerifyCodeResp(BindCardBO bindCardBO);

    /**
     * 绑卡请求对象转换-paymentengine
     *
     * @param bindCardBO 绑卡对象
     * @return TryBindCardReq
     */
    @Mappings({
            @Mapping(target = "bizSerial", source = "channelBindCardSerial"),
            @Mapping(target = "bankMobile", source = "mobile"),
            @Mapping(target = "transType", constant = "BIND_CARD"),
            @Mapping(target = "subTransType", constant = "AGREEMENT"),
            @Mapping(target = "verifyType", constant = "SMS_TEXT"),
            @Mapping(target = "requestSource", constant = "channelcore"),
            @Mapping(target = "cardChannel", source = "channel"),
            @Mapping(target = "busiType", source = "businessType"),
            @Mapping(target = "cardNo", source = "bankCardNo"),
            @Mapping(target = "certificateNo", source = "identificationNo"),
            @Mapping(target = "certificateType", constant = "ID_CARD"),
            @Mapping(target = "sceneCode", constant = "LEND"),
    })
    TryBindCardReq convertTryBindCardReq(BindCardBO bindCardBO);

    SendVCodeReq convertSendVCodeReq(BindCardApplyBO bindCardApplyBO);

    /**
     * 绑卡响应对象转换-paymentengine
     *
     * @param tryBindCardResp 绑卡响应对象
     * @return BindCardSubmitBO
     */
    BindCardSubmitBO convertBindCardSubmitBO(TryBindCardResp tryBindCardResp);

    /**
     * 确认绑卡请求对象转换-正常绑卡
     *
     * @param bindCardConfirmBO 绑卡确认对象
     * @return ConfirmBindCardReq
     */
    @Mappings({
            @Mapping(target = "verifyValue", source = "verifyCode"),
            @Mapping(target = "verifySerial", source = "channelBindCardSerial"),
    })
    ConfirmBindCardReq convertConfirmBindCardReq(BindCardConfirmBO bindCardConfirmBO);

    BindCardConfirmResp convertConfirmBindCardResp(BindCardConfirmBO bindCardConfirmBO);

    /**
     * 确认绑卡响应对象转换-正常绑卡
     *
     * @param confirmBindCardResp 确认绑卡响应对象
     * @return BindCardConfirmSubmitBO
     */
    BindCardConfirmSubmitBO convertConfirmBindCardSubmitBO(ConfirmBindCardResp confirmBindCardResp);

    /**
     * 确认绑卡请求对象转换-无码绑卡
     *
     * @param bindCardConfirmBO 绑卡确认对象
     * @return ConfirmNoCodeBindCardReq
     */
    @Mappings({
            @Mapping(target = "bizSerial", source = "transSerial")
    })
    ConfirmNoCodeBindCardReq convertConfirmNoCodeBindCardReq(BindCardConfirmBO bindCardConfirmBO);

    /**
     * 确认绑卡响应对象转换-无码绑卡
     *
     * @param confirmNoCodeBindCardResp 无码绑卡响应对象
     * @return BindCardConfirmSubmitBO
     */
    BindCardConfirmSubmitBO convertConfirmBindCardSubmitBO(ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp);

    BindDefaultCardReq convertBindDefaultCardReq(BindDefaultDebitCardBO bindDefaultDebitCardBO);

    BaseBindCardSubmitBO convertBaseBindCardSubmitBO(BaseResp baseResp);

    List<CardBO> convertCardInfo(List<CardInfoVo> cardInfoList);

    /**
     * 转换银行卡对象
     *
     * @param cardVo 银行卡对象
     * @return CardBO
     */
    @Mapping(target = "bankCode", source = "baofuBankCode")
    CardBO convertCardInfo(CardVo cardVo);

    /**
     * 转换银行卡对象
     *
     * @param cardBO 银行卡对象
     * @return BindCardInfoBO
     */
    @Mappings({
            @Mapping(target = "identificationNo", source = "certificateNo"),
            @Mapping(target = "bankNo", source = "bankCode"),
            @Mapping(target = "userName", source = "name")
    })
    BindCardInfoBO convertQueryBindCard(CardBO cardBO);

    /**
     * 转换支持银行对象
     *
     * @param bankInfoQueryResp 支持银行对象
     * @return SupportBankBO
     */
    @Mapping(target = "bankNo", source = "bankShortCode")
    SupportBankBO convertSupportCardBO(BankInfoQueryResp bankInfoQueryResp);

    /**
     * 转换同步卡数据对象
     *
     * @param syncContractNoBindCardBO 同步卡数据对象
     * @return SyncCardDataBO
     */
    @Mapping(target = "bizSerial", source = "channelBindCardSerial")
    @Mapping(target = "cardNo", source = "bankCardNo")
    SyncCardDataBO convertSyncCardDataBO(SyncCardAgreementBindCardBO syncContractNoBindCardBO);

    SyncCardAgreementNoResp convertSyncCardContractNoResp(SyncCardAgreementBindCardBO bindCardBO);

    BindDefaultDebitCardBO convertBindDefaultDebitCardBO(SetDefaultCardReq setDefaultCardReq);

    UnBindCardReq convertUnBindCardReq(UnBindCardBO unBindCardBO);

    UnBindCardBO convertUnBindCardBO(ChannelUnBindCardReq unBindCardReq);

    UnBindCardResp convertUnbIndCardResp(UnBindCardBO unBindCardBO);

    SyncCardAgreementBindCardBO convertSyncContractNoBindCardBO(SyncCardAgreementNoReq syncCardContractNoReq);


    CardContractChannelBO convertCardContractChannelBO(ContractChannelResp contractChannelResp);

    /**
     * 转换绑卡交易对象
     *
     * @param cardTransVo 绑卡交易记录对象
     * @return BindCardTransBO
     */
    @Mapping(target = "channel", source = "systemNo")
    BindCardTransBO convertBindCardTransBO(CardTransVo cardTransVo);

    /**
     * 转换绑卡交易对象
     *
     * @param cardTransList 绑卡交易记录对象
     * @return List<BindCardTransBO>
     */
    List<BindCardTransBO> convertBindCardTransBOList(List<CardTransVo> cardTransList);

    SetDefaultCardResp convertSetDefaultCardResp(BindDefaultDebitCardBO defaultCardBO);

    @Mapping(target = "bankMobile", source = "mobile")
    @Mapping(target = "cardChannel", source = "channel")
    @Mapping(target = "certificateNo", source = "identificationNo")
    @Mapping(target = "cardType", expression = "java(syncCardDataBO.getCardType() != null ? CardTypeEnum.valueOf(syncCardDataBO.getCardType().name()) : CardTypeEnum.DEBIT)")
    NoCodeBindCardReq convertNoCodeBindCardReq(SyncCardDataBO syncCardDataBO);

    /**
     * 转换校验绑卡对象
     *
     * @param checkBindCardReq 校验绑卡对象
     * @return CheckBindCardBO
     */
    @Mapping(target = "lendSerial", source = "lendSerial")
    CheckBindCardBO convertCheckBindCardBO(CheckBindCardReq checkBindCardReq);

    /**
     * 转换绑卡交易查询对象
     *
     * @param queryBindCardTransBO 绑卡交易查询对象
     * @return CardTransReq
     */
    @Mapping(target = "cardChannel", source = "channel")
    @Mapping(target = "cardNo", source = "bankCardNo")
    CardTransReq convertCardTransReq(QueryBindCardTransBO queryBindCardTransBO);

    /**
     * 转换签约支付通道对象
     *
     * @param contractInfo 签约支付通道
     * @return PaymentContractBO
     */
    PaymentContractBO convertPaymentContractBO(ChannelContractInfoResp.ContractInfo contractInfo);

    /**
     * 转换签约支付通道对象
     *
     * @param contractInfoList 签约支付通道
     * @return PaymentContractBO
     */
    List<PaymentContractBO> convertPaymentContractBO(List<ChannelContractInfoResp.ContractInfo> contractInfoList);

    /**
     * 转换绑卡校验对象返回体
     * @param bindCardResp 绑卡返回体
     * @return CheckAndBindCardResp
     */
    CheckAndBindCardResp convertCheckAndBindCardResp(BindCardResp bindCardResp);

    /**
     * 绑定银行卡请求对象转换
     * @param checkBindCardBO 绑卡校验对象
     * @return BindCardReq
     */
    BindCardReq convertBindCardReq(CheckBindCardBO checkBindCardBO);
    /**
     * 转换协议签约对象
     *
     * @param bindCardBO 绑卡业务对象
     * @return 协议签约对象
     */
    @Mapping(target = "bizSerial", source = "channelBindCardSerial")
    @Mapping(target = "cardNo", source = "bankCardNo")
    @Mapping(target = "certificateType", constant = "ID_CARD")
    @Mapping(target = "certificateNo", source = "identificationNo")
    @Mapping(target = "bankMobile", source = "mobile")
    @Mapping(target = "sceneCode", constant = "LEND")
    @Mapping(target = "cardChannel", source = "channel")
    @Mapping(target = "busiType", source = "businessType")
    @Mapping(target = "requestSource", constant = "channelcore")
    TrySignContractReq convertToTrySignContractReq(BindCardBO bindCardBO);

    /**
     * 转换绑卡申请返回
     *
     * @param trySignContractResp 协议签约响应
     * @return 绑卡申请返回
     */
    BindCardSubmitBO convertToBindCardSubmitBO(TrySignContractResp trySignContractResp);

    /**
     * 转换绑卡验证返回
     *
     * @param confirmSignContractResp 协议签约响应
     * @return 绑卡验证返回
     */
    BindCardConfirmSubmitBO convertToBindCardConfirmSubmitBO(ComfirmSignContractResp confirmSignContractResp);

    /**
     * 转换更新协议签约绑卡请求
     *
     * @param refreshSignCardBO 更新协议签约绑卡请求
     * @return RefreshSignCardReq
     */
    RefreshSignCardReq convertToRefreshSignCardReq(RefreshSignCardBO refreshSignCardBO);


    /**
     * 转换更新协议签约响应
     *
     * @param refreshSignCardResp 更新协议签约响应
     * @return RefreshSignCardResultBO
     */
    @Mapping(target = "signCardBOList", source = "signCardVoList")
    RefreshSignCardResultBO convertToRefreshSignCardResultBO(RefreshSignCardResp refreshSignCardResp);

    /**
     * 转换签约卡信息
     *
     * @param signCardVo 签约卡信息
     * @return 更新协议签约响应业务对象，签约卡信息
     */
    RefreshSignCardResultBO.SignCardBO convertToSignCardBO(SignCardVo signCardVo);
}
