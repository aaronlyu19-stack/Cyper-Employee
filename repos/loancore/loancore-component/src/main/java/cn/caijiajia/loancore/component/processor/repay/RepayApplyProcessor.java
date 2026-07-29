package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.resp.RepayApplyResp;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.manager.OrderManager;
import cn.caijiajia.loancore.component.processor.repay.context.RepayApplyContext;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款申请业务流程
 * 1.保存锁单记录
 * 2.更新分期pay_flag字段
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class RepayApplyProcessor extends BaseRepayProcessor<RepayApplyContext> {

    @Autowired
    private OrderManager orderManager;
    @Autowired
    @Setter
    private TermQueryService termQueryService;
    @Autowired
    private RepayRepositoryProxy repayRepositoryProxy;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExecuteStatus doProcess(RepayApplyContext context) {
        final RepayBO repayBO = context.getRepayBO();
        final Map<String, LoanBO> loanMap = context.getLoanMap();
        final List<RepayLoanBO> repayLoanList = repayBO.getRepayLoanList();
        // 保存锁单记录
        final List<OrderDO> orderList = repayLoanList.stream()
                .map(repayLoanBO -> orderManager.newRepayApplyOrder(repayBO, repayLoanBO, loanMap.get(repayLoanBO.getBillNo()), repayBO.getRechargeRepayTime() != null ? DateUtil.toLocalDateTime(repayBO.getRechargeRepayTime()) : context.getBusinessDateTime(), context.getOrg()))
                .collect(Collectors.toList());
        //保存父订单
        final OrderDO orderDO = orderManager.newRepayOrderParent(repayBO, context.getBusinessDateTime(), context.getOrg());
        orderDO.setCustId(orderList.get(0).getCustId());
        orderDO.setProductCd(orderList.get(0).getProductCd());
        orderList.add(orderDO);
        // 更新分期pay_flag
        final String uid = repayBO.getUid();
        final List<String> repayBillNoList = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        final List<String> repayTermIdList = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream).map(RepayTermBO::getTermId).distinct().collect(Collectors.toList());
        final List<TermDO> termList = termQueryService.findTerm(uid, repayBillNoList, repayTermIdList);
        termList.forEach(t -> t.setPayFlag(Indicator.Y));

        // 持久化到数据库
        repayRepositoryProxy.repayApply(new RepayDTO()
                .setRepaySerialNo(repayBO.getRepaySerialNo())
                .setOrderList(orderList)
                .setTermList(termList));

        // 构建响应
        final RepayApplyResp repayApplyResp = orderManager.buildRepayApplyResp(repayBO.getRepaySerialNo(),
                orderList.stream().filter(order -> StringUtils.isNotBlank(order.getBillNo())).collect(Collectors.groupingBy(OrderDO::getBillNo)), false);
        context.setResult(repayApplyResp);
        return ExecuteStatus.CONTINUE;
    }
}
