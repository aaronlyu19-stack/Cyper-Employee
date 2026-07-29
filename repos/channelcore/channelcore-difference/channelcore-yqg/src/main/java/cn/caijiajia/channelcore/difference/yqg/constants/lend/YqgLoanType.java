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
public enum YqgLoanType {
    NORMAL(1,"非权益"),
    EQUITY(2,"权益"),
    ;

    private Integer code;
    private String desc;
}
