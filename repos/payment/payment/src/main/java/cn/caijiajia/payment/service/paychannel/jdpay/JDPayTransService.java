package cn.caijiajia.payment.service.paychannel.jdpay;

import cn.caijiajia.jdpay.constant.JDPayContants;
import cn.caijiajia.jdpay.util.EnctyptUtil;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.BankAbbreviation;
import cn.caijiajia.payment.repository.dto.BankAbbreviationExample;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.BankAbbreviationMapper;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.common.paychannel.nowpay.util.FormDateReportConverter;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.paychannel.jdpay.service.JdPayConfigAdapter;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class JDPayTransService extends BaseService {

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private BankAbbreviationMapper bankAbbreviationMapper;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    @Autowired
    private JdPayConfigAdapter jdPayConfigAdapter;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentProducer paymentProducer;

    // 京东代付回调-表示客户端接收异步通知成功
    private static final String CALL_BACK_SUCCESS = "success";
    // 京东代付回调-"ok" 或者 "success" 则表示客户端接收异步通知成功，其他返回内容均认为商户系统处理异步通知失败
    private static final String CALL_BACK_FAIL = "fail";

    public String querySerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(
                sequenceClient.getBatchSeqNum(PaymentConstants.JDPAY_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = new SimpleDateFormat("yyyy-MM-dd").format(merchDate) + String.format("%016d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 0);
    }

    public String queryBankCode(String bankName) {
        if (StringUtils.isNotEmpty(bankName)) {
            BankAbbreviationExample example = new BankAbbreviationExample();
            example.createCriteria().andBankNameEqualTo(bankName).andChannelEqualTo("jdpay");
            List<BankAbbreviation> list = bankAbbreviationMapper.selectByExample(example);
            if (CollectionUtils.isNotEmpty(list)) {
                return list.get(0).getBankAbbreviation();
            }
        }
        return null;
    }

    /**
     * 京东代付回调
     *
     * @param body
     * @return "ok" 或者 "success" 则表示客户端接收异步通知成功，其他返回内容均认为商户系统处理异步通知失败
     */
    public String jdMerchPayCallBack(String body) {
        try {
            if (StringUtils.isBlank(body)) {
                // 处理失败
                return CALL_BACK_FAIL;
            }

            // 1.响应报文数据类型转换
            Map<String, String> bodyMap = FormDateReportConverter.safetyParseForm(body, "UTF-8", "UTF-8");

            // 2.验签
            // 商户号
            String merchId = bodyMap.get("merchant_no");
            // 交易流水号
            String merchSerial = bodyMap.get("out_trade_no");

            // 商户配置信息
            Map<String, String> baseParamMap = jdPayConfigAdapter.jdPayConfigOfMerchantId(merchId);
            // 签名通过返回解析后的数据，不包含签名类型和签名数据，返回null表示验签失败s
            Map<String, String> respVal = EnctyptUtil.verifySign(bodyMap, baseParamMap.get("shaKey"));
            if (MapUtils.isEmpty(respVal)) {
                // 签名验证失败
                log.warn("JDPayTransService jdMerchPayCallBack verify sign failed merchSerial={}", merchSerial);
                return CALL_BACK_FAIL;
            }

            // 3.校验对应的交易是否存在
            Optional<PaymentTransInfo> paymentTransOpt = paymentTransRepository.getOneByThirdPartyMerchSerial(merchSerial, TransType.MERCH_PAY, ThirdPartyChannel.JDPAY);
            if (!paymentTransOpt.isPresent()) {
                // 交易不存在
                log.warn("JDPayTransService jdMerchPayCallBack payment_trans not exist merchSerial={}", merchSerial);
                return CALL_BACK_FAIL;
            }

            if (BizCodeEnum.FOCUS_LOAN.toString().equals(paymentTransOpt.get().getBizCode()) && PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransOpt.get().getResult()))) {
                // 表中交易若终态，则直接返回
                return CALL_BACK_SUCCESS;
            }

            // 4.解析响应结果
            TransResult transResult = convertResp2Result(respVal);

            // 5.根据交易结果更新交易数据
            if (!PayUtils.isFinalStatus(transResult.getResult())) {
                return CALL_BACK_FAIL;
            }

            // 更新 payment_trans 及 trans_log 表数据
            paymentTransService.updateUnknownTransResult(ThirdPartyChannel.JDPAY, paymentTransOpt.get().getOrderNo(), transResult);

            // 交易终态时回调通知bgw并返回处理成功
            return CALL_BACK_SUCCESS;
        } catch (Exception e) {
            // 处理失败
            return CALL_BACK_FAIL;
        }
    }

    /**
     * 根据响应结果构建TransResult
     *
     * @param respVal
     * @return
     */
    private TransResult convertResp2Result(Map<String, String> respVal) {
        Integer code = 0;
        TransResultStatus transResultStatus = TransResultStatus.UNKNOWN;
        // 交易返回状态编码表
        String tradeStatus = respVal.get("trade_status");
        if (JDPayContants.TRADE_FINI.equals(tradeStatus)) {
            //交易成功
            transResultStatus = TransResultStatus.SUCCESS;
            try {
                code = Integer.valueOf(respVal.get("trade_respcode"));
            } catch (Exception e) {
                log.warn("JDPayTransService convertResp2Result code={} convert error", respVal.get("trade_respcode"), e);
            }
        } else if (JDPayContants.TRADE_CLOS.equals(tradeStatus)
                || JDPayContants.TRADE_REFU.equals(tradeStatus)) {
            // 交易关闭，失败 或 交易退款
            transResultStatus = TransResultStatus.FAILED;
            code = ErrorResponseConstants.TRANS_FAILED_CODE;
        }

        // 返回信息编码表
        String respMsg = respVal.get("trade_respmsg");
        // 交易号
        String thirdPartySerial = respVal.get("trade_no");

        TransResult transResult = TransResult.builder()
                .result(transResultStatus)
                .code(code)
                .message(respMsg)
                .thirdPartySerial(thirdPartySerial)
                .build();
        return transResult;
    }

}
