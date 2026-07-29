package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.RepayClearResp;
import cn.caijiajia.loancore.common.resp.RepayLockTerm;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.manager.OrderManager;
import cn.caijiajia.loancore.component.processor.repay.context.RepayClearContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款申请业务流程
 * 1.更新锁单记录
 * 2.更新分期pay_flag字段
 * 3.补罚息
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class RepayClearProcessor extends BaseRepayProcessor<RepayClearContext> {

    @Autowired
    private OrderManager orderManager;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private RepayRepositoryProxy repayRepositoryProxy;
    @Autowired
    private LoanQueryService loanQueryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExecuteStatus doProcess(RepayClearContext context) {
        final RepayBO repayBO = context.getRepayBO();
        // 更新订单交易记录状态
        final List<String> orderIdList = new ArrayList<>(context.getOrderMap().keySet());
        final List<OrderDO> orderList = loanQueryService.findOrderListByOrderId(repayBO.getUid(), repayBO.getRepaySerialNo(), orderIdList);
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayBO.getRepaySerialNo());
        orderList.forEach(orderDO -> {
            orderDO.setOrderStatus(OrderStatus.S);
            orderDO.setPostingFlag(PostingFlag.F00);
        });
        final Map<String, List<OrderDO>> orderMap = orderList.stream()
                .filter(orderDO -> StringUtils.isNotBlank(orderDO.getBillNo())).collect(Collectors.groupingBy(OrderDO::getBillNo));

        // 更新分期支付状态
        final List<String> billNoList = orderMap.values().stream().flatMap(List::stream).map(OrderDO::getBillNo).distinct().collect(Collectors.toList());
        final List<String> repayTermIdList = orderList.stream()
                .map(OrderDO::getLockTermDetails)
                .map(orderManager::parseLockTermDetails)
                .flatMap(List::stream)
                .map(RepayLockTerm::getTermId)
                .distinct().collect(Collectors.toList());
        final List<TermDO> termList = termQueryService.findTerm(repayBO.getUid(), billNoList, repayTermIdList);
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termList), ErrorResponseEnum.REPAY_APPLY_TERM_NULL, repayBO.getRepaySerialNo());
        termList.forEach(termDO -> termDO.setPayFlag(Indicator.N));
        final List<LoanDO> loanList = loanQueryService.findLoan(repayBO.getUid(), billNoList);
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(loanList), ErrorResponseEnum.REPAY_APPLY_LOAN_NULL, repayBO.getRepaySerialNo());

        // 持久化到数据库
        repayRepositoryProxy.repayClear(new RepayDTO()
                .setRepaySerialNo(repayBO.getRepaySerialNo())
                .setOrderList(orderList)
                .setLoanList(loanList)
                .setTermList(termList));

        context.setResult(BaseResp.newSuccessResp(new RepayClearResp()));
        return ExecuteStatus.CONTINUE;
    }

}
