package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.LoanComponentType;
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
public class LoanSplitData {

    /**
     * 主金额
     */
    private Map<LoanComponentType, AmountBO> componentAmount;


    /**
     * 子金额
     */
    private List<LoanSplitSubData> subComponentAmount;


}
