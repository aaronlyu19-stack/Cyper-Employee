package cn.caijiajia.payment.service.paychannel.allinpay;

import java.util.Date;
import java.util.List;

import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.repository.dto.BankAbbreviation;
import cn.caijiajia.payment.repository.dto.BankAbbreviationExample;
import cn.caijiajia.payment.repository.master.BankAbbreviationMapper;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.paychannel.allinpay.service.AllInPayConfigGather;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Panyuanyuan
 * @date 17/9/8
 */
@Slf4j
@Service
public class AllinPayTransService {
    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final String ALLIN_PAY = "allinpay";

    private static final String DEBIT_ACCOUNT_TYPE = "00";
    private static final String CREDIT_ACCOUNT_TYPE = "02";

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private BankAbbreviationMapper bankAbbreviationMapper;

    @Autowired
    private AllInPayConfigGather allInPayConfigGather;

    @Autowired
    private IPayConfigCommonGather payConfigGather;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    /**
     * 获取商户流水号
     */
    public String querySerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(
            PaymentConstants.ALLINPAY_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%016d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 0);
    }

    /**
     * 根据入参匹配商户号配置信息
     */
    public AllinpayRequestBo allInPayConfigBound(String bizCode, BizTypeEnum bizType) {
        return allInPayConfigGather.allInPayConfigDefault(bizCode, bizType);
    }

    /**
     * 根据商户号匹配配置信息
     */
    public AllinpayRequestBo allInPayConfigByMerchantId(BizTypeEnum bizType, String merchantId) {
        return allInPayConfigGather.allInPayConfigOfMerchantId(merchantId, bizType);
    }

    /**
     * 根据 bizCode 获取商户号
     * @param bizCode 策略码
     * @param bizType 业务场景
     * @return 商户号
     */
    public String merchantIdInitialize(String bizCode, BizTypeEnum bizType) {
        return payConfigGather.merchantIdInitialize(bizCode, PayChannelEnum.ALLINPAY, bizType)
            .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_MERCHANT_ID_NOT_FOUND, "bizCode:" + bizCode + ",channel:" + PayChannelEnum.ALLINPAY + ",bizType:" + bizType));
    }

    public String queryBankCode(String bankName) {
        if (StringUtils.isNotBlank(bankName)) {
            BankAbbreviationExample example = new BankAbbreviationExample();
            example.createCriteria().andBankNameEqualTo(bankName).andChannelEqualTo(ALLIN_PAY);
            List<BankAbbreviation> list = bankAbbreviationMapper.selectByExample(example);
            if (CollectionUtils.isNotEmpty(list)) {
                return list.get(0).getBankAbbreviation();
            }
        }

        PAY_LOG.warn(null, "通联渠道未查询到相应银行代码，BankName：" + bankName);
        return null;
    }

    public String convertAccountType(CardTypeEnum cardType) {
        String accountType = DEBIT_ACCOUNT_TYPE;
        if (CardTypeEnum.CREDIT.equals(cardType)) {
            accountType = CREDIT_ACCOUNT_TYPE;
        }

        return accountType;
    }

}
