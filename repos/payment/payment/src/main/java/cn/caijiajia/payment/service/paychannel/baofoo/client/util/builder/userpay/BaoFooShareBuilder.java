package cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay;

import cn.caijiajia.payment.bo.ShareInfo;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req.BaoFooUserPayInnerReq;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2019/10/16
 */
@Slf4j
public class BaoFooShareBuilder {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private BaoFooShareBuilder() {
    }

    public static void refreshForShare(BaoFooUserPayInnerReq req, List<ShareInfo.ShareInfoItem> shareInfos, String notifyUrl) {
        String shareInfoStr = calcBaoFooMulShareStr(req.getMerchantId(), req.getAmount(), shareInfos, req);
        req.setShareInfo(shareInfoStr);
        if (!StringUtils.isBlank(notifyUrl)) {
            req.setNotifyUrl(notifyUrl);
        }
    }

    public static String calcBaoFooMulShareStr(String mainMerchantId, long payAmount, List<ShareInfo.ShareInfoItem> shareInfos, Object req) {
        long payMerchantAmount = calcMainMulShareAmount(payAmount, shareInfos, req);

        String shareInfoItems = shareInfos.stream()
                .filter(shareInfoItem -> shareInfoItem.getShareAmount() > 0)
                .map(shareInfoItem -> StringUtils.join(shareInfoItem.getShareMerchantId(), ",", shareInfoItem.getShareAmount()))
                .collect(Collectors.joining(";"));
        if (payMerchantAmount == 0) {
            return shareInfoItems;
        }
        return mainMerchantId + "," + payMerchantAmount + ";" +
                shareInfoItems;
    }

    private static long calcMainMulShareAmount(long payAmount, List<ShareInfo.ShareInfoItem> shareInfos, Object innerReq) {
        long sumShareAmt = shareInfos.stream()
                .mapToLong(ShareInfo.ShareInfoItem::getShareAmount)
                .sum();

        // A:金额, B:金额
        long payMerchantAmount = payAmount - sumShareAmt;
        if (payMerchantAmount < 0) {
            String errorMsg = "req: " + JSON.toJSONString(innerReq) + ", shareInfo: " + JSON.toJSONString(shareInfos);
            PAY_LOG.warn(null, LogPayLoad.of("宝付分账金额大于代扣金额", errorMsg));
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_SHARE_AMOUNT_ERROR, errorMsg);
        }
        return payMerchantAmount;
    }
}
