package cn.caijiajia.loancore.component.processor.logincome.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 还款调整入账
 * @description: LoanLogRepayAdjustIncomeProcessor
 * @author: zfl
 * @create: 2026-01-19 22:41
 **/

@Component
public class LoanLogRepayAdjustIncomeProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    @Setter
    protected ConfigsProxy configs;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        // 备份
        LoanDO postLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(context.getPreLoanDO());
        List<TermDO> postTermDOList = LoanQueryMapper.INSTANCE.snapshotTermDOList(context.getPreTermDOList());
        List<TermExtDO> postTermExtDOList = LoanQueryMapper.INSTANCE.snapshotTermExtDOList(context.getPreTermExtDOList());
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(postTermExtDOList, TermExtDO::getTermId);

        if(CollectionUtils.isEmpty(context.getLoanCodeDOS())){
            return ExecuteStatus.CONTINUE;
        }
        // 账务码事件映射配置
        LoanWithCode loanWithAccountingCode = new LoanWithCode();
        loanWithAccountingCode.setClsLoan(postLoanDO);
        loanWithAccountingCode.setClsTermList(postTermDOList);
        loanWithAccountingCode.setClsTermExtMap(termExtDOMap);
        loanWithAccountingCode.setLoanCodeDOS(context.getLoanCodeDOS());
        loanWithAccountingCode.setLoanCodeConfigMap(context.getLoanCodeConfigMap());
        context.setLoanEventMappingConfigMap(context.getLoanEventMappingConfigMap());
        loanCodeOperationService.updateLoanByLoanCode(loanWithAccountingCode);

        // 统计分期状态
        postTermDOList.forEach(term -> termManager.statTerm(term, termExtDOMap.get(term.getTermId()), DateUtil.toLocalDate(context.getLoanLog().getTransDate()), context.getLoanLog().getTransDate()));
        // 统计订单
        loanManager.statLoan(postLoanDO, postTermDOList);
        // 订单校验
        loanCheckManager.checkLoan(postLoanDO, postTermDOList);


        // 构建上期分期BO列表（快照）
        List<TermBO> newTermBoList = postTermDOList.stream()
                .map(preTerm -> LoanQueryMapper.INSTANCE.convertTerm(preTerm, termExtDOMap.get(preTerm.getTermId())))
                .collect(Collectors.toList());
        // todo 计提信息校验
        context.setTermBoList(newTermBoList);
        return ExecuteStatus.CONTINUE;
    }
}