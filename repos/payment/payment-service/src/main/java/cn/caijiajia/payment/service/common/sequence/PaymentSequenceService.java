package cn.caijiajia.payment.service.common.sequence;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;

/**
 * payment生成sequence服务
 *
 * @author GengZhuozhuo
 * @date 2020-07-14
 */
@Service
public class PaymentSequenceService {

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentConfigs paymentConfigs;

    private static final String DATE_STRING = "date";
    private static final String VALUE_STRING = "value";
    private static final String SERIAL_FORMAT_STRING = "%s%08d";

    /**
     * 获取payment订单表流水
     *
     * @return
     */
    public String getPaymentTransSerialNo() {
        return String.valueOf(sequenceClient.getNormalSeqNum(PaymentConstants.PAYMENT_TRANS_TRANS_SERIAL_SEQ_KEY));
    }

    /**
     * 获取payment订单表流水
     *
     * @return
     */
    public String getSelfContractNo(ValidationChannel validationChannel) {
        JSONObject sequenceBatchJsonObject = new JSONObject(
                sequenceClient.getBatchSeqNum(PaymentConstants.VALIDATION_TRANS_SERIAL_SEQ_KEY));
        Date date = sequenceBatchJsonObject.getDate("date");
        Long serial = sequenceBatchJsonObject.getLong("value");
        String serialStr = new SimpleDateFormat("yyyyMMdd").format(date) + String.format("%08d", serial);
        return StringUtils.join(validationChannel.toString(), replaceSerialToken(serialStr, 0));
    }

    private String replaceSerialToken(String serial, int index) {
        Optional<String> prefix = fetchCommonSerialPrefix();
        return prefix.map(s -> new StringBuilder(serial).replace(index, index + 1, s).toString()).orElse(serial);
    }

    private Optional<String> fetchCommonSerialPrefix() {
        String serialPrefix = StringUtils.trimToNull(paymentConfigs.getCommonSerialPrefix());
        return Optional.ofNullable(serialPrefix);
    }
}