package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermTagBo;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.manager.OrderManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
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
public class RepayIncomeOrderLoadAndCheckProcessor extends BaseRepayProcessor<RepayIncomeContext> {

    public static final List<LoanEventEnum> NO_CHECK_PARENT_ORDER = Lists.newArrayList(LoanEventEnum.REPAY_COMPENSATE, LoanEventEnum.BUYBACK);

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
        // 校验父锁单流水
        checkParentOrder(repayBO);
        // 加载订单和分期
        List<String> billNoList = repayLoanBOList.stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        final Map<String, LoanBO> loanMap = loanQueryService.loadLoanMapByRepay(uid, repayLoanBOList);
        final Map<String, List<TermBO>> allTermMap = termQueryService.loadTermMapByRepay(uid, repayLoanBOList);
        // 加载分期标签
        Map<String, List<TermTagBo>> termTagMap = termQueryService.loadTermTagMap(uid, billNoList);
        // 更新还款申请分期号
        this.setRepayTermNo(repayLoanBOList, allTermMap);
        // 回购代偿等特殊场景处理
        extraHandle(repayLoanBOList, allTermMap);
        // 还款参数校验
        RepayUtilService.repayCommonCheck(loanMap, allTermMap, repayBO);
        // 深拷贝当前分期
        final Map<String, List<TermBO>> currentTermMap = LoanQueryMapper.INSTANCE.snapshotTermMap(allTermMap);
        // 设置上下文对象
        context.setLoanMap(loanMap)
                .setTermMap(allTermMap)
                .setCurrentTermMap(currentTermMap)
                .setTermTagMap(termTagMap);
        return ExecuteStatus.CONTINUE;
    }

    private static void extraHandle(List<RepayLoanBO> repayLoanBOList, Map<String, List<TermBO>> allTermMap) {
        repayLoanBOList.forEach(loanBO -> loanBO.getRepayTermList().forEach(repayTermBO -> {
            TermBO termBO = allTermMap.get(loanBO.getBillNo()).stream().filter(term -> repayTermBO.getTermId().equals(term.getTermId())).findFirst().orElseThrow(() -> new IllegalArgumentException("对应的订单号和分期号有误"));
            if (termBO.getCompensated() == CompensateStatus.P) {
                termBO.setCompensated(CompensateStatus.N);// 代偿状态重新更新为N，防止脏数据
            }
            if (termBO.getBuyback() == BuybackStatus.P) {
                termBO.setBuyback(BuybackStatus.N);// 回购状态重新更新为N，防止脏数据
            }
        }));
    }

    private void checkParentOrder(RepayBO repayBO) {
        // 代偿、回购场景不校验
        if (NO_CHECK_PARENT_ORDER.contains(repayBO.getLoanEventEnum())) {
            return;
        }
        // 父锁单流水
        OrderDO parentOrder = checkLockOrders(repayBO);
        repayBO.setRepayDay(parentOrder.getSetupDate());
        repayBO.setDeductType(parentOrder.getOrderType().deductType());
    }

    /**
     * 锁单流水
     *
     * @param repayBO 还款对象
     * @return 父锁单流水
     */
    public OrderDO checkLockOrders(RepayBO repayBO) {
        String repaySerialNo = repayBO.getRepaySerialNo();
        // 加载还款流水
        List<OrderDO> orderList = loanQueryService.findOrderListByOrigOrderId(repayBO.getUid(), repaySerialNo);
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderList), ErrorResponseEnum.REPAY_LOCK_DATA_ERROR, repaySerialNo);
        // 锁单校验
        OrderDO parentOrder = OrderManager.findParentOrder(orderList);
        ExceptionUtils.checkArgumentWithExtraMsg(OrderStatus.S != parentOrder.getOrderStatus(), ErrorResponseEnum.REPAY_LOCK_DATA_ERROR, repaySerialNo);
        // 重复入账校验
        checkRepeatIncome(repayBO.getRepayDeductList(), repayBO.getUid());
        // 锁分期校验
        checkLockTerms(orderList, repaySerialNo, repayBO.getRepayLoanList());
        return parentOrder;
    }

    private static void checkLockTerms(List<OrderDO> orderList, String repaySerialNo, List<RepayLoanBO> repayLoanBOList) {
        // 锁单流水 按订单号分组
        Map<String, OrderDO> lockOrderMap = OrderManager.findLockOrderMap(orderList);
        ExceptionUtils.checkArgumentWithExtraMsg(MapUtils.isNotEmpty(lockOrderMap), ErrorResponseEnum.REPAY_LOCK_DATA_ERROR, repaySerialNo);
        repayLoanBOList.forEach(repayLoanBO -> {
            OrderDO lockOrder = lockOrderMap.get(repayLoanBO.getBillNo());
            ExceptionUtils.checkNotNull(lockOrder, ErrorResponseEnum.REPAY_LOCK_DATA_ERROR, String.format("还款流水:%s, 订单号%s, 未锁单", repaySerialNo, repayLoanBO.getBillNo()));
            List<String> lockTerms = OrderManager.findLockTermList(lockOrder);
            List<String> unLockTerms = repayLoanBO.getRepayTermList().stream().filter(repayTermBO -> !lockTerms.contains(repayTermBO.getTermId())).map(RepayTermBO::getTermId).collect(Collectors.toList());
            ExceptionUtils.checkArgument(CollectionUtils.isEmpty(unLockTerms), ErrorResponseEnum.REPAY_TERM_NOT_LOCK, String.format("还款流水:%s, 订单号%s, 分期号%s未锁单", repaySerialNo, repayLoanBO.getBillNo(), unLockTerms));
        });
    }

    private void checkRepeatIncome(List<RepayDeductBO> repayDeductBOS, String uid) {
        List<String> deductSerials = repayDeductBOS.stream().map(RepayDeductBO::getDeductBizSerialNo).collect(Collectors.toList());
        List<OrderDO> orderList = loanQueryService.findOrderListByExtBizOrderIds(uid, deductSerials);
        List<String> repeatIncomeSerials = orderList.stream().map(OrderDO::getExtBizOrderId).distinct().collect(Collectors.toList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isEmpty(repeatIncomeSerials), ErrorResponseEnum.REPAY_INCOME_REPEAT, repeatIncomeSerials.toString());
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
