package cn.caijiajia.loancore.component.bo.loanlog;

import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@Accessors(chain = true)
public class LoanLogBO {
    Map<String, LoanDO> loanDOMap;
    private List<LoanLogDO> loanLogs;
    private Map<String, List<TermLogDO>> termLogMap;
}
