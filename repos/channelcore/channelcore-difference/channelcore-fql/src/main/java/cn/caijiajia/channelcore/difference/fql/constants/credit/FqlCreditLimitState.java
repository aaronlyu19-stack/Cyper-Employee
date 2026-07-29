package cn.caijiajia.channelcore.difference.fql.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 额度状态
 * @author: xiajiyun
 * @createDate: 2023-03-31 2:12 下午
 */
@Getter
@AllArgsConstructor
public enum FqlCreditLimitState {

    //    0-可用
    //1-冻结
    AVAILABLE(0, "可用"),
    FROZEN(1, "冻结"),
    ;

    private Integer value;
    private String desc;


}
