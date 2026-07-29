package cn.caijiajia.channelcore.difference.yqg.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2023/5/30 10:02
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum RepayType {
    SINGLE(1, "单期还款"),
    MULTIPLE(2, "多期还款"),
    PART(3, "部分还款"),
    EARLY(4, "提前结清"),
    DEDUCT(5,"系统批扣"),
    OFFLINE(6,"线下还款"),
    ;

    private Integer code;
    private String desc;
}
