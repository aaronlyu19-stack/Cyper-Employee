package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * 拆分对象
 *
 * @author zfl
 * @date 2025/6/12 17:53
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SplitData {

    /**
     * 主金额
     */
    private Map<AmountSplitType, AmountBO> componentAmount;


    /**
     * 子金额
     */
    private List<SplitSubData> subComponentAmount;


}
