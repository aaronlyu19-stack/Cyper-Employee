package cn.caijiajia.payment.service.paychannel.cmbcpay.client.service;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp.BaseResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp.DirectPayResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp.DirectPayResultResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.resp.DirectPayMessageResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.resp.DirectPayRespInfo;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.resp.DirectPayRespPayload;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.resp.DirectPayResultMessageResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.resp.DirectPayResultRespInfo;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.resp.DirectPayResultRespPayload;
import cn.caijiajia.payment.service.paychannel.cmbcpay.constants.CmbcPayConstants;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019-07-16
 */
public class RespBuilder {


    private RespBuilder() {
    }

    @SuppressWarnings("Duplicates")
    public static DirectPayResp buildDirectPayResp(DirectPayMessageResp directPayResp) {
        DirectPayResp resp = new DirectPayResp();
        DirectPayRespInfo info = directPayResp.getInfo();
        DirectPayRespPayload payload = directPayResp.getPayload();
        if (info != null) {
            resp.setRespCode(info.getRetCode());
            resp.setRespMsg(info.getRetMsg());
        }
        if (payload != null) {
            resp.setReqStatus(payload.getReqSts());
            resp.setTransCode(payload.getRtnFlg());
            resp.setRespMsg(payload.getErrCode() + "_" + payload.getErrTxt());
        }
        refreshStatusForDirectPay(resp);
        return resp;
    }

    @SuppressWarnings("Duplicates")
    public static DirectPayResultResp buildDirectPayResultResp(DirectPayResultMessageResp directPayResultResp) {
        DirectPayResultResp resp = new DirectPayResultResp();
        DirectPayResultRespInfo info = directPayResultResp.getInfo();
        DirectPayResultRespPayload payload = directPayResultResp.getPayload();
        if (info != null) {
            resp.setRespCode(info.getRetCode());
            resp.setRespMsg(info.getRetMsg());
        }
        if (payload != null) {
            resp.setReqStatus(payload.getReqSts());
            resp.setTransCode(payload.getRtnFlg());
        }
        refreshStatusForDirectPayResult(resp);
        return resp;
    }

    private static void refreshStatusForDirectPayResult(BaseResp resp) {
        if (!StringUtils.equals("0", resp.getRespCode())) {
            resp.setStatus(TransResultStatus.UNKNOWN);
            return;
        }

        if (!StringUtils.equals(CmbcPayConstants.RESP_STATE_FINISH, resp.getReqStatus())) {
            resp.setStatus(TransResultStatus.UNKNOWN);
            return;
        }

        if (StringUtils.equals("S", resp.getTransCode())) {
            resp.setStatus(TransResultStatus.SUCCESS);
            return;
        }
        resp.setStatus(TransResultStatus.FAILED);
    }

    private static void refreshStatusForDirectPay(BaseResp resp) {
        if (!StringUtils.equals("0", resp.getRespCode())) {
            resp.setStatus(TransResultStatus.UNKNOWN);
            return;
        }
        if (StringUtils.equals(CmbcPayConstants.RESP_STATE_FINISH, resp.getReqStatus()) && StringUtils.equals("F", resp.getTransCode())) {
            resp.setStatus(TransResultStatus.FAILED);
            return;
        }
        resp.setStatus(TransResultStatus.UNKNOWN);
    }
}
