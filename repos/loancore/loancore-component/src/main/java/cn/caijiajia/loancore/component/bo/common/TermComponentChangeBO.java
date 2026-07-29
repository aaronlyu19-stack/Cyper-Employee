package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.*;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 6:33 PM
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TermComponentChangeBO {

    /**
     * 成分
     */
    private TermComponentType termComponentType;
    /**
     * 金额类型
     */
    private ComponentAmountType componentAmountType;
    /**
     * 金额变化值
     */
    private AmountBO amountBO;

    public boolean isAmountChange(){
        return amountBO != null && amountBO.getChangeVal() != 0;
    }
}
