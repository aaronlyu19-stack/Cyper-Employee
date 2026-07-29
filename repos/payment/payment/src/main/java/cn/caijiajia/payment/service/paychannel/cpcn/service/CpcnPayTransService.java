package cn.caijiajia.payment.service.paychannel.cpcn.service;

import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-05-22
 */
@Service
public class CpcnPayTransService {

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    /**
     * 获取商户流水号
     */
    public String querySerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(PaymentConstants.CPCNPAY_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = "cpcn" + DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%016d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 5);
    }
}
