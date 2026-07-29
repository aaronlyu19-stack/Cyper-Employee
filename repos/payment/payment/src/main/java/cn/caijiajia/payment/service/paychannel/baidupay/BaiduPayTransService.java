package cn.caijiajia.payment.service.paychannel.baidupay;

import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Author: YantaoSha
 * @Description:
 * @Date: Created in 下午6:25 2018/3/22
 */
@Service
public class BaiduPayTransService extends BaseService{

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentConfigFunctions configFunctions;


    public String querySerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(
                sequenceClient.getBatchSeqNum(PaymentConstants.BAIDU_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = new SimpleDateFormat("yyyyMMdd").format(merchDate) + String.format("%012d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 0);
    }

    /**
     * 满意付订单号，todo:由商户生成，仅支持数字，7-20位
     * @return
     */
    public String queryMerchPaySerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(
                sequenceClient.getBatchSeqNum(PaymentConstants.BAIDU_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = new SimpleDateFormat("yyyyMMdd").format(merchDate) + String.format("%010d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 0);
    }

}
