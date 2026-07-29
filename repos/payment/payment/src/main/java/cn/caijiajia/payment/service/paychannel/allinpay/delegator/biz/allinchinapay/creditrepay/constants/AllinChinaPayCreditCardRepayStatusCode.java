package cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.constants;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp.Status;
import com.google.common.base.Enums;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019/11/22
 */
public enum AllinChinaPayCreditCardRepayStatusCode {

    /**
     * allinPayCreditRepayOrderStatusCode
     */
    STATUS_NOT_FOUND("NOT_FOUND", Status.PROCESSING, "无法识别的状态码"),
    STATUS_00("00", Status.SUCCESS, "成功"),
    STATUS_10("10", Status.PROCESSING, "处理中"),
    STATUS_20("20", Status.FAILURE, "失败"),
    STATUS_90("90", Status.FAILURE, "异常"),
    ;

    @Getter
    private final String code;

    @Getter
    private final Status status;

    @Getter
    private final String caption;

    AllinChinaPayCreditCardRepayStatusCode(String code, Status status, String caption) {
        this.code = code;
        this.status = status;
        this.caption = caption;
    }

    public static Optional<Pair<Status, String>> calcStatus(String orderStatus) {
        if (StringUtils.isBlank(orderStatus)) {
            return Optional.empty();
        }
        AllinChinaPayCreditCardRepayStatusCode statusCode = Enums.getIfPresent(AllinChinaPayCreditCardRepayStatusCode.class, "STATUS_" + orderStatus).orNull();
        if (statusCode == null) {
            return Optional.empty();
        }
        return Optional.of(Pair.of(statusCode.status, statusCode.getCaption()));
    }
}
