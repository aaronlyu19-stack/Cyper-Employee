package cn.caijiajia.channelcoreapi.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.lang.NonNull;

/**
 * 借款状态
 *
 * @author liuchenglong
 * @date 2025-02-14 17:41
 */
@Getter
@AllArgsConstructor
public enum LendStatus {

    /**
     * 初始化
     */
    INIT(1, "P", "初始化"),

    /**
     * 借款准备处理中
     */
    PRE_PROCESSING(2, "P", "准备处理中"),

    /**
     * 借款处理中
     */
    PROCESSING(3, "P", "处理中"),

    /**
     * 借款提交失败
     */
    SUBMIT_FAIL(4, "F", "借款提交失败"),

    /**
     * 借款提交成功
     */
    SUBMIT_SUCCESS(5, "P", "借款提交成功"),

    /**
     * 借款成功
     */
    SUCCESS(6, "S", "借款成功"),

    /**
     * 借款失败
     */
    FAILED(7, "F", "借款失败"),

    /**
     * 借款被拒绝
     */
    DENIED(7, "F", "借款被拒绝"),
    ;

    /**
     * 排序
     */
    private final int order;

    /**
     * 状态
     */
    private final String status;

    /**
     * 描述
     */
    private final String message;

    /**
     * 是否提交失败
     *
     * @param lendStatus 借款状态
     * @return true-终态，false-非终态
     */
    public static boolean isSubmitFailed(@NonNull LendStatus lendStatus) {
        return SUBMIT_FAIL.equals(lendStatus);
    }

    /**
     * 是否处理中终态
     *
     * @param lendStatus 借款状态
     * @return true-终态，false-非终态
     */
    public static boolean isProcessingStatus(@NonNull LendStatus lendStatus) {
        return INIT.equals(lendStatus) || PRE_PROCESSING.equals(lendStatus) || PROCESSING.equals(lendStatus);
    }

    /**
     * 是否终态
     *
     * @param lendStatus 借款状态
     * @return true-终态，false-非终态
     */
    public static boolean isTerminalStatus(@NonNull LendStatus lendStatus) {
        return SUCCESS.equals(lendStatus) || FAILED.equals(lendStatus) || SUBMIT_FAIL.equals(lendStatus);
    }
}
