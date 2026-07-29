package cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.constants.BFTradeStatusEnum;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooUserPayInnerResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooUserPayResultInnerResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooUserPayShareResultInnerResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.IBaoFooUserPayResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.base.BaoFooBaseUserPayResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooUserPayResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooUserPayResultResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooUserPayShareResultResp;
import cn.caijiajia.payment.service.paychannel.baofoo.util.BaoFooUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019/10/16
 */
@Slf4j
public class BaoFooUserPayRespBuilder {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private BaoFooUserPayRespBuilder() {
    }

    public static BaoFooUserPayResp buildRepayResp(BaoFooUserPayInnerResp innerResp) {
        BaoFooUserPayResp resp = new BaoFooUserPayResp();
        buildRepayResp(innerResp, resp);
        return resp;
    }

    public static BaoFooUserPayResultResp buildRepayResultResp(BaoFooUserPayResultInnerResp innerResp) {
        BaoFooUserPayResultResp resp = new BaoFooUserPayResultResp();
        buildRepayResp(innerResp, resp);
        return resp;
    }

    public static BaoFooUserPayShareResultResp buildRepayShareResultResp(BaoFooUserPayShareResultInnerResp innerResp, Date launchTime) {
        String tradeMsg = innerResp.getRespMsg() == null ? "无描述信息" : innerResp.getRespMsg();
        if (StringUtils.equals(innerResp.getOrderStatus(), "FF")) {
            PAY_LOG.warn(null, LogPayLoad.of("宝付请求参数有误", innerResp));
            return assembleShareResultResp(innerResp, tradeMsg, BaoFooUtils.overTimeForPayStatus(launchTime));
        }
        PayStatus payStatus = convertOrderStatus(innerResp.getOrderStatus()).orElse(null);
        if (payStatus == PayStatus.SUCCESS && StringUtils.equals("1", innerResp.getShareState())) {
            return assembleShareResultResp(innerResp, tradeMsg, PayStatus.SUCCESS);
        }
        if (payStatus == PayStatus.FAILED) {
            return assembleShareResultResp(innerResp, tradeMsg, PayStatus.FAILED);
        }
        return assembleShareResultResp(innerResp, tradeMsg, PayStatus.UNKNOWN);
    }

    public static BaoFooUserPayShareResultResp buildContractRepayShareResultResp(Map<String, String> innerResp, Date launchTime) {
        String tradeMsg = innerResp.getOrDefault("biz_resp_msg", "无描述信息");
        // 应答码
        // FF:失败（支付结果查询类交易才会返回，表示订单查询参数错误或其他原因导致的订单查询失败，而非订单交易失败）
        // F: 失败，I：处理中，S:成功
        String respCodeStr = innerResp.get("resp_code");
        // 订单状态
        // 1：交易成功，2：交易处理中，0：未支付，-1：交易失败
        String orderStateStr = innerResp.get("order_state");
        // 分账状态，订单状态为“1”时才会分账；1：分账成功，0：待分账
        String shareStateStr = innerResp.get("share_state");
        // FF:失败（支付结果查询类交易才会返回，表示订单查询参数错误或其他原因导致的订单查询失败，而非订单交易失败）
        if (StringUtils.equals(respCodeStr, "F") || StringUtils.equals(respCodeStr, "FF") || StringUtils.equals(orderStateStr, "-1")) {
            return assembleShareResultResp(innerResp, tradeMsg, BaoFooUtils.overTimeForPayStatus(launchTime));
        }
        if (StringUtils.equals(orderStateStr, "1") && StringUtils.equals(shareStateStr, "1")) {
            return assembleShareResultResp(innerResp, tradeMsg, PayStatus.SUCCESS);
        }
        return assembleShareResultResp(innerResp, tradeMsg, PayStatus.UNKNOWN);
    }

    private static BaoFooUserPayShareResultResp assembleShareResultResp(BaoFooUserPayShareResultInnerResp innerResp, String tradeMsg, PayStatus payStatus) {
        BaoFooUserPayShareResultResp resp = new BaoFooUserPayShareResultResp();
        resp.setStatus(payStatus);
        resp.setRespCode(innerResp.getRespCode());
        resp.setRespMsg(tradeMsg);
        return resp;
    }

    private static BaoFooUserPayShareResultResp assembleShareResultResp(Map<String, String> innerResp, String tradeMsg, PayStatus payStatus) {
        // biz_resp_code:业务返回码
        BaoFooUserPayShareResultResp resp = new BaoFooUserPayShareResultResp();
        resp.setStatus(payStatus);
        resp.setRespCode(innerResp.get("biz_resp_code"));
        resp.setRespMsg(tradeMsg);
        return resp;
    }

    private static <R extends BaoFooBaseUserPayResp, T extends IBaoFooUserPayResp> void buildRepayResp(T innerResp, R resp) {
        String tradeMsg = innerResp.getRespMsg() == null ? "无描述信息" : innerResp.getRespMsg();
        if (StringUtils.equals(innerResp.getOrderStatus(), "FF")) {
            PAY_LOG.warn(null, LogPayLoad.of("宝付请求参数有误", innerResp));
            resp.setReqError(true);
            assembleResp(innerResp, resp, tradeMsg, PayStatus.UNKNOWN);
            return;
        }

        Optional<PayStatus> payStatusOpt = convertOrderStatus(innerResp.getOrderStatus());
        if (payStatusOpt.isPresent()) {
            assembleResp(innerResp, resp, tradeMsg, payStatusOpt.get());
            return;
        }

        if (StringUtils.equals("0000", innerResp.getRespCode())) {
            innerResp.setRespCode("SUCCESS");
        }
        PayStatus payStatus = Enums.getIfPresent(BFTradeStatusEnum.class, innerResp.getRespCode())
            .toJavaUtil()
            .flatMap(BaoFooUserPayRespBuilder::convert).orElseGet(() -> {
                PAY_LOG.error(null, LogPayLoad.of("宝付响应状态码映射出现异常", JSON.toJSONString(innerResp)));
                return PayStatus.UNKNOWN;
            });
        assembleResp(innerResp, resp, tradeMsg, payStatus);
    }

    private static <R extends BaoFooBaseUserPayResp, T extends IBaoFooUserPayResp> void assembleResp(T innerResp, R resp, String tradeMsg, PayStatus payStatus) {
        resp.setStatus(payStatus);
        resp.setRespCode(innerResp.getRespCode());
        resp.setRespMsg(tradeMsg);
        resp.setBackendTradeNo(innerResp.getTransNo());
    }

    private static Optional<PayStatus> convertOrderStatus(String orderStatus) {
        if (StringUtils.isBlank(orderStatus)) {
            return Optional.empty();
        }
        switch (orderStatus) {
            case "S":
                return Optional.of(PayStatus.SUCCESS);
            case "F":
                return Optional.of(PayStatus.FAILED);
            case "I":
                return Optional.of(PayStatus.UNKNOWN);
            default:
                return Optional.empty();
        }
    }

    private static Optional<PayStatus> convert(BFTradeStatusEnum tradeStatusEnum) {
        switch (tradeStatusEnum.getState()) {
            case "success":
                return Optional.of(PayStatus.SUCCESS);
            case "query":
                return Optional.of(PayStatus.UNKNOWN);
            case "fail":
                return Optional.of(PayStatus.FAILED);
            default:
                PAY_LOG.error(null, LogPayLoad.of("宝付响应状态码映射出现异常", tradeStatusEnum));
                return Optional.of(PayStatus.UNKNOWN);
        }
    }
}
