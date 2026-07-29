package cn.caijiajia.loancore.component.processor.reverse.context;

import cn.caijiajia.loancore.dal.dao.domain.LoanCodeFundDO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * ReverseLoanCodeFundContext
 *
 * @description: FundReverseLoanCodeContext
 * @author: zfl
 * @create: 2025-10-27 16:47
 **/
@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class ReverseLoanCodeFundContext extends BaseReverseLoanCodeContext {

    /**
     * 待冲销的tc
     */
    private List<LoanCodeFundDO> loanCodeDOList;
    /**
     * 冲销的tc
     */
    private List<LoanCodeFundDO> reverseLoanCodeList;
}
