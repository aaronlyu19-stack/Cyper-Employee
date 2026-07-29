package cn.caijiajia.loancore.component.bo.compensate;

import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Setter
@Getter
@Accessors(chain = true)
public class CompensateIncomeBO {
    private LoanDO loanDO;
    private TermDO termDO;
    private LocalDate bizDate;
    /**
     * 账务码配置
     */
    private Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap;
}
