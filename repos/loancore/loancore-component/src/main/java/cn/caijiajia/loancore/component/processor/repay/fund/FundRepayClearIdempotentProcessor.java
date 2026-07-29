package cn.caijiajia.loancore.component.processor.repay.fund;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.RepayClearResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.OrderBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.mapper.OrderQueryMapper;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayClearContext;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款解锁幂等检查组件
 * 1.检查还款流水号是否重复,如果重复构建幂等响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class FundRepayClearIdempotentProcessor extends BaseRepayProcessor<RepayClearContext> {

    @Autowired
    private FundLoanQueryService fundLoanQueryService;

    @Override
    protected ExecuteStatus doProcess(RepayClearContext context) {
        final RepayBO repayBO = ObjectUtil.getWithoutNull(context.getRepayBO(), "还款业务对象不能为空");
        // 还款流水号查询
        final List<OrderFundDO> orderFundList = fundLoanQueryService.findOrderListByOrigOrderId(repayBO.getUid(), repayBO.getRepaySerialNo());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(orderFundList), ErrorResponseEnum.REPAY_APPLY_NULL, repayBO.getRepaySerialNo());

        // 幂等检查
        final List<OrderBO> processingOrderList = orderFundList.stream()
                .filter(orderDO -> !orderDO.getOrderStatus().isEnd())
                .map(OrderQueryMapper.INSTANCE::convertOrderBO)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(processingOrderList)) {
            context.setResult(BaseResp.newSuccessResp(new RepayClearResp()));
            return ExecuteStatus.STOP;
        }

        final Map<String, List<OrderBO>> orderMap = processingOrderList.stream().collect(Collectors.groupingBy(OrderBO::getOrderId));
        context.setOrderMap(orderMap);

        // 加载订单信息, 用于后续加载订单配置
        final List<String> billNoList = processingOrderList.stream().map(OrderBO::getBillNo).distinct().collect(Collectors.toList());
        final Map<String, LoanBO> loanMap = fundLoanQueryService.loadLoanMap(repayBO.getUid(), billNoList);
        context.setLoanMap(loanMap);
        return ExecuteStatus.CONTINUE;
    }


}
