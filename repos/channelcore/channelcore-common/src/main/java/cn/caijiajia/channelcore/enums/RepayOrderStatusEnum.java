package cn.caijiajia.channelcore.enums;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * @Classname RepayOrderStatusEnum
 * @Description 还款订单状态
 * @Date 2020/7/22 14:31
 * @Created by LZB
 *
 * 小贷流程状态流转
 * CREATED --> SUBMIT_FAIL
 * CREATED --> PROCESSING --> REPAY_SUCCESS/REPAY_FAIL
 */
@Getter
@AllArgsConstructor
public enum RepayOrderStatusEnum {
    CREATED("还款提交"),
    SUBMIT_FAIL("提交失败"),
    PROCESSING("处理中"),
    REPAY_SUCCESS("还款成功"),
    REPAY_FAIL("还款失败"),
    NOT_FOUND("交易不存在");

    private String describe;

    /**
     * 还款状态终态
     */
    private static final List<RepayOrderStatusEnum> FINAL_STATUS_REPAY_STATUS_ENUM = Lists.newArrayList(SUBMIT_FAIL, REPAY_SUCCESS, REPAY_FAIL);

    public static boolean isFinalStatus(RepayOrderStatusEnum repayOrderStatusEnum) {
        if (FINAL_STATUS_REPAY_STATUS_ENUM.contains(repayOrderStatusEnum)) {
            return true;
        }
        return false;
    }
}