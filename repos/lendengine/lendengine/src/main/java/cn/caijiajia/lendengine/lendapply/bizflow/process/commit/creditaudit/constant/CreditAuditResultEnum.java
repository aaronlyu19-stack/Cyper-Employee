package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author handian
 * @Date 2022/4/13 19:46
 * @Description:
 */
@AllArgsConstructor
public enum CreditAuditResultEnum {

    SUCCESS("成功"),
    FAILURE("失败"),
    EXPIRED("过期"),

    ;

    @Getter
    private final String caption;

    public static boolean isSuccess(String value) {
        return CreditAuditResultEnum.SUCCESS.name().equals(value);
    }

    public static boolean isFailure(String value) {
        return CreditAuditResultEnum.FAILURE.name().equals(value);
    }

    public static boolean isExpired(String value) {
        return CreditAuditResultEnum.EXPIRED.name().equals(value);
    }

}
