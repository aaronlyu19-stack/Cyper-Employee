package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.card.SetDefaultCardResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.CardOperationEnum;
import cn.caijiajia.channelcoreapi.constants.card.DefaultCardType;
import cn.caijiajia.channelcoreapi.constants.card.PaymentBindCardCode;
import cn.caijiajia.channelcoreapi.constants.card.SetDefaultCardStatus;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.BaseBindCardSubmitBO;
import cn.caijiajia.channelcoreapi.domain.card.BindDefaultDebitCardBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.repository.po.CardOperationRecord;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @author 黄士民
 * @date 2025/2/24 14:40
 */
@Service("apiSetDefaultCardService")
@Setter
public class SetDefaultCardService {

    @Autowired
    private CardService cardService;
    @Autowired
    private UserService userService;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private CheckBindCardService checkBindCardService;

    /**
     * 调用paymentengine进行设置默认卡
     *
     * @param defaultCardBO
     */
    public SetDefaultCardResp setDefaultCard(BindDefaultDebitCardBO defaultCardBO) {
        // 校验还呗uid
        String uid = userService.getUidOrThrow(defaultCardBO.getChannel(), defaultCardBO.getChannelCreditSerial(), defaultCardBO.getCuid());
        defaultCardBO.setUid(uid);

        // 校验绑卡记录是否存在，从新客户中心获取
        checkBindCardService.checkCustomerCardIsExist(defaultCardBO.getChannel(), uid, defaultCardBO.getBankCardNo());

        // 提交设置默认卡申请
        BaseBindCardSubmitBO bindCardDefaultSubmitBO = delegatorFactory.getPaymentEngineDelegator().bindDefaultCard(defaultCardBO);
        ValidateUtil.checkArgument(bindCardDefaultSubmitBO != null, ResponseEnum.SET_DEFAULT_CARD_ERROR);

        convertSetDefaultCardResult(defaultCardBO, bindCardDefaultSubmitBO);

        return BindCardMapping.INSTANCE.convertSetDefaultCardResp(defaultCardBO);
    }

    /**
     * 转换设置默认卡结果
     *
     * @param defaultCardBO
     * @param bindCardDefaultSubmitBO
     */
    private void convertSetDefaultCardResult(BindDefaultDebitCardBO defaultCardBO, BaseBindCardSubmitBO bindCardDefaultSubmitBO) {
        if (PaymentBindCardCode.paymentBindCardSuccess(bindCardDefaultSubmitBO.getHbCode())) {
            defaultCardBO.setChangeDefaultCardStatus(SetDefaultCardStatus.S);
            defaultCardBO.setCode(ResponseEnum.SUCCESS.getCode());
            defaultCardBO.setMsg(ResponseEnum.SUCCESS.getMsg());

            // 更新user_mapping默认卡
            cardService.updateUserMappingDefaultCard(defaultCardBO);

            // 保存卡操作记录表 card_operation_record
            saveSetDefaultCardOperationRecord(defaultCardBO);
        } else {
            defaultCardBO.setChangeDefaultCardStatus(SetDefaultCardStatus.F);
            defaultCardBO.setCode(ResponseEnum.BIND_CARD_RECORD_NOT_EXIST.getCode());
            defaultCardBO.setMsg(ResponseEnum.BIND_CARD_RECORD_NOT_EXIST.getMsg());
        }
    }

    /**
     * 保存设置默认卡操作记录
     *
     * @param defaultCardBO
     */
    public void saveSetDefaultCardOperationRecord(BindDefaultDebitCardBO defaultCardBO) {
        CardOperationRecord cardOperationRecord = new CardOperationRecord();
        cardOperationRecord.setBizSerial(defaultCardBO.getChangeDefaultCardSerial());
        cardOperationRecord.setChannel(defaultCardBO.getChannel());
        cardOperationRecord.setCuid(defaultCardBO.getCuid());
        cardOperationRecord.setUid(defaultCardBO.getUid());
        cardOperationRecord.setBankCardNo(defaultCardBO.getBankCardNo());
        cardOperationRecord.setOperationType(DefaultCardType.LEND.equals(defaultCardBO.getDefaultCardType()) ?
                CardOperationEnum.SET_LEND_DEFAULT : CardOperationEnum.SET_REPAY_DEFAULT);
        cardOperationRecord.setCode(ResponseEnum.getErrorResponseEnum(defaultCardBO.getCode()));
        cardOperationRecord.setMessage(defaultCardBO.getMsg());
        cardOperationRecord.setCreatedAt(LocalDateTime.now());
        cardOperationRecord.setUpdatedAt(LocalDateTime.now());
        cardService.saveCardOperationRecord(cardOperationRecord);
    }
}
