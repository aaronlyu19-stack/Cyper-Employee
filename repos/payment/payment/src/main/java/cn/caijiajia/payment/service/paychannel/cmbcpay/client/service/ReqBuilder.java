package cn.caijiajia.payment.service.paychannel.cmbcpay.client.service;

import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.CmbcDirectPayConfig;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.DirectPayReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.req.DirectPayResultReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.req.DirectPayMessageReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.req.DirectPayReqBusCode;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.req.DirectPayReqInfo;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.req.DirectPayReqPayload;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.req.DirectPayResultMessageReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.req.DirectPayResultReqBusCode;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.req.DirectPayResultReqInfo;
import cn.caijiajia.payment.util.MoneyUtil;

import java.time.format.DateTimeFormatter;

/**
 * @author liMingLiang
 * @date 2019-07-15
 */
public class ReqBuilder {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private ReqBuilder() {
    }

    public static DirectPayMessageReq buildDirectPayReq(DirectPayReq req) {
        CmbcDirectPayConfig config = req.getCmbcDirectPayConfig();

        DirectPayReqInfo info = new DirectPayReqInfo();
        info.setLgnName(config.getLoginName());

        DirectPayReqPayload payload = new DirectPayReqPayload();
        payload.setYurRef(req.getBizSerial());
        payload.setDbtAccount(config.getDebitAccount());
        payload.setDbtBbk(config.getDebitBank());
        payload.setTransAmount(MoneyUtil.fenLong2YuanBigDecimal(req.getAmount()).toString());
        payload.setNusAge(req.getRemark());
        payload.setBusNar(req.getRemark());
        payload.setCrtAccount(config.getReceiveAccount());
        payload.setCrtAccountName(config.getReceiveAccountName());
        payload.setCrtBankName(config.getReceiveBankName());
        payload.setCrtBankAddress(config.getReceiveBankAddress());
        payload.setBrdNbr(config.getReceiveBankNo());

        return DirectPayMessageReq.builder()
                .info(info)
                .busMod(new DirectPayReqBusCode())
                .payload(payload)
                .build();
    }

    public static DirectPayResultMessageReq buildDirectPayResultReq(DirectPayResultReq req) {
        CmbcDirectPayConfig config = req.getCmbcDirectPayConfig();
        DirectPayResultReqInfo info = new DirectPayResultReqInfo();
        info.setLgnName(config.getLoginName());

        DirectPayResultReqBusCode payload = new DirectPayResultReqBusCode();
        payload.setYurRef(req.getBizSerial());
        payload.setBeginDate(DATE_FORMATTER.format(req.getExceptDateTime().minusDays(1)));
        payload.setEndDate(DATE_FORMATTER.format(req.getExceptDateTime().plusDays(2)));
        return DirectPayResultMessageReq.builder()
                .info(info)
                .busMod(payload)
                .build();
    }
}
