package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.card.SyncCardAgreementNoResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.*;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardConfirmSubmitBO;
import cn.caijiajia.channelcoreapi.domain.card.ContractBO;
import cn.caijiajia.channelcoreapi.domain.card.SyncCardAgreementBindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.SyncCardDataBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author 黄士民
 * @date 2025/2/24 14:32
 */
@Service("apiSyncCardAgreementNoService")
public class SyncCardAgreementNoService {

    @Autowired
    private CardService cardService;
    @Autowired
    private UserService userService;
    @Autowired
    private QueryCardService queryCardService;
    @Autowired
    private DelegatorFactory delegatorFactory;

    /**
     * 绑卡申请-同步协议号 幂等校验检查
     *
     * @param channel        渠道
     * @param cuid           渠道用户id
     * @param bindCardSerial 绑卡流水号
     * @return SyncCardAgreementNoResp
     */
    public SyncCardAgreementNoResp checkSyncCardAgreementNoIdempotent(String channel, String cuid, String bindCardSerial) {
        BindCardRecord bindCardRecord = queryCardService.findByChannelAndCuidAndBindCardSerial(channel, cuid, bindCardSerial);

        return (SyncCardAgreementNoResp) Optional.ofNullable(bindCardRecord).map(card -> new SyncCardAgreementNoResp()
                        .setChannelBindCardSerial(bindCardSerial)
                        .setBindStatus(bindCardRecord.getBindCardStatus())
                        .setMsg(bindCardRecord.getMessage())
                        .setCode(Optional.ofNullable(bindCardRecord.getCode()).map(ResponseEnum::getCode).orElse(ResponseEnum.SUCCESS.getCode())))
                .orElse(null);
    }


    /**
     * 同步绑卡合同号
     *
     * @param syncContractNoBindCardBO 同步绑卡合同号请求
     */
    public SyncCardAgreementBindCardBO syncCardAgreementNo(SyncCardAgreementBindCardBO syncContractNoBindCardBO) {
        syncContractNoBindCardBO.setBindCardScene(BindCardScene.BIND_CARD_AGREEMENT);
        // 获取uid
        String uid = userService.getUidOrThrow(syncContractNoBindCardBO.getChannel(), syncContractNoBindCardBO.getChannelCreditSerial(), syncContractNoBindCardBO.getCuid());
        syncContractNoBindCardBO.setUid(uid);
        // 同步绑卡协议
        BindCardConfirmSubmitBO bindCardConfirmSubmitBO = this.syncAgreementBindCard(syncContractNoBindCardBO);
        ValidateUtil.checkArgument(bindCardConfirmSubmitBO != null, ResponseEnum.SYNC_BIND_CARD_ERROR);
        // 保存绑卡记录
        saveNoCodeBindCardRecord(syncContractNoBindCardBO);
        // 转化绑卡结果
        if (PaymentBindCardCode.paymentBindCardSuccess(bindCardConfirmSubmitBO.getHbCode())) {
            syncContractNoBindCardBO.setBindStatus(BindCardStatus.S);
            syncContractNoBindCardBO.setSignStatus(SignStatus.S);
            syncContractNoBindCardBO.setBindResultCode(ResponseEnum.SUCCESS.getCode());
            syncContractNoBindCardBO.setMessage(bindCardConfirmSubmitBO.getMessage());
            syncContractNoBindCardBO.setCardId(bindCardConfirmSubmitBO.getCardId());
        } else {
            syncContractNoBindCardBO.setBindStatus(BindCardStatus.F);
            syncContractNoBindCardBO.setSignStatus(SignStatus.F);
            syncContractNoBindCardBO.setBindResultCode(ResponseEnum.SYNC_BIND_CARD_ERROR.getCode());
            syncContractNoBindCardBO.setBindResultMsg(ResponseEnum.SYNC_BIND_CARD_ERROR.getMsg());
        }
        return syncContractNoBindCardBO;
    }

    /**
     * 卡信息、协议号同步
     *
     * @param syncCardDataBO 参数对象
     * @return 卡id
     */
    public String syncCardData(SyncCardDataBO syncCardDataBO) {
        String cardId = delegatorFactory.getPaymentEngineDelegator().syncCardData(syncCardDataBO);
        ValidateUtil.checkArgument(StringUtils.isNotBlank(cardId), ResponseEnum.SYNC_BIND_CARD_ERROR);
        return cardId;
    }

    /**
     * 同步绑卡协议接口
     *
     * @param syncCardAgreementBindCardBO 同步协议业务对象
     * @return BindCardConfirmSubmitBO
     */
    private BindCardConfirmSubmitBO syncAgreementBindCard(SyncCardAgreementBindCardBO syncCardAgreementBindCardBO) {
        SyncCardDataBO syncCardDataBO = BindCardMapping.INSTANCE.convertSyncCardDataBO(syncCardAgreementBindCardBO);
        ContractBO contractBo = new ContractBO();
        contractBo.setContractNo(syncCardAgreementBindCardBO.getContractNo());
        contractBo.setMerchId(syncCardAgreementBindCardBO.getMerchId());
        contractBo.setShareFund(syncCardAgreementBindCardBO.getChannel());
        contractBo.setThirdPartyChannel(syncCardAgreementBindCardBO.getPayChannel());
        syncCardDataBO.setContractBoList(Lists.newArrayList(contractBo));
        // 静默绑卡
        String cardId = this.syncCardData(syncCardDataBO);
        return new BindCardConfirmSubmitBO()
                .setCardId(cardId)
                .setHbCode(PaymentBindCardCode.BIND_CARD_TRY_SUCCESS.getHbCode());
    }

    /**
     * 保存无码绑卡申请记录
     *
     * @param bindCardBO 绑卡对象
     */
    private void saveNoCodeBindCardRecord(SyncCardAgreementBindCardBO bindCardBO) {
        BindCardRecord noCodeBindCardRecord = new BindCardRecord();
        noCodeBindCardRecord.setRequestSerial(bindCardBO.getChannelBindCardSerial());
        noCodeBindCardRecord.setCuid(bindCardBO.getCuid());
        noCodeBindCardRecord.setChannel(bindCardBO.getChannel());
        noCodeBindCardRecord.setUid(bindCardBO.getUid());
        noCodeBindCardRecord.setIdNo(bindCardBO.getIdentificationNo());
        noCodeBindCardRecord.setMobile(bindCardBO.getMobile());
        noCodeBindCardRecord.setName(bindCardBO.getUserName());
        noCodeBindCardRecord.setBankCardNo(bindCardBO.getBankCardNo());
        noCodeBindCardRecord.setBindCardScene(bindCardBO.getBindCardScene());
        noCodeBindCardRecord.setBindCardStatus(bindCardBO.getBindStatus());
        noCodeBindCardRecord.setCode(ResponseEnum.getErrorResponseEnum(bindCardBO.getBindResultCode()));
        noCodeBindCardRecord.setMessage(bindCardBO.getBindResultMsg());
        noCodeBindCardRecord.setCardId(bindCardBO.getCardId());
        noCodeBindCardRecord.setSignStatus(bindCardBO.getSignStatus());
        noCodeBindCardRecord.setCardType(bindCardBO.getCardType());
        noCodeBindCardRecord.setSmsSender(SmsSender.PAYMENT);
        cardService.saveBindCardRecord(noCodeBindCardRecord);
    }
}
