package cn.caijiajia.loancore.loancorebatch.context;

import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author zfl
 * @date 2024/10/31 17:58
 */
@Getter
@Setter
public class SummaryContext {

    private String uid;

    /**
     * 客户
     */
    private CustomerSummaryDO summaryDO;

    /**
     * 账户
     */
    private List<AccountDO> accountDOs;

}
