package cn.caijiajia.loancore.component.processor.repay.fund;

import cn.caijiajia.loancore.common.resp.RepayApplyResp;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.manager.OrderFundManager;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayApplyContext;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.repository.FundRepayRepositoryProxy;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.RepayFundDTO;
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
 * 资金还款申请业务流程
 * 1.保存锁单记录
 * 2.更新分期pay_flag字段
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class FundRepayApplyProcessor extends BaseRepayProcessor<RepayApplyContext> {

    @Autowired
    private OrderFundManager orderFundManager;
    @Autowired
    @Setter
    private TermFundQueryService termFundQueryService;
    @Autowired
    private FundRepayRepositoryProxy repayRepositoryProxy;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExecuteStatus doProcess(RepayApplyContext context) {
        final RepayBO repayBO = context.getRepayBO();
        final Map<String, LoanBO> loanMap = context.getLoanMap();
        final List<RepayLoanBO> repayLoanList = repayBO.getRepayLoanList();
        // 保存锁单记录
        final List<OrderFundDO> orderFundList = repayLoanList.stream()
                .map(repayLoanBO -> orderFundManager.newRepayApplyOrder(repayBO, repayLoanBO, loanMap.get(repayLoanBO.getBillNo()), context.getBusinessDateTime(), context.getOrg()))
                .collect(Collectors.toList());
        //保存父订单
        final OrderFundDO orderFundParent = orderFundManager.newRepayOrderParent(repayBO, context.getBusinessDateTime(), context.getOrg());
        orderFundParent.setCustId(orderFundList.get(0).getCustId());
        orderFundParent.setProductCd(orderFundList.get(0).getProductCd());
        orderFundList.add(orderFundParent);
        // 更新分期pay_flag
        final String uid = repayBO.getUid();
        final List<String> repayBillNoList = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        final List<String> repayTermIdList = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream).map(RepayTermBO::getTermId).distinct().collect(Collectors.toList());
        final List<TermFundDO> termFundList = termFundQueryService.findTerm(uid, repayBillNoList, repayTermIdList);
        termFundList.forEach(t -> t.setPayFlag(Indicator.Y));

        // 持久化到数据库
        repayRepositoryProxy.repayFundApply(new RepayFundDTO()
                .setRepaySerialNo(repayBO.getRepaySerialNo())
                .setOrderFundList(orderFundList)
                .setTermFundList(termFundList));

        // 构建响应
        final RepayApplyResp repayApplyResp = orderFundManager.buildRepayApplyResp(repayBO.getRepaySerialNo(),
                orderFundList.stream().filter(order -> StringUtils.isNotBlank(order.getBillNo())).collect(Collectors.groupingBy(OrderFundDO::getBillNo)), false);
        context.setResult(repayApplyResp);
        return ExecuteStatus.CONTINUE;
    }
}
