package cn.caijiajia.loancore.component.bo.loanlog;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * 子借据日志
 * @author zfl
 * @date 2025/5/22 13:45
 */
@Setter
@Getter
@Accessors(chain = true)
public class SubLoanLogBo {
    /**
     * 子借据日志
     */
    private List<SubLoanLogDO> subLoanLogs;
    /**
     * 子期供日志 key:子关联编号
     */
    private Map<String, List<SubTermLogDO>> subTermLogDoMap;

    /**
     * 借据日志 key:主借据编号+事件编号
     */
    private Map<String, LoanLogDO> loanLogDoMap;

    /**
     * 子借据 key:子借据编号
     */
    Map<String, SubLoanDO> subLoanMap;
    /**
     * 主借据 key:主借据编号+事件编号
     */
    Map<String, List<TermLogDO>> mainTermLogMa;
}
