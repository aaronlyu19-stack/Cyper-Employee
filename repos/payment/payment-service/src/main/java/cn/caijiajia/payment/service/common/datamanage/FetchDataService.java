package cn.caijiajia.payment.service.common.datamanage;

import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.constant.ThirdAppPayBizTypeEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.common.paychannel.wechat.WeChatImpl;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;


/**
 * @author liMingLiang
 * @date 2019/12/6
 */
@Service
public class FetchDataService {

    @Autowired
    private WeChatImpl weChatImpl;

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    public String queryChannelSerialNo(ThirdPartyChannel channel, ThirdAppPayBizTypeEnum bizType) {
        if (ThirdPartyChannel.ALLINPAY.equals(channel)) {
            return allinPayQuerySerialNo();
        } else if (ThirdPartyChannel.WeChat.equals(channel)) {
            if (ThirdAppPayBizTypeEnum.PAY.equals(bizType)) {
                return weChatImpl.getPayBizSerial();
            } else if (ThirdAppPayBizTypeEnum.REFUND.equals(bizType)) {
                return weChatImpl.getRefundBizSerial();
            }
        }
        return null;
    }

    public String allinPayQuerySerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(
                PaymentConstants.ALLINPAY_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%016d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 0);
    }
}
