package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.LoanComponentType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 贷款拆分的子项数据结构
 * @author zfl
 * @date 2025/6/12 13:47
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoanSplitSubData {

    /**
     * 拆分key
     */
    private String splitKey;


    /**
     * 是否兜底
     */
    private String leadFlag;

    /**
     * 拆分比例
     */
    private BigDecimal splitRatio;

    /**
     * 子金额
     */
    private Map<LoanComponentType, AmountBO> subComponentAmount;

}
