package cn.caijiajia.payment.service.common.card;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.client.feign.CardDelegator;
import cn.caijiajia.payment.client.feign.paygw.ICardBinGateWayClient;
import cn.caijiajia.payment.client.wrapper.card.CardBinWrapper;
import cn.caijiajia.payment.client.wrapper.card.CardInfo;
import cn.caijiajia.payment.client.wrapper.paygw.CardBinGateWayReq;
import cn.caijiajia.payment.client.wrapper.paygw.CardBinGateWayResp;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinV2Bo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.validation.ValidationService;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.sequence.client.SequenceClient;
import cn.caijiajia.tradecommon.tradeutil.ObjectCheckUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.modelmapper.ModelMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author gogogo
 */
@Service
@Slf4j
public class BankInfoService {

    @Autowired
    private ValidationService validationService;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private ICardBinGateWayClient cardBinGateWayClient;

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    /**
     * 卡bin查询埋点key
     */
    private static final String CARD_QUERY_BIN_METRIC_KEY = "plg_query_card_bin";

    /**
     * 卡bin查询埋点内容的字段key：卡维度
     */
    private static final String CARD_NO_KEY = "cardNo";
    private static final String CARD_TYPE_KEY = "cardType";
    private static final String CARD_BIN_KEY = "cardBin";
    private static final String CARD_NO_LENGTH_KEY = "cardNoLength";
    private static final String BANK_NAME_KEY = "bankName";
    private static final String BANK_SHORTNAME_KEY = "bankShortName";
    private static final String BANK_ABBR_KEY = "bankAbbr";
    private static final String BANK_CODE_KEY = "bankCode";
    /**
     * 卡bin查询埋点内容的字段key：交易维度
     */
    private static final String UID_KEY = "uid";
    private static final String ORDER_DATE_KEY = "orderDate";
    private static final String THIRD_PARTY_MERCH_SERIAL_KEY = "thirdPartyMerchSerial";
    private static final String RESP_CODE_KEY = "respCode";
    private static final String RESP_MSG_KEY = "respMsg";

    private static final String PAYCHANNEL_KEY = "payChannel";

    private static final String QUERY_CARDBIN_FROM_CHINAPAY_ERROR = "通过银联查询卡bin时发生错误,cardType:{},cardNo:{}";

    private static final String SEQ_NUM_DATE_KEY = "date";
    private static final String SEQ_NUM_VALUE_KEY = "value";
    private static final String BASIC_ISO_DATE_FORMAT = "yyyyMMdd";
    private static final String DECIMAL_NUMBER_FILL_FORMAT = "%016d";

    /**
     * @param cardNo         卡号或卡号前n位，n >= 10
     * @param cardType       信用卡或借记卡
     * @param validateLength 是否校验卡片长度
     * @return
     */
    public CardBinBo getCardInfo(String cardNo, CardTypeEnum cardType, boolean validateLength, boolean validateSuperNet) {
        CardBinBo selectCardBin = getCardBinFromChinaPay(cardNo, cardType, validateLength);
        if (validateSuperNet) {
            validationService.validateSuperNetCardBin(cardNo, cardType);
        }
        if (selectCardBin != null) {
            return selectCardBin;
        }
        throw new CjjClientException(ErrorResponseConstants.CARD_NO_INVALID_CODE,
                cardType.equals(CardTypeEnum.CREDIT) ? ErrorResponseConstants.CARD_NO_INVALID_MESSAGE : ErrorResponseConstants.DEBIT_CARD_NO_INVALID_MESSAGE);
    }

    public String queryBankName(String cardNo, String type) {
        CardBinBo cardBin = getCardBinFromChinaPay(cardNo, CardTypeEnum.valueOf(type), false);
        if (StringUtils.isNoneBlank(cardNo) && cardBin != null) {
            return cardBin.getBankName();
        }
        return null;
    }

    public CardInfo queryCardInfo(String uid, String bankCardNo) {
        CardInfo cardInfo = cardDelegator.getCardInfo(bankCardNo, uid);

        if (!Objects.isNull(cardInfo)
                && !StringUtils.isBlank(cardInfo.getMobile())) {
            return cardInfo;
        }


        Optional<PaymentTransInfo> validationLog = paymentTransRepository.getValidationLog(uid, bankCardNo, null, TransResultStatus.SUCCESS);

        if (!validationLog.isPresent()) {
            return null;
        }
        cardInfo = new CardInfo();
        cardInfo.setMobile(validationLog.get().getMobile());
        return cardInfo;
    }

    /**
     * 查卡bin的核心方法
     *
     * @param cardNo
     * @param cardType
     * @param validateLength
     * @return
     */
    public CardBinBo getCardBinFromChinaPay(String cardNo, CardTypeEnum cardType, Boolean validateLength) {
        if (BooleanUtils.isTrue(paymentConfigs.getQueryCardBinPriorFromChinaPay())) {
            CardBinBo cardBinBo = CardBinBo.convert(getCardBinFromChinaPay(cardNo,
                    cardType.name()));
            // 外部渠道查卡bin未查到时，兜底查卡系统的卡bin
            if (cardBinBo == null) {
                cardBinBo = CardBinWrapper.convert(cardDelegator.getCardBin(cardNo, cardType.name(),
                        validateLength));
            }
            ObjectCheckUtils.requireNotNull(cardBinBo, ErrorRspCodeEnum.ERR_CARDBIN_INVALID);
            return cardBinBo;
        }
        CardBinBo cardBinBo = CardBinWrapper.convert(cardDelegator.getCardBin(cardNo, cardType.name(),
                validateLength));
        if (cardBinBo == null) {
            // card 没有返回 cardbin 信息
            cardBinBo = CardBinBo.convert(getCardBinFromChinaPay(cardNo,
                    cardType.name()));
        } else {
            // card 返回的 cardBin 非空，从外部渠道填充 card 缺少的card_bin信息
            fullParamCardBinBoPayChannel2Card(cardBinBo, cardNo, cardType);
        }
        ObjectCheckUtils.requireNotNull(cardBinBo, ErrorRspCodeEnum.ERR_CARDBIN_INVALID);
        return cardBinBo;
    }

    /**
     * 通过银联查询卡bin信息
     *
     * @param cardNo
     * @return
     */
    public CardBinV2Bo getCardBinFromChinaPay(String cardNo, String cardType) {
        if (BooleanUtils.isNotTrue(paymentConfigs.getQueryCardBinFromChinaPay())) {
            return null;
        }
        String merchId = payConfigCommonGather.merchantIdInitialize(BizCodeEnum.CCREPAY.name(), PayChannelEnum.CHINAPAY_PAY,
                BizTypeEnum.QUERY_CARD_BIN)
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_MERCHANT_ID_NOT_FOUND, "bizCode:" + BizCodeEnum.CCREPAY.name() + ", bizType:" + BizTypeEnum.QUERY_CARD_BIN));
        CardBinGateWayReq.ThirdChannelForm thirdChannelForm =
                CardBinGateWayReq.ThirdChannelForm.builder()
                        .cardNo(cardNo)
                        .merchId(merchId)
                        .orderDate(new Date())
                        .thirdPartyMerchSerial(getBatchSeqNum(PaymentConstants.CHINAPAY_MERCH_SERIAL_SEQ_KEY)).build();
        CardBinGateWayReq cardBinGateWayRequest =
                CardBinGateWayReq.builder()
                        .thirdPartyChannel(ThirdPartyChannel.CHINAPAY)
                        .bizTypeEnumV2(BizTypeEnumV2.QUERY_CARD_BIN)
                        .thirdChannelForm(thirdChannelForm).build();
        CardBinGateWayResp gateWayResp = null;
        try {
            gateWayResp = cardBinGateWayClient.queryCardBin(cardBinGateWayRequest);
        } catch (Throwable e) {
            log.warn(QUERY_CARDBIN_FROM_CHINAPAY_ERROR,cardType,cardNo,e);
        }

        logCardBin(thirdChannelForm, gateWayResp, ThirdPartyChannel.CHINAPAY);

        if (gateWayResp != null && StringUtils.isNotBlank(gateWayResp.getCardBin()) && (StringUtils.isBlank(cardType) || cardType.equals(gateWayResp.getCardType()))) {
            return modelMapper.map(gateWayResp, CardBinV2Bo.class);
        }
        return null;
    }

    /**
     * 使用序列号组件按日切序列方式生成的序列号
     *
     * @param serialKey
     * @return
     */
    private String getBatchSeqNum(String serialKey) {
        JSONObject seqNumJsonObject = new JSONObject(
                sequenceClient.getBatchSeqNum(serialKey));
        Date date = seqNumJsonObject.getDate(SEQ_NUM_DATE_KEY);
        Long value = seqNumJsonObject.getLong(SEQ_NUM_VALUE_KEY);
        return DateFormatUtils.format(date, BASIC_ISO_DATE_FORMAT) + String.format(DECIMAL_NUMBER_FILL_FORMAT, value);
    }

    /**
     * 埋点记录卡bin查询
     *
     * @param thirdChannelForm
     * @param gateWayResp
     * @param payChannel
     */
    private void logCardBin(CardBinGateWayReq.ThirdChannelForm thirdChannelForm,
                            CardBinGateWayResp gateWayResp, ThirdPartyChannel payChannel) {
        JSONObject metricData = new JSONObject();
        metricData.put(CARD_NO_KEY, thirdChannelForm.getCardNo());
        metricData.put(UID_KEY, ParameterThreadLocal.getUid());
        metricData.put(ORDER_DATE_KEY, thirdChannelForm.getOrderDate());
        metricData.put(THIRD_PARTY_MERCH_SERIAL_KEY, thirdChannelForm.getThirdPartyMerchSerial());
        if (gateWayResp != null) {
            metricData.put(CARD_TYPE_KEY, gateWayResp.getCardType());
            metricData.put(CARD_BIN_KEY, gateWayResp.getCardBin());
            if (gateWayResp.getCardNoLength() != null) {
                metricData.put(CARD_NO_LENGTH_KEY, gateWayResp.getCardNoLength());
            }
            if (gateWayResp.getCardNoLength() == null && StringUtils.isNotBlank(thirdChannelForm.getCardNo())) {
                metricData.put(CARD_NO_LENGTH_KEY, thirdChannelForm.getCardNo().length());
            }
            metricData.put(BANK_CODE_KEY, gateWayResp.getBankCode());
            metricData.put(BANK_NAME_KEY, gateWayResp.getBankName());
            metricData.put(BANK_SHORTNAME_KEY, gateWayResp.getBankShortName());
            metricData.put(BANK_ABBR_KEY, gateWayResp.getBankAbbr());
            metricData.put(RESP_CODE_KEY, gateWayResp.getRespCode());
            metricData.put(RESP_MSG_KEY, gateWayResp.getRespMsg());
            metricData.put(PAYCHANNEL_KEY, payChannel);
        }
        MetricsLogger.logJson(CARD_QUERY_BIN_METRIC_KEY, metricData);
    }

    /**
     * 从外部渠道填充 card.card_bin 缺少的参数
     * @param cardBinBoCard card 返回的 cardBin 信息
     * @param cardNo 银行号
     * @param cardType 卡类型
     */
    private void fullParamCardBinBoPayChannel2Card(CardBinBo cardBinBoCard, String cardNo, CardTypeEnum cardType) {

        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.BANK_INFO_FULL_PARAM_CARD_BIN_PAY_CHANNEL)) {
            // todo: 功能稳定后可将开关清理
            return;
        }

        if (StringUtils.isBlank(cardBinBoCard.getUnipayBankCode())) {
            // 从银联同步 unipayBankCode
            CardBinBo cardBinBoPayChannel = CardBinBo.convert(getCardBinFromChinaPay(cardNo,
                    cardType.name()));
            if (Objects.isNull(cardBinBoPayChannel)) {
                return;
            }

            if (!StringUtils.isBlank(cardBinBoPayChannel.getUnipayBankCode())) {
                cardBinBoCard.setUnipayBankCode(cardBinBoPayChannel.getUnipayBankCode());

                if (StringUtils.isBlank(cardBinBoCard.getBankCode())) {
                    cardBinBoCard.setBankCode(cardBinBoPayChannel.getUnipayBankCode());
                }
            }
        }
    }
}
