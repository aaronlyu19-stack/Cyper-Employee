package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.lang.NonNull;

import javax.validation.constraints.NotEmpty;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 借款状态
 *
 * @author liuchenglong
 * @date 2025-02-14 17:41
 */
@Getter
@AllArgsConstructor
public enum ZhxLendStatus {


    /**
     * 借款处理中
     */
    PROCESSING(Arrays.asList(LendStatus.PROCESSING, LendStatus.INIT), "处理中"),

    /**
     * 借款提交失败
     */
    SUBMIT_FAIL(Collections.singletonList(LendStatus.SUBMIT_FAIL), "借款提交失败"),

    /**
     * 等待放款结果
     */
    AUDITING(Collections.singletonList(LendStatus.SUBMIT_SUCCESS), "借款提交成功"),

    /**
     * 借款成功
     */
    SUCCESS(Collections.singletonList(LendStatus.SUCCESS), "借款成功"),

    /**
     * 借款失败
     */
    FAILED(Collections.singletonList(LendStatus.FAILED), "借款失败"),

    /**
     * 借款被拒绝
     */
    DENIED(Collections.singletonList(LendStatus.DENIED), "借款被拒绝"),
    ;


    /**
     * 内部放款状态
     */
    private final List<LendStatus> innerStatus;

    /**
     * 描述
     */
    private final String message;

    public static ZhxLendStatus getByInnerStatus(LendStatus innerStatus) {
        for (ZhxLendStatus value : values()) {
            if (value.innerStatus.contains(innerStatus)) {
                return value;
            }
        }
        return null;
    }

}
