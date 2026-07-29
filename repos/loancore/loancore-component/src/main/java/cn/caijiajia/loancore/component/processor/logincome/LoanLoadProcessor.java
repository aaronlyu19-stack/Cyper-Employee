package cn.caijiajia.loancore.component.processor.logincome;

import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 账务数据加载处理器
 *
 * @author wangzhicheng
 **/
@Component
public class LoanLoadProcessor extends BaseCommonProcessor<LogIncomeContext> {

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

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {

        String uid = context.getUid();
        String billNo = context.getBillNo();

        // 加载最新借据、分期数据、变更序列号
        LoanDO preLoanDO = loanQueryService.findLoan(uid, billNo);
        List<TermDO> preTermDOList = termQueryService.findTerm(uid, billNo);
        List<TermExtDO> preTermExtDOList = termQueryService.findTermExt(uid, billNo);
        LedgerSeqDO preLedgerSeqDO = ledgerManager.getCurrentLedgerSeq(uid, billNo);
        Map<Integer, TermDO> termDOMap = ClsCollectionUtil.toMap(preTermDOList, TermDO::getTermNo);
        List<TermLogDTO> termLogDTOS = context.getTermLog();
        if (CollectionUtils.isNotEmpty(termLogDTOS)) {
            termLogDTOS.forEach(termLog -> {
                termLog.setTermId(termDOMap.get(termLog.getTermNo()).getTermId());
            });
        }
        context.setPreLoanDO(preLoanDO);
        context.setPreTermDOList(preTermDOList);
        context.setPreTermExtDOList(preTermExtDOList);
        context.setPreLedgerSeqDO(preLedgerSeqDO);

        // 账务码事件映射配置
        context.setLoanEventMappingConfigMap(configs.getLoanEventMappingConfigMap());
        // 账务码配置
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        context.setLoanCodeConfigMap(loanCodeConfigMap);

        return ExecuteStatus.CONTINUE;
    }
}
