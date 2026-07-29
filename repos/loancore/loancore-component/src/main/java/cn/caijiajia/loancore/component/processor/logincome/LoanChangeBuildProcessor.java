package cn.caijiajia.loancore.component.processor.logincome;

import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.LoanSyncMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 构建LoanChangeBO通用处理器
 *
 * @author wangzhicheng
 **/
@Component
public class LoanChangeBuildProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        LoanBO preLoanBO = LoanQueryMapper.INSTANCE.convertLoan(context.getPreLoanDO());
        LoanBO postLoanBO = LoanSyncMapper.INSTANCE.convertLoanBO(context.getLoanLog());

        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(context.getPreTermExtDOList(), TermExtDO::getTermId);
        List<TermBO> preTermBOList = context.getPreTermDOList().stream()
                .map(preTerm -> LoanQueryMapper.INSTANCE.convertTerm(preTerm, termExtDOMap.get(preTerm.getTermId())))
                .collect(Collectors.toList());

        List<TermBO> postTermBOList = LoanSyncMapper.INSTANCE.convertTermBOList(context.getTermLog());

        // 根据preTermBOList的outAccount为postTermBOList赋值
        Map<String, TermBO> preTermMap = ClsCollectionUtil.toMap(preTermBOList, TermBO::getTermId);
        postTermBOList.forEach(postTerm -> {
            TermBO preTerm = preTermMap.get(postTerm.getTermId());
            if (preTerm != null) {
                postTerm.setOutAccount(preTerm.getOutAccount());
                postTerm.setCompensated(CompensateStatus.N);
            }
        });

        LoanChangeBO loanChangeBO = LoanCodeServiceUtil.buildLoanChangeBO(preLoanBO, postLoanBO, preTermBOList, postTermBOList);
        context.setLoanChangeBO(loanChangeBO);
        return ExecuteStatus.CONTINUE;
    }
}
