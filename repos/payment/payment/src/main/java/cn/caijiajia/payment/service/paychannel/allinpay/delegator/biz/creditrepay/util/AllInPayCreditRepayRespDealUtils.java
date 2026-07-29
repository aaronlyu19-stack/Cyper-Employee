package cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.creditrepay.util;

import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.creditrepay.constants.AllinPayCreditRepayOrderStatusCode;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepaySubmitResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.util.AllInPayBaseBuilderUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.Lists;
import org.assertj.core.util.Sets;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Set;

/**
 * @author liMingLiang
 * @date 2019/11/22
 */
@Slf4j
@Service
public class AllInPayCreditRepayRespDealUtils {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final Set<String> TRANS_CODE_SET_FOR_PROCESSING = Sets.newHashSet(Lists.newArrayList("0000", "4000", "2000", "2007", "2008"));
    private static final Set<String> INFO_CODE_SET_FOR_PROCESSING = Sets.newHashSet(Lists.newArrayList("2000", "2007", "2008", "1108", "1000"));

    private AllInPayCreditRepayRespDealUtils() {
    }

    public static void dealResp(CreditCardRepaySubmitResp resp, Configs configs) {
        AllInPayBaseBuilderUtils.calcAndRefreshExecStatus(resp, new Date(), configs);
        if (resp.getRespStatus() == AllInPayBaseResp.Status.SUCCESS) {
            resp.setRespStatus(AllInPayBaseResp.Status.PROCESSING);
        }
    }

    public static void dealResp(CreditCardRepaySubmitResp resp) {
        resp.setRespStatus(calcStatusForRepaySubmit(resp.getRespCode(), resp.getBizRespCode()));
    }

    public static void dealResp(CreditCardRepayResultResp resp, Date launchTime, Configs configs) {
        AllInPayBaseBuilderUtils.calcAndRefreshExecStatus(resp, launchTime, configs);
        if (resp.getRespStatus() == AllInPayBaseResp.Status.FAILURE) {
            return;
        }
        if (StringUtils.isBlank(resp.getOrderStatus())) {
            resp.setRespStatus(AllInPayBaseResp.Status.PROCESSING);
            return;
        }
        Pair<AllInPayBaseResp.Status, String> pair = AllinPayCreditRepayOrderStatusCode.calcStatus(resp.getOrderStatus()).orElseGet(() -> {
            PAY_LOG.error(null, LogPayLoad.of("无法识别的状态码", resp));
            return Pair.of(AllinPayCreditRepayOrderStatusCode.STATUS_NOT_FOUND.getStatus(), AllinPayCreditRepayOrderStatusCode.STATUS_NOT_FOUND.getCaption());
        });
        resp.setRespStatus(pair.getLeft());
        resp.setOrderStatusDesc(pair.getRight());
    }

    private static AllInPayBaseResp.Status calcStatusForRepaySubmit(String infoCode, String transCode) {
        if (StringUtils.equals("0000", infoCode) && TRANS_CODE_SET_FOR_PROCESSING.contains(transCode)) {
            return AllInPayBaseResp.Status.PROCESSING;
        }

        if (INFO_CODE_SET_FOR_PROCESSING.contains(infoCode)) {
            return AllInPayBaseResp.Status.PROCESSING;
        }
        return AllInPayBaseResp.Status.FAILURE;
    }
}
