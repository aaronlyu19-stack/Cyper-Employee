package cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.creditrepay.constants;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp.Status;
import com.google.common.base.Enums;
import lombok.Getter;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.util.Args;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019/11/22
 */
public enum AllinPayCreditRepayOrderStatusCode {

    /**
     * allinPayCreditRepayOrderStatusCode
     */
    STATUS_NOT_FOUND("NOT_FOUND", Status.PROCESSING, "无法识别的状态码"),

    STATUS_1("1", Status.SUCCESS, "扣款成功，付款成功"),
    STATUS_2("2", Status.FAILURE, "扣款成功，付款失败，退款成功"),
    STATUS_3("3", Status.PROCESSING, "扣款成功，付款失败，退款处理中"),
    STATUS_4("4", Status.FAILURE, "扣款成功，付款失败，退款失败（针对退款失败的，一般为渠道原因，需通联进一步退款）"),
    STATUS_5("5", Status.PROCESSING, "扣款成功，付款处理中"),
    STATUS_6("6", Status.FAILURE, "扣款失败，付款终止"),
    STATUS_7("7", Status.PROCESSING, "扣款处理中，付款没发起"),
    STATUS_8("8", Status.PROCESSING, "扣款处理中，付款终止（系统关单任务触发对付款交易置失败，后续扣款成功则走9,10，11流程。扣款失败则走6流程）"),
    STATUS_9("9", Status.FAILURE, "扣款成功，付款终止，退款成功"),
    STATUS_10("10", Status.PROCESSING, "扣款成功，付款终止，退款处理中"),
    STATUS_11("11", Status.FAILURE, "扣款成功，付款终止，退款失败（一般为渠道原因，需通联进一步退款）"),
    ;

    @Getter
    private final String code;

    @Getter
    private final Status status;

    @Getter
    private final String caption;

    AllinPayCreditRepayOrderStatusCode(String code, Status status, String caption) {
        this.code = code;
        this.status = status;
        this.caption = caption;
    }

    public static Optional<Pair<Status, String>> calcStatus(String orderStatus) {
        Args.notBlank(orderStatus, "orderStatus");
        AllinPayCreditRepayOrderStatusCode statusCode = Enums.getIfPresent(AllinPayCreditRepayOrderStatusCode.class, "STATUS_" + orderStatus).orNull();
        if (statusCode == null) {
            return Optional.empty();
        }
        return Optional.of(Pair.of(statusCode.status, statusCode.getCaption()));
    }
}
