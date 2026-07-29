package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc: 参数转换代理类
 *
 * @author 1+7
 * @date 2024/10/10 6:17 PM
 */
@Component
public class LoanMapperProxy {
    public Map<String, LoanBO> convertLoanBO(Map<String, LoanDO> loanDOMap) {
        return loanDOMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> LoanQueryMapper.INSTANCE.convertLoan(entry.getValue())));
    }

    public Map<String, List<TermBO>> convertTermBO(Map<String, List<TermDO>> termDOMap) {
        return termDOMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> LoanQueryMapper.INSTANCE.convertTerm(entry.getValue())));
    }
}
