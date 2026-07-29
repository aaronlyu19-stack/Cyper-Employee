package cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.merchpay;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooMerchPayResultInnerResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooMerchPaySubmitInnerResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooMerchPayResultResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooMerchPaySubmitResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.base.BaoFooBaseMerchPayResp;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.TimeUtils;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
@Slf4j
public class BaoFooMerchPayRespBuilder {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private BaoFooMerchPayRespBuilder() {
    }

    public static BaoFooMerchPaySubmitResp buildCorporateMerchPaySubmitResp(BaoFooMerchPaySubmitInnerResp innerResp) {
        BaoFooMerchPaySubmitResp resp = new BaoFooMerchPaySubmitResp();
        Optional.ofNullable(innerResp.getTransContent())
            .map(BaoFooMerchPaySubmitInnerResp.TransContent::getHead)
            .ifPresent(head -> {
                resp.setRespCode(head.getReturnCode());
                resp.setRespMsg(head.getReturnMsg());
            });

        Optional.ofNullable(innerResp.getTransContent())
            .map(BaoFooMerchPaySubmitInnerResp.TransContent::getTransReqDataLists)
            .flatMap(BaoFooMerchPayRespBuilder::getByCollection)
            .map(BaoFooMerchPaySubmitInnerResp.TransReqDataList::getTransReqDatas)
            .flatMap(BaoFooMerchPayRespBuilder::getByCollection)
            .ifPresent(data -> resp.setBackendTradeNo(data.getTransOrderId()));

        resp.setStatus(calcMerchPaySubmitRespStatus(resp, Date.from(Instant.now())));
        return resp;
    }

    public static BaoFooMerchPayResultResp buildCorporateMerchPayResultResp(BaoFooMerchPayResultInnerResp innerResp, Date launchTime) {
        BaoFooMerchPayResultResp resp = new BaoFooMerchPayResultResp();
        Optional.ofNullable(innerResp.getTransContent())
            .map(BaoFooMerchPayResultInnerResp.TransContent::getHead)
            .ifPresent(head -> {
                resp.setRespCode(head.getReturnCode());
                resp.setRespMsg(head.getReturnMsg());
            });

        Optional.ofNullable(innerResp.getTransContent())
            .map(BaoFooMerchPayResultInnerResp.TransContent::getTransReqDataLists)
            .flatMap(BaoFooMerchPayRespBuilder::getByCollection)
            .map(BaoFooMerchPayResultInnerResp.TransReqDataList::getTransReqDatas)
            .flatMap(BaoFooMerchPayRespBuilder::getByCollection)
            .ifPresent(data -> {
                resp.setBackendTradeNo(data.getTransOrderId());
                resp.setState(calcRespCode(data.getState()));
                resp.setToMemberId(data.getToMemberId());
                resp.setTransFee(data.getTransFee());
            });

        resp.setStatus(calcMerchPaySubmitRespStatus(resp, launchTime));
        refreshStatusForMerchPayResult(resp);
        return resp;
    }

    private static <T> Optional<T> getByCollection(List<T> list) {
        if (CollectionUtils.isEmpty(list)) {
            return Optional.empty();
        }
        return Optional.ofNullable(list.get(0));
    }

    private static Integer calcRespCode(String codeStr) {
        if (StringUtils.isBlank(codeStr)) {
            return null;
        }
        return Integer.parseInt(codeStr, 10);
    }

    private static PayStatus calcMerchPaySubmitRespStatus(BaoFooBaseMerchPayResp resp, Date launchTime) {
        if (StringUtils.isBlank(resp.getRespCode())) {
            PAY_LOG.warn(null, LogPayLoad.of("宝付代付响应参数异常，未找到响应码", resp));
            return PayStatus.UNKNOWN;
        }

        switch (resp.getRespCode()) {
            case "0000":
            case "0300":
            case "0999":
                return PayStatus.UNKNOWN;
            case "0401":
                return calcRespStatusForNotFound(launchTime);
            default:
        }

        int code = Integer.parseInt(resp.getRespCode(), 10);

        if (code > 0 && code < 200) {
            return PayStatus.FAILED;
        }
        if (code > 200 && code < 600) {
            return PayStatus.FAILED;
        }

        PAY_LOG.warn(null, LogPayLoad.of("宝付代付响应参数异常，「响应码」未找到定义", resp));
        return PayStatus.UNKNOWN;
    }

    private static PayStatus calcRespStatusForNotFound(Date launchTime) {
        if (TimeUtils.overtime(launchTime)) {
            return PayStatus.FAILED;
        }
        return PayStatus.UNKNOWN;
    }

    private static void refreshStatusForMerchPayResult(BaoFooMerchPayResultResp resp) {
        if (resp.getState() == null) {
            return;
        }
        switch (resp.getState()) {
            case 0:
                resp.setRespMsg("交易正常处理-转账中");
                resp.setStatus(PayStatus.UNKNOWN);
                break;
            case 1:
                resp.setRespMsg("交易正常处理-转账成功");
                resp.setStatus(PayStatus.SUCCESS);
                break;
            case -1:
                resp.setRespMsg("交易正常处理-转账失败");
                resp.setStatus(PayStatus.FAILED);
                break;
            case 2:
                resp.setRespMsg("交易正常处理-转账退款");
                PAY_LOG.warn(null, LogPayLoad.of("宝付代付交易失败，因为渠道原因被退款", resp));
                resp.setStatus(PayStatus.FAILED);
                break;
            default:
                PAY_LOG.warn(null, LogPayLoad.of("宝付代付响应参数异常，「订单交易处理状态」未找到定义", resp));

        }
        if (!StringUtils.equals(resp.getRespCode(), "0000")) {
            PAY_LOG.warn(null, LogPayLoad.of("宝付代付响应参数可能有异常", resp));
        }
    }
}
