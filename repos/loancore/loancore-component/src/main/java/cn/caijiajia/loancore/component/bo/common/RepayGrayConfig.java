package cn.caijiajia.loancore.component.bo.common;

import lombok.*;

import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/6/4 2:13 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayGrayConfig {

    // 灰度策略
    private RepayGrayType repayGrayType;

    // uid前缀列表
    private List<String> uidPrefixes;


    /**
     * 灰度类型
     */
    public enum  RepayGrayType {

        /**
         * uid前缀灰度
         */
        BY_UID,

        /**
         * 是否包含联合贷订单
         */
        CONTAIN_JOINT_LOAN,
    }
}
