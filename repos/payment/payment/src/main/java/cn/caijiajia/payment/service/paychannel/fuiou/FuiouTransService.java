package cn.caijiajia.payment.service.paychannel.fuiou;

import cn.caijiajia.fuioupay.bo.FuiouRequestBo;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.channel.ChannelConfigService;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 富友交易服务
 *
 * @author LiLinZhi
 * @date 2017-10-22 上午1:03
 */
@Service
public class FuiouTransService {

    @Autowired
    private Configs configs;

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private ChannelConfigService channelConfigService;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    /**
     * 获取商户流水号
     *
     * @return 流水号
     */
    public String querySerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(
            PaymentConstants.FUIOUPAY_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%016d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 0);
    }

    public FuiouRequestBo initRequestBo(String bizCode, String bizType) {
        Map<String, String> map = channelConfigService.queryPublicParams(bizCode, bizType, ThirdPartyChannel.FUIOUPAY);
        if (map != null) {
            String userPass = map.get("userPass");
            String merchantId = map.get("merchantId");
            Integer timeout = null;
            if (configs.getChannelsTimeOutTime() != null) {
                Map<String, Integer> timeMap = configs.getChannelsTimeOutTime();
                timeout = timeMap.get(ThirdPartyChannel.FUIOUPAY.toString());
            }

            FuiouRequestBo fuiouRequestBo = new FuiouRequestBo();
            fuiouRequestBo.setTimeout(timeout);
            fuiouRequestBo.setKey(userPass);
            fuiouRequestBo.setPassword(userPass);
            fuiouRequestBo.setMerchantId(merchantId);
            return fuiouRequestBo;
        } else {
            throw new CjjServerException(ErrorResponseConstants.FUIOU_CONFIG_ERROR_CODE,
                ErrorResponseConstants.FUIOU_CONFIG_ERROR_MSG);
        }
    }
}
