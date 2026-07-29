package cn.caijiajia.fundcore.bo.common;

import lombok.*;

/**
 * Created by zhanghao on 2019/6/13.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayCheckResult {
    /**
     * 是否逾期
     */
    private boolean overdue;
    /**
     * 是否提前结清
     */
    private boolean settleAdvance;

}
