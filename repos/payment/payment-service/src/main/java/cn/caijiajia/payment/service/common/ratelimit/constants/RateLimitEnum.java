package cn.caijiajia.payment.service.common.ratelimit.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/11/18
 */
public enum RateLimitEnum {

    /**
     * rateLimitEnum
     */
//    CMBC("BUCKET_CMBC", "银企直联打款"),
    CMBC_PAY_SUBMIT("BUCKET_CMBC_PAY_SUBMIT", "银企直联打款交易提交"),
    CMBC_PAY_RESULT("BUCKET_CMBC_PAY_RESULT", "银企直联打款交易结果查询"),
    NON_FULL_PAYOUT("BUCKET_NON_FULL_PAYOUT", "非足额扣款提交"),
    CMBC_PAY_APPLY("BUCKET_CMBC_PAY_APPLY", "银企直联订单表打款交易提交"),
    CMBC_PAY_QUERY("BUCKET_CMBC_PAY_QUERY", "银企直联订单表打款交易查询"),
    ;

    @Getter
    private String code;

    @Getter
    private String caption;

    RateLimitEnum(String code, String caption) {
        this.code = code;
        this.caption = caption;
    }
}
