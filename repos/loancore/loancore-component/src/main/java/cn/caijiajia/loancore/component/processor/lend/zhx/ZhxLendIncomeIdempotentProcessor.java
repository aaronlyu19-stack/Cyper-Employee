package cn.caijiajia.loancore.component.processor.lend.zhx;

import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 放款入账幂等检查组件
 * 检查放款流水号是否重复,如果重复构建幂等响应
 * 1.按借款流水号查询,如果存在,构建幂等响应
 * 2.如果借款流水号不存在,但订单号已放款,校验错误
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class ZhxLendIncomeIdempotentProcessor extends BaseLendProcessor<LendIncomeContext> {

    @Autowired
    private LoanQueryService loanQueryService;

    @Override
    protected ExecuteStatus doProcess(LendIncomeContext context) {
        final LoanBO loanBO = ObjectUtil.getWithoutNull(context.getLoan());
        final String uid = loanBO.getUid();
        final String exBizOrderId = loanBO.getExBizOrderId();
        final String billNo = loanBO.getBillNo();
        // 按借款流水号查询,如果存在,构建幂等响应
        final LoanDO loanByUidAndExtBizOrderId = loanQueryService.findLoanByUidAndExtBizOrderId(uid, exBizOrderId);
        if (loanByUidAndExtBizOrderId != null) {
            final LendIncomeResp lendIncomeResp = BaseResp.newSuccessResp(new LendIncomeResp())
                    .setLendStatus(loanByUidAndExtBizOrderId.getLoanStatus().name())
                    .setBillNo(loanByUidAndExtBizOrderId.getBillNo())
                    .setExtBizOrderId(loanByUidAndExtBizOrderId.getExBizOrderId());
            context.setResult(lendIncomeResp);
            return ExecuteStatus.STOP;
        }
        // 如果借款流水号不存在,但订单号已放款,校验错误
        final LoanDO loanByUidAndBillNo = loanQueryService.findLoan(uid, billNo);
        ExceptionUtils.checkArgument(loanByUidAndBillNo == null, ErrorResponseEnum.LEND_ORDER_HAS_EXIST);

        return ExecuteStatus.CONTINUE;
    }

}
