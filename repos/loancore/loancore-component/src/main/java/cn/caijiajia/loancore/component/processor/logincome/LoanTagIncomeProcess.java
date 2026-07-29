package cn.caijiajia.loancore.component.processor.logincome;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 打标入账处理器
 * @description: LoanTagIncomeProcess
 * @author: zfl
 * @create: 2025-12-23 19:47
 **/

public class LoanTagIncomeProcess extends BaseCommonProcessor<LogIncomeContext> {
    @Autowired
    @Setter
    protected ConfigsProxy configs;
    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private LedgerManager ledgerManager;

    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;
    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
//        // 加载最新借据、分期数据、标签、变更序列号
//        LoanDO loanDO = loanQueryService.findLoan(uid, billNo);
//        List<TermDO> termDOS = termQueryService.findTerm(uid, billNo);
//        // 加载标签
//        LoanTagDO loanTag = loanQueryService.findLoanTag(uid, billNo);
//        if (Objects.isNull(loanTag)) {
//            loanTag = loanManager.newLoanTagDo(context.getLoanTagBo());
//        }
//        // 加载分期标签
//        List<String> termIds = assetTaggingBo.getTermIds();
//        // 更新分期标签
//        List<TermTagDO> termTagDos = termQueryService.findTermTagDoByTermIds(uid, termIds);
//        Map<String, TermTagDO> termTagDOMap = convertTermTagMaps(termTagDos);
        return ExecuteStatus.CONTINUE;
    }
}
