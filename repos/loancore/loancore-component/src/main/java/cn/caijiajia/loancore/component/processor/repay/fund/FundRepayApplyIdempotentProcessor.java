package cn.caijiajia.loancore.component.processor.repay.fund;

import cn.caijiajia.loancore.common.resp.RepayApplyResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.OrderStatus;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.manager.OrderFundManager;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayApplyContext;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 资金账-还款申请幂等检查组件
 * 1.检查还款流水号是否重复,如果重复构建幂等响应
 * 2.订单在途校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class FundRepayApplyIdempotentProcessor extends BaseRepayProcessor<RepayApplyContext> {

    @Autowired
    private FundLoanQueryService fundLoanQueryService;
    @Autowired
    private OrderFundManager orderFundManager;

    @Override
    protected ExecuteStatus doProcess(RepayApplyContext context) {
        final RepayBO repayBO = ObjectUtil.getWithoutNull(context.getRepayBO(), "还款业务对象不能为空");
        // 还款流水号幂等检查
        final List<OrderFundDO> orderList = fundLoanQueryService.findOrderListByOrigOrderId(repayBO.getUid(), repayBO.getRepaySerialNo());

        // 重复请求校验
        orderList.forEach(orderDO -> ExceptionUtils.checkArgumentWithExtraMsg(OrderStatus.S != orderDO.getOrderStatus(),
                ErrorResponseEnum.REPAY_LOCK_DATA_ERROR, repayBO.getRepaySerialNo()));

        if (CollectionUtils.isNotEmpty(orderList)) {
            // 幂等处理
            final Map<String, List<OrderFundDO>> orderMap = orderList.stream()
                    .filter(orderDO -> StringUtils.isNotBlank(orderDO.getBillNo()))
                    .collect(Collectors.groupingBy(OrderFundDO::getBillNo));
            if (MapUtils.isNotEmpty(orderMap)) {
                final RepayApplyResp repayApplyResp = orderFundManager.buildRepayApplyResp(repayBO.getRepaySerialNo(), orderMap, true);
                context.setResult(repayApplyResp);
                return ExecuteStatus.STOP;
            }
        }
        // 用户在途校验
        final List<String> billNoList = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        orderFundManager.checkLoanJourney(repayBO.getUid(), billNoList);
        return ExecuteStatus.CONTINUE;
    }


}
