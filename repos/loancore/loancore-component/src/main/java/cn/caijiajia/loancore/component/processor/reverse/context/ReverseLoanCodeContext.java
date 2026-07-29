package cn.caijiajia.loancore.component.processor.reverse.context;

import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * ReverseLoanCodeContext
 * @description: ReverseLoanCodeContext
 * @author: zfl
 * @create: 2025-10-22 17:46
 **/
@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class ReverseLoanCodeContext extends BaseReverseLoanCodeContext {

    /**
     * 待冲销的ct
     */
    private List<LoanCodeDO> loanCodeDOList;

    /**
     * 冲销的ct
     */
    private List<LoanCodeDO> reverseLoanCodeList;


}
