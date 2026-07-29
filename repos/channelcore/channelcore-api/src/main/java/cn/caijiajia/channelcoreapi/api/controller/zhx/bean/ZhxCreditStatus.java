package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.compress.utils.Lists;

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
public enum ZhxCreditStatus {



    /**
     * 借款处理中
     */
    PROCESSING(Arrays.asList(CreditApplyStatus.PROCESSING, CreditApplyStatus.INIT), "进件提交处理中"),

    /**
     * 进件提交失败
     */
    SUBMIT_FAIL(Collections.singletonList(CreditApplyStatus.SUBMIT_FAIL), "进件提交失败"),

    /**
     * 进件审核中
     */
    AUDITING(Collections.singletonList(CreditApplyStatus.AUDITING), "进件审核中"),

    /**
     * 进件审核通过
     */
    ACCEPTED(Collections.singletonList(CreditApplyStatus.ACCEPTED), "进件审核通过"),

    /**
     * 进件审核不通过
     */
    DENIED(Collections.singletonList(CreditApplyStatus.DENIED),  "进件审核不通过"),
    ;

    /**
     * 内部放款状态
     */
    private final List<CreditApplyStatus> innerStatus;


    /**
     * 描述
     */
    private final String message;

    public static ZhxCreditStatus getByInnerStatus(CreditApplyStatus innerStatus) {
        for (ZhxCreditStatus value : values()) {
            if (value.innerStatus.contains(innerStatus)) {
                return value;
            }
        }
        return null;
    }

}
