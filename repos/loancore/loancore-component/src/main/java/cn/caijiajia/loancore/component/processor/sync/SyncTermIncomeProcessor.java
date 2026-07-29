package cn.caijiajia.loancore.component.processor.sync;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.processor.sync.context.SyncTermContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.sync.AdjustUtilService;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.AdjustRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.SyncTermDTO;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 入账保存
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class SyncTermIncomeProcessor extends BaseSyncProcessor<SyncTermContext> {
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private AdjustUtilService adjustUtilService;
    @Autowired
    private AdjustRepositoryProxy adjustRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(SyncTermContext context) {
        //没有变化
        if(CollectionUtils.isEmpty(context.getLoanCodeDOList())){
            return ExecuteStatus.CONTINUE;
        }
        // 本次实际变更借据、分期
        SyncTermBO syncTermBO = context.getSyncTermBO();
        List<String> allRepayBillNos = Lists.newArrayList(syncTermBO.getBillNo());
        // 加载最新借据、分期数据、变更序列号
        Map<String, LoanDO> incomeLoanDOMap = loanQueryService.loadLoanDOMap(syncTermBO.getUid(), allRepayBillNos);
        Map<String, List<TermDO>> termDOMap = termQueryService.loadTermBOByBillNosMap(syncTermBO.getUid(), allRepayBillNos);
        Map<String, LedgerSeqDO> ledgerSeqDOMap = ledgerManager.getCurrentLedgerSeqMap(syncTermBO.getUid(), allRepayBillNos);

        SyncTermDTO syncTermDTO = adjustUtilService.transferAdjustDTO(context, context.getLoanCodeDOList(), incomeLoanDOMap, termDOMap, ledgerSeqDOMap);
        syncTermDTO.setAdjustSerialNo(syncTermDTO.getAdjustSerialNo());
        adjustRepositoryProxy.income(syncTermDTO);

        return ExecuteStatus.CONTINUE;
    }


}
