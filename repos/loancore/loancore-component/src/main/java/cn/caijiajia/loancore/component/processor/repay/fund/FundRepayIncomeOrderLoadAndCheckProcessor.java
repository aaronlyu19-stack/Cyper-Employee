package cn.caijiajia.loancore.component.processor.repay.fund;

import cn.caijiajia.loancore.common.type.DeductType;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.OrderStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.manager.OrderFundManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 入账场景加载还款订单
 * 根据入参订单号和分期号,加载明细
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class FundRepayIncomeOrderLoadAndCheckProcessor extends BaseRepayProcessor<RepayIncomeContext> {

    public static final List<DeductType> NO_CHECK_PARENT_ORDER = Lists.newArrayList(DeductType.BUYBACK_REPAY, DeductType.COMPENSATION_REPAY);
    @Autowired
    private FundLoanQueryService fundLoanQueryService;
    @Autowired
    private TermFundQueryService termFundQueryService;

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

        // 父锁单流水
        chackParentOrder(repayBO);
        // 加载订单和分期
        final Map<String, LoanBO> loanMap = fundLoanQueryService.loadLoanMapByRepay(uid, repayLoanBOList);
        final Map<String, List<TermBO>> allTermMap = termFundQueryService.loadTermMapByRepay(uid, repayLoanBOList);
        // 更新还款申请分期号
        this.setRepayTermNo(repayLoanBOList, allTermMap);
        // 还款参数校验
        RepayUtilService.repayCommonCheck(loanMap, allTermMap, repayBO);
        // 深拷贝当前分期
        final Map<String, List<TermBO>> currentTermMap = LoanQueryMapper.INSTANCE.snapshotTermMap(allTermMap);
        // 设置上下文对象
        context.setLoanMap(loanMap).setTermMap(allTermMap).setCurrentTermMap(currentTermMap);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 父锁单流水
     *
     * @param repayBO 还款对象
     */
    private void chackParentOrder(RepayBO repayBO) {
        // 代偿、回购场景不校验
        if (NO_CHECK_PARENT_ORDER.contains(repayBO.getDeductType())) {
            return;
        }
        OrderFundDO parentOrder = this.checkLockOrders(repayBO);

        repayBO.setRepayDay(parentOrder.getSetupDate());
        repayBO.setDeductType(parentOrder.getOrderType().deductType());
    }

    public OrderFundDO checkLockOrders(RepayBO repayBO) {
        String repaySerialNo = repayBO.getRepaySerialNo();
        // 加载还款流水
        List<OrderFundDO> orderFundList = fundLoanQueryService.findOrderListByOrigOrderId(repayBO.getUid(), repaySerialNo);
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderFundList), ErrorResponseEnum.REPAY_LOCK_DATA_ERROR, repaySerialNo);
        // 锁单校验
        OrderFundDO parentOrderFund = OrderFundManager.findParentOrder(orderFundList);
        ExceptionUtils.checkArgumentWithExtraMsg(OrderStatus.S != parentOrderFund.getOrderStatus(), ErrorResponseEnum.REPAY_LOCK_DATA_ERROR, repaySerialNo);
        // 重复入账校验
        OrderFundManager.checkRepeatIncome(repayBO.getRepayDeductList(), orderFundList);
        // 锁分期校验
        checkLockTerms(orderFundList, repaySerialNo, repayBO.getRepayLoanList());
        return parentOrderFund;
    }

    private static void checkLockTerms(List<OrderFundDO> orderFundList, String repaySerialNo, List<RepayLoanBO> repayLoanBOList) {
        // 锁单流水 按订单号分组
        Map<String, OrderFundDO> lockOrdeFundrMap = OrderFundManager.findLockOrderMap(orderFundList);
        ExceptionUtils.checkArgumentWithExtraMsg(MapUtils.isNotEmpty(lockOrdeFundrMap), ErrorResponseEnum.REPAY_LOCK_DATA_ERROR, repaySerialNo);
        repayLoanBOList.forEach(repayLoanBO -> {
            OrderFundDO lockOrderFund = lockOrdeFundrMap.get(repayLoanBO.getBillNo());
            ExceptionUtils.checkNotNull(lockOrderFund, ErrorResponseEnum.REPAY_LOCK_DATA_ERROR, String.format("还款流水:%s, 订单号%s, 未锁单", repaySerialNo, repayLoanBO.getBillNo()));
            List<String> lockTerms = OrderFundManager.findLockTermList(lockOrderFund);
            List<String> unLockTerms = repayLoanBO.getRepayTermList().stream().map(RepayTermBO::getTermId).filter(termId -> !lockTerms.contains(termId)).collect(Collectors.toList());
            ExceptionUtils.checkArgument(CollectionUtils.isEmpty(unLockTerms), ErrorResponseEnum.REPAY_TERM_NOT_LOCK, String.format("还款流水:%s, 订单号%s, 分期号%s未锁单", repaySerialNo, repayLoanBO.getBillNo(), unLockTerms));
        });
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
