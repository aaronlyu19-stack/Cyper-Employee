package cn.caijiajia.payment.service.paychannel.baofoo.service;

import cn.caijiajia.payment.bo.baofoo.InvokeInfoBo;
import cn.caijiajia.payment.bo.baofoo.ResponseInfoBo;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.constant.BaofooContractPayEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.BaofooContractInnerDelegator;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BaofooTransService {

    private static final String VERSION = "4.0.0.0";
    private static final String SUCCESS_RESP_CODE = "S";
    private static final String SUCCESS_BIZ_RESP_CODE = "0000";
    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private BaofooContractInnerDelegator baofooContractInnerDelegator;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    /**
     * 根据银行卡号查询协议号
     */
    public String queryContractNoByCardNo(String cardNo, BaoFooPayProperty property) {
        Map<String, String> bizParams = Maps.newHashMap();
        bizParams.put("send_time", DateUtil.dateToString(new Date(), DateUtil.ALL));
        bizParams.put("msg_id", "Q" + querySerialNoV2());
        bizParams.put("version", VERSION);
        bizParams.put("terminal_id", property.getTerminalId());
        bizParams.put("member_id", property.getMerchantId());

        Map<String, String> sensitiveMap = Maps.newHashMap();
        sensitiveMap.put("acc_no", cardNo);
        InvokeInfoBo invokeInfoBo = InvokeInfoBo.builder()
                .property(property)
                .bizInfoMap(bizParams)
                .sensitiveInfoMap(sensitiveMap)
                .returnSensitiveInfoList(Lists.newArrayList("protocols"))
                .baofooContractPayEnum(BaofooContractPayEnum.QUERY_CONTRACT_NO)
                .build();
        ResponseInfoBo responseInfoBo = baofooContractInnerDelegator.invokeRemote(invokeInfoBo);

        String contractNo = null;
        if (SUCCESS_RESP_CODE.equals(responseInfoBo.getRespCode()) && SUCCESS_BIZ_RESP_CODE.equals(responseInfoBo.getBizRespCode())) {
            contractNo = convertContractNo(cardNo, responseInfoBo);
        }
        return contractNo;
    }

    private String convertContractNo(String cardNo, ResponseInfoBo responseInfoBo) {
        String protocols = responseInfoBo.getRespParams().get("protocols");
        if (StringUtils.isNotBlank(protocols)) {
            // 签约协议号|用户ID|银行卡号|银行编码|银行名称
            String[] protocolsArray = protocols.split("\\|");
            if (protocolsArray.length > 2) {
                String bfContractNo = protocolsArray[0];
                String bfCardNo = protocolsArray[2];
                if (cardNo.equals(bfCardNo)) {
                    return bfContractNo;
                }
            }
        }

        PAY_LOG.warn(null, LogPayLoad.of("宝付查询协议号错误 cardNo:" + cardNo, responseInfoBo));
        return null;
    }

    public String querySerialNoV2() {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(PaymentConstants.BAOFOO_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = "bf" + new SimpleDateFormat("yyyyMMdd").format(merchDate) + String.format("%016d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 2);
    }
}
