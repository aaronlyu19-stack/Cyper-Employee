package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * @Classname LendOrderStatusEnum
 * @Description 借款订单状态
 * @Date 2020/7/13 10:35
 * @Created by LZB
 */
@Getter
@AllArgsConstructor
public enum LendOrderStatusEnum {
    CREATED("借款提交"),
    SUBMIT_FAIL("提交失败"),
    PROCESSING("处理中"),
    LEND_SUCCESS("借款成功"),
    LEND_FAIL("借款失败"),
    PAY_OFF("已还清"),
    EXCEED("逾期"),
    ;

    private String describe;

    public static boolean isLendSuccess(String code){
        return StringUtils.equalsIgnoreCase(LEND_SUCCESS.name(),code);
    }

    public static boolean isLendProcessing(String code){
        return StringUtils.equalsIgnoreCase(CREATED.name(),code) || StringUtils.equalsIgnoreCase(PROCESSING.name(),code);
    }

    public static boolean isLendFail(String code){
        return StringUtils.equalsIgnoreCase(LEND_FAIL.name(),code);
    }

    public static boolean isLendSuc(String code){
        return StringUtils.equalsIgnoreCase(LEND_SUCCESS.name(),code) || StringUtils.equalsIgnoreCase(PAY_OFF.name(),code) || StringUtils.equalsIgnoreCase(EXCEED.name(),code);
    }
}