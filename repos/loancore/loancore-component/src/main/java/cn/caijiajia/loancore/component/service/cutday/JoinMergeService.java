package cn.caijiajia.loancore.component.service.cutday;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.cutday.CutDayCommonBo;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 联合贷合并service
 * @author zfl
 * @date 2025/5/31 19:03
 */
@Service
public class JoinMergeService {

    @Autowired
    private LoanManager loanManager;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private TermManager termManager;
    /**
     * 根据子借据日切结果更新主借据并生成log
     *
     * @param mianCutDayResult 主借据结果
     * @param cutDayCommonBo        主借据对象
     * @param bizSerial        流水号
     * @param subCutDayResult  子借据结果
     * @param changeEvent      日切事件
     */
    public void mergeMainLoanAndTerm(CutDayResult mianCutDayResult, CutDayCommonBo cutDayCommonBo, String bizSerial,
                                     List<CutDayResult> subCutDayResult ,
                                     LoanEventEnum changeEvent) {

        // ~ 合并主借据变更结果
        List<Integer> changeTermNoList = subCutDayResult.stream()
                .flatMap(cutDayResult -> cutDayResult.getTermLogDOS().stream().map(TermLogDO::getTermNo))
                .collect(Collectors.toList());
        // 记录变更前借据分期快照
        LoanDO preMainLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(cutDayCommonBo.getLoanDO());
        List<TermDO> preMainTermDos = cutDayCommonBo.getTermDOList().stream()
                .filter(termDO -> changeTermNoList.contains(termDO.getTermNo()))
                .map(LoanQueryMapper.INSTANCE::snapshotTermDO)
                .collect(Collectors.toList());
        List<LoanDO> subLoanDos = cutDayCommonBo.getSubLoanDos();
        // ~ 更新主分期并返回变更的分期 ~非变更分期不生成log
        List<TermDO> postMainTermChangeDos = updateMainTermBySubTerms(cutDayCommonBo, changeTermNoList);
        // ~ 更新主订单
        loanManager.updateMainLoanBySubLoans(cutDayCommonBo.getLoanDO(), subLoanDos, cutDayCommonBo.getTermDOList());
        List<LoanLogDO> loanLogDOS = subCutDayResult.stream().map(CutDayResult::getLoanLogDO).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(loanLogDOS)){
            return;
        }
        LedgerSeqDO ledgerSeqDO = cutDayCommonBo.getCurrentLedgerSeqMap().get(cutDayCommonBo.getLoanDO().getBillNo());
        LedgerManager.plusEventId(ledgerSeqDO);
        // ~ 生成主分期log和主借据log
        Pair<LoanLogDO, List<TermLogDO>> pair = ledgerManager.getChangeLogPair(bizSerial, changeEvent, preMainLoanDO, preMainTermDos,
                ledgerSeqDO, cutDayCommonBo.getLoanDO(), postMainTermChangeDos);
        mianCutDayResult.setLoanLogDO(pair.getLeft());
        mianCutDayResult.setTermLogDOS(pair.getRight());
    }

    /**
     * 根据子借据更新主借据分期
     *
     * @param cutDayCommonBo        主借据对象
     * @param changeTermNoList 子借据变更期号
     * @return 主借据分期
     */
    private List<TermDO> updateMainTermBySubTerms(CutDayCommonBo cutDayCommonBo, List<Integer> changeTermNoList) {
        Map<String, List<TermDO>> subTemMap = cutDayCommonBo.getSubTemMap();
        Map<Integer, List<TermDO>> subTermMap = subTemMap.values()
                .stream().flatMap(List::stream).collect(Collectors.groupingBy(TermDO::getTermNo));
        // ~ 校验两个分期状态一致
        subTermMap.values().forEach(
                subTermList -> {
                    ExceptionUtils.checkArgument(subTermList.stream().collect(Collectors.groupingBy(TermDO::getTermStatus)).size() == 1,"子分期订单状态必须一致");
                    ExceptionUtils.checkArgument(subTermList.stream().collect(Collectors.groupingBy(TermDO::getOverdueDays)).size() == 1,"子分期逾期天数必须一致");
                    ExceptionUtils.checkArgument(subTermList.stream().collect(Collectors.groupingBy(TermDO::getOverdueStage)).size() == 1,"子分期逾期状态必须一致");
                    ExceptionUtils.checkArgument(subTermList.stream().collect(Collectors.groupingBy(TermDO::getCompensated)).size() == 1,"子分期代偿标必须一致");
                    ExceptionUtils.checkArgument(subTermList.stream().collect(Collectors.groupingBy(TermDO::getOutAccount)).size() == 1,"子分期出账标必须一致");
                }
        );
        return cutDayCommonBo.getTermDOList()
                .stream()
                .peek(thisTerm -> termManager.updateTermDoBySubTermDos(thisTerm, subTermMap.get(thisTerm.getTermNo()), cutDayCommonBo.getBizDate()))
                .filter(termDO -> changeTermNoList.contains(termDO.getTermNo()))
                .collect(Collectors.toList());
    }


}
