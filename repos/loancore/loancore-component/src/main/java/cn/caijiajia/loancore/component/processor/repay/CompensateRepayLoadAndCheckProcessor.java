package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 * 代偿入账加载订单信息
 * 根据入参订单号和分期号,加载明细
 * </pre>
 */
@Component
public class CompensateRepayLoadAndCheckProcessor extends BaseRepayProcessor<RepayIncomeContext> {

    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContext context) {
        final RepayBO repayBO = context.getRepayBO();
        final String uid = repayBO.getUid();
        final String repaySerialNo = repayBO.getRepaySerialNo();
        List<RepayLoanBO> repayLoanBOList = repayBO.getRepayLoanList();
        // 基本参数校验
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(repayLoanBOList), String.format("还款流水:%s, 还款明细不能为空", repaySerialNo));
        final List<String> termIdList = repayLoanBOList.stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream).map(RepayTermBO::getTermId).distinct().collect(Collectors.toList());
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(repayLoanBOList) && CollectionUtils.isNotEmpty(termIdList), String.format("还款流水:%s, 订单号和分期号不能为空", repaySerialNo));

        // 加载订单和分期
        final Map<String, LoanBO> loanMap = loanQueryService.loadLoanMapByRepay(uid, repayLoanBOList);
        final Map<String, List<TermBO>> allTermMap = termQueryService.loadTermMapByRepay(uid, repayLoanBOList);

        //打代偿标
        Map<String, RepayLoanBO> repayLoanBOMap = repayLoanBOList.stream().collect(Collectors.toMap(RepayLoanBO::getBillNo, Function.identity()));
        for (RepayLoanBO loanBO : repayLoanBOMap.values()) {
            Set<String> repayTermIds = loanBO.getRepayTermList().stream().map(RepayTermBO::getTermId).collect(Collectors.toSet());
            List<TermBO> termBOS = allTermMap.get(loanBO.getBillNo());
            for (String termId : repayTermIds) {
                Optional<TermBO> first = termBOS.stream().filter(term -> term.getTermId().equals(termId)).findFirst();
                ExceptionUtils.checkArgument(first.get().getCompensated() == CompensateStatus.P, String.format("分期：%s 状态不正确 %s，无法代偿", termId, first.get().getCompensated()));
                first.get().setCompensated(CompensateStatus.N);// 代偿状态重新更新为N，防止脏数据
            }
        }
        // 还款参数校验
        RepayUtilService.repayCommonCheck(loanMap, allTermMap, repayBO);
        // 深拷贝当前分期
        final Map<String, List<TermBO>> currentTermMap = LoanQueryMapper.INSTANCE.snapshotTermMap(allTermMap);
        // 更新还款申请分期号
        this.setRepayTermNo(repayLoanBOList, allTermMap);
        // 设置上下文对象
        context.setLoanMap(loanMap).setTermMap(allTermMap).setCurrentTermMap(currentTermMap);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 更新还款申请分期号
     *
     * @param repayLoanBOList
     * @param termMap
     */
    private void setRepayTermNo(List<RepayLoanBO> repayLoanBOList, Map<String, List<TermBO>> termMap) {
        final List<TermBO> termBOList = termMap.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        final Map<String, TermBO> termIdMap = ClsCollectionUtil.toMap(termBOList, TermBO::getTermId);
        repayLoanBOList.stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream)
                .forEach(repayTermBO -> repayTermBO.setTermNo(termIdMap.get(repayTermBO.getTermId()).getTermNo()));
    }

}
