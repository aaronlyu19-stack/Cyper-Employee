package cn.caijiajia.payment.service.common.channel.impl;

import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialInput;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialOutput;
import cn.caijiajia.payment.service.annotation.SupportChannelService;
import cn.caijiajia.payment.service.common.channel.IChannelService;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@SupportChannelService(thirdPartyChannel = ThirdPartyChannel.ALLINPAY, realChannel = ThirdPartyChannel.ALLINPAY)
public class AllinPayChannelServiceImpl implements IChannelService {

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    /**
     * 通联code缩写
     */
    private static final String ALLINPAY_CODE = "AI";

    @Override
    public GetMerchSerialOutput getMerchSerial(GetMerchSerialInput getMerchSerialInput) {

        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(
                PaymentConstants.MERCH_SERIAL_SEQ_KEY));

        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerialLong = sequenceBatchJsonObject.getLong("value");
        String serialStr = DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%014d", merchSerialLong);

        String merchSerialStr = configFunctions.replaceSerialToken(serialStr, 0);

        String merchSerial = StringUtils.join(getMerchSerialInput.getMerchId(), "-", ALLINPAY_CODE, merchSerialStr);

        GetMerchSerialOutput merchSerialOutput = GetMerchSerialOutput.builder()
                .merchSerial(merchSerial)
                .build();
        return merchSerialOutput;
    }

    @Override
    public GetMerchSerialOutput getMerchPayMerchSerial(GetMerchSerialInput getMerchSerialInput) {
        return getMerchSerial(getMerchSerialInput);
    }

    @Override
    public GetMerchSerialOutput getWithdrawMerchSerial(GetMerchSerialInput getMerchSerialInput) {
        return getMerchSerial(getMerchSerialInput);
    }
}
