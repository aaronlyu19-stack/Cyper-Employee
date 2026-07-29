package cn.caijiajia.channelcore.difference.yqg.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2023/5/30 10:00
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum RepayOrderStatus {
    PAYING(1,"还款中"),
    SUCCESS(2,"还款成功"),
    PART_SUCCESS(3,"部分还款成功"),
    FAIL(4,"还款失败"),
    ABSENT(5,"未找到还款编号"),
    ;

    private Integer code;
    private String desc;
}
