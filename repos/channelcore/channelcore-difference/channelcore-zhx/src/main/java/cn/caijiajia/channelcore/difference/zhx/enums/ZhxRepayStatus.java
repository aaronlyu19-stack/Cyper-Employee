package cn.caijiajia.channelcore.difference.zhx.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum ZhxRepayStatus {
    REPAY_SUCCESS("还款成功"),
    PART_SUCCESS("部分还款成功"),
    REPAY_FAIL("还款失败"),
    PROCESSING("还款扣款中"),
    SUBMIT_FAIL("还款提交失败")
    ;
    private String msg;

}
