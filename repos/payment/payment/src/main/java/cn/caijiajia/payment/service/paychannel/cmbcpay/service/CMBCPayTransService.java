package cn.caijiajia.payment.service.paychannel.cmbcpay.service;

import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
public class CMBCPayTransService extends BaseService {

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    public String querySerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(
                sequenceClient.getBatchSeqNum(PaymentConstants.CMBCPAY_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%016d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 0);
    }
}
