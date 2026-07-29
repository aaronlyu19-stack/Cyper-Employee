package cn.caijiajia.loancore.function.fee.split;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.function.bo.input.SplitSubData;

import java.util.Map;

/**
 * 贷款金额拆分策略接口
 * @author zfl
 * @date 2025/6/15 09:38
 */
public interface ILoanAmountSplit {

    /**
     * 金额成分拆分
     *
     * @param componentAmountType 金额成分类型
     * @param componentAmount     主借据金额成分
     * @param splitSubData        子借据金额成分
     * @return 拆分结果
     */
    Integer split(ComponentAmountType componentAmountType,
                  Map<ComponentAmountType, AmountBO> componentAmount,
                  SplitSubData splitSubData);

    ComponentAmountType getAmountType();
}
