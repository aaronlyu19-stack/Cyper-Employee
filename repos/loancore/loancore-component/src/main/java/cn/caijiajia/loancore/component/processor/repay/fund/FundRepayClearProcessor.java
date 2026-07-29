package cn.caijiajia.loancore.component.processor.repay.fund;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.RepayClearResp;
import cn.caijiajia.loancore.common.resp.RepayLockTerm;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.manager.OrderManager;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayClearContext;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.FundRepayRepositoryProxy;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.RepayFundDTO;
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
public class FundRepayClearProcessor extends BaseRepayProcessor<RepayClearContext> {

    @Autowired
    private OrderManager orderManager;
    @Autowired
    private TermFundQueryService termFundQueryService;
    @Autowired
    private FundRepayRepositoryProxy repayRepositoryProxy;
    @Autowired
    private FundLoanQueryService fundLoanQueryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExecuteStatus doProcess(RepayClearContext context) {
        final RepayBO repayBO = context.getRepayBO();
        // 更新订单交易记录状态
        final List<String> orderIdList = new ArrayList<>(context.getOrderMap().keySet());
        final List<OrderFundDO> orderFundList = fundLoanQueryService.findOrderListByOrderId(repayBO.getUid(), repayBO.getRepaySerialNo(), orderIdList);
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderFundList), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, repayBO.getRepaySerialNo());
        orderFundList.forEach(orderDO -> {
            orderDO.setOrderStatus(OrderStatus.S);
            orderDO.setPostingFlag(PostingFlag.F00);
        });
        final Map<String, List<OrderFundDO>> orderMap = orderFundList.stream()
                .filter(orderDO -> StringUtils.isNotBlank(orderDO.getBillNo())).collect(Collectors.groupingBy(OrderFundDO::getBillNo));

        // 更新分期支付状态
        final List<String> billNoList = orderMap.values().stream().flatMap(List::stream).map(OrderFundDO::getBillNo).distinct().collect(Collectors.toList());
        final List<String> repayTermIdList = orderFundList.stream()
                .map(OrderFundDO::getLockTermDetails)
                .map(orderManager::parseLockTermDetails)
                .flatMap(List::stream)
                .map(RepayLockTerm::getTermId)
                .distinct().collect(Collectors.toList());
        final List<TermFundDO> termFundList = termFundQueryService.findTerm(repayBO.getUid(), billNoList, repayTermIdList);
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(termFundList), ErrorResponseEnum.REPAY_APPLY_TERM_NULL, repayBO.getRepaySerialNo());
        termFundList.forEach(termDO -> termDO.setPayFlag(Indicator.N));

        // 持久化到数据库
        repayRepositoryProxy.repayFundClear(new RepayFundDTO()
                .setRepaySerialNo(repayBO.getRepaySerialNo())
                .setOrderFundList(orderFundList)
                .setTermFundList(termFundList));

        context.setResult(BaseResp.newSuccessResp(new RepayClearResp()));
        return ExecuteStatus.CONTINUE;
    }

}
