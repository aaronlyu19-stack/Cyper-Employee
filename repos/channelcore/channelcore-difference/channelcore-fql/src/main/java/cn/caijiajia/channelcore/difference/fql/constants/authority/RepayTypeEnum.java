package cn.caijiajia.channelcore.difference.fql.constants.authority;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @description: 还款类型
 * @author: xiajiyun
 * @createDate: 2023-04-06 3:36 下午
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum RepayTypeEnum {
    SINGLE("0", "正常还"),
    PAYOFF("1", "提前结清"),
    ;

    private String value;
    private String desc;

}
