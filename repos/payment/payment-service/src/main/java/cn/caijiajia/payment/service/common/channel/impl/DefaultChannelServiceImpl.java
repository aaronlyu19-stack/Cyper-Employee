package cn.caijiajia.payment.service.common.channel.impl;

import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialInput;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialOutput;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class DefaultChannelServiceImpl extends AbstractChannelService {

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    @Override
    public GetMerchSerialOutput getMerchSerial(GetMerchSerialInput getMerchSerialInput) {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(
                PaymentConstants.MERCH_SERIAL_SEQ_KEY));

        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%015d", merchSerial);

        String merchSerialStr = configFunctions.replaceSerialToken(serialStr, 0);

        return GetMerchSerialOutput.builder()
                .merchSerial(merchSerialStr)
                .build();
    }

    @Override
    public GetMerchSerialOutput getMerchPayMerchSerial(GetMerchSerialInput getMerchSerialInput) {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(
                PaymentConstants.MERCHPAY_MERCH_SERIAL_SEQ_KEY));

        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%011d", merchSerial);

        String merchSerialStr = configFunctions.replaceSerialToken(serialStr, 0);

        return GetMerchSerialOutput.builder()
                .merchSerial(merchSerialStr)
                .build();
    }

    @Override
    public GetMerchSerialOutput getWithdrawMerchSerial(GetMerchSerialInput getMerchSerialInput) {
        return getMerchSerial(getMerchSerialInput);
    }
}
