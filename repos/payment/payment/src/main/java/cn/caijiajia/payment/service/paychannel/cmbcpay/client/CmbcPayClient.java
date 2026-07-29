package cn.caijiajia.payment.service.paychannel.cmbcpay.client;

import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.CmbcPayGwApi;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.converter.CmbcJaxbConverter;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.DirectPayReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.DirectPayResultReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp.DirectPayResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp.DirectPayResultResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.req.DirectPayMessageReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.resp.DirectPayMessageResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.req.DirectPayResultMessageReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.resp.DirectPayResultMessageResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.service.ReqBuilder;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.service.RespBuilder;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.payment.util.PayUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-07-15
 */
@Slf4j
@Service
public class CmbcPayClient {

    private static final String DIRECT_PAY_DESC = "直接支付";
    private static final String DIRECT_PAY_RESULT_DESC = "直接支付结果查询";

    private static final String UNKNOWN_MESSAGE = "请求队列已满";

    @Autowired
    private IPayGwClient payGwClient;

    @Autowired
    private CmbcJaxbConverter converter;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    /**
     * https://u.ebank.cmbchina.com/CmbBank_GenShell/UI/Help/DCBank2/Main.aspx
     * 3.6.直接支付
     */
    public DirectPayResp doDirectPay(DirectPayReq req) {
        validator.validate(req);
        DirectPayMessageReq directPayReq = ReqBuilder.buildDirectPayReq(req);
        String reqXml = converter.marshal(directPayReq, DIRECT_PAY_DESC);
        String respXml = payGwClient.doPostCmbcPayXml(CmbcPayGwApi.CMBCPAY_PAY, reqXml);
        DirectPayMessageResp directPayResp = converter.unmarshal(respXml, DirectPayMessageResp.class, DIRECT_PAY_DESC);
        return RespBuilder.buildDirectPayResp(directPayResp);
    }

    /**
     * 3.11.支付结果列表查询-按业务参考号
     */
    public DirectPayResultResp doDirectPayResult(DirectPayResultReq req) {
        validator.validate(req);
        DirectPayResultMessageReq directPayReq = ReqBuilder.buildDirectPayResultReq(req);
        String reqXml = converter.marshal(directPayReq, DIRECT_PAY_RESULT_DESC);
        String respXml = payGwClient.doPostCmbcPayXml(CmbcPayGwApi.CMBCPAY_PAY_RESULT, reqXml);
        DirectPayResultMessageResp directPayResultResp = converter.unmarshal(respXml, DirectPayResultMessageResp.class, DIRECT_PAY_RESULT_DESC);

        DirectPayResultResp convertDirectPayResultResp = RespBuilder.buildDirectPayResultResp(directPayResultResp);

        if (configSmartFunctions.isSwitchOn(FunSwitchCode.CMBC_QUERY_RESULT_DEAL_SWITCH)
                && directPayResultResp.getPayload() == null) {
            // 响应结果中 NTSTLLSTZ 节点不存在处理逻辑
            if (PayUtils.isUnknownStatus(convertDirectPayResultResp.getStatus())) {
                log.info("doDirectPayResult NTSTLLSTZ is null req={}, resp={}", req, respXml);
                convertDirectPayResultResp.setStatus(TransResultStatus.NOT_FOUND);
                if (StringUtils.containsIgnoreCase(convertDirectPayResultResp.getRespMsg(), UNKNOWN_MESSAGE)) {
                    convertDirectPayResultResp.setStatus(TransResultStatus.UNKNOWN);
                }
            }
        }

        return convertDirectPayResultResp;
    }
}
