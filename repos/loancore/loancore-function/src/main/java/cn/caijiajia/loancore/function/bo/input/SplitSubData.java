package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 通用金额拆分的子项数据结构
 * @author zfl
 * @date 2025/6/12 13:47
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SplitSubData {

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
    private Map<AmountSplitType, AmountBO> subComponentAmount;

    /**
     * 回灌子金额
     */
    private Map<AmountSplitType, AmountBO> rechargeSubComponentAmount;

}
