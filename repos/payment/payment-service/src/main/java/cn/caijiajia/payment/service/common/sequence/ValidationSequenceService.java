package cn.caijiajia.payment.service.common.sequence;

import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author LiLinZhi
 * @date 2018-04-12 下午12:13
 */
@Service
public class ValidationSequenceService {

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    public String getValidationSerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(
                sequenceClient.getBatchSeqNum(PaymentConstants.VALIDATION_TRANS_SERIAL_SEQ_KEY));
        Date date = sequenceBatchJsonObject.getDate("date");
        Long serial = sequenceBatchJsonObject.getLong("value");
        String serialStr = new SimpleDateFormat("yyyyMMdd").format(date) + String.format("%012d", serial);
        return configFunctions.replaceSerialToken(serialStr, 0);
    }

    /**
     * 获取当日批量签约文件序列号
     * 只需要序列号，不用体现日期
     * @return 序列号
     */
    public Long getBatchSilentFileNo(){
        JSONObject sequenceBatchJsonObject = new JSONObject(
                sequenceClient.getBatchSeqNum(PaymentConstants.BATCH_SILENT_FILE_NO_SEQ_KEY));
        return sequenceBatchJsonObject.getLong("value");
    }

    /**
     * 生成签约验卡的交易流水号
     * @param prefix 前缀
     * @return 流水号
     */
    public String getValidationSerialNo(String prefix){
        return prefix + getValidationSerialNo();
    }
}
