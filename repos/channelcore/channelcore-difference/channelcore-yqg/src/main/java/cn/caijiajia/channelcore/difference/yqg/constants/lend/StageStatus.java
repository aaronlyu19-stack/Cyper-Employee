package cn.caijiajia.channelcore.difference.yqg.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2023/5/26 15:58
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum StageStatus {
    LENDING(0,"未到期(未逾期)"),
    PAY_OFF(1,"已还款"),
    EXCEED(2,"已逾期"),
    PAYING(3,"还款中(已扣款，未出结果)"),
    ;

    private Integer code;
    private String desc;
}
