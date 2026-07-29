package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.LoanComponentType;
import lombok.*;

/**
 * desc:
 * 订单维度变更成分: 退款
 *
 * @author 1+7
 * @date 2024/8/18 6:33 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanComponentChangeBO {

    /**
     * 订单成分
     */
    private LoanComponentType componentType;

    /**
     * 各金额变化值
     */
    private AmountBO amountBO;
}
