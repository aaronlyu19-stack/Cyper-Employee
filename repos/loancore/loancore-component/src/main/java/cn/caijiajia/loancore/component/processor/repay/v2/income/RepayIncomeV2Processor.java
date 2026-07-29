package cn.caijiajia.loancore.component.processor.repay.v2.income;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;
import cn.caijiajia.loancore.dal.dao.domain.SubTermLogDO;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import cn.caijiajia.loancore.repository.dto.SubRepayDTO;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * desc:还款入账信息数据库处理
 *
 * @author 1+7
 * @date 2025/5/20 3:37 PM
 */
@Component
public class RepayIncomeV2Processor extends BaseRepayProcessor<RepayIncomeContextV2> {
    @Autowired
    private RepayRepositoryProxy repayRepositoryProxy;
    @Autowired
    private RepayMapperProxy repayMapperProxy;

    @Override
    protected ExecuteStatus doProcess(RepayIncomeContextV2 contextV2) {
        // 子借据数据预处理
        List<SubTermLogDO> subTermLogDOList = Lists.newArrayList();
        List<SubLoanDO> subLoanDOS = Lists.newArrayList();
        if (contextV2.getSubRepayDTO() != null) {
            subDataPreHandle(contextV2.getSubRepayDTO(), contextV2.getRepayDTO(), contextV2.getBillNoGroupBySub());
            subLoanDOS = contextV2.getSubRepayDTO().getLoanList();
            subTermLogDOList = contextV2.getSubRepayDTO().getTermLogList();
        }
        // 还款入账数据库操作
        repayRepositoryProxy.repayIncome(contextV2.getRepayDTO(), contextV2.getSubRepayDTO());

        // 接口响应封装
        contextV2.setRepayIncomeLoanMap(repayMapperProxy.convertRepayIncomeDetail(contextV2.getRepayBO().getUid(),
                contextV2.getRepayDTO().getTermLogList(), subLoanDOS, subTermLogDOList));
        return ExecuteStatus.STOP;
    }

    private static void subDataPreHandle(SubRepayDTO subRepayDTO, RepayDTO repayDTO, Map<String, String> billNoGroupBySub) {
        // 主借据号赋值
        subRepayDTO.getLoanList().forEach(loan-> loan.setMainBillNo(billNoGroupBySub.get(loan.getSubBillNo())));
        subRepayDTO.getTermList().forEach(term-> term.setMainBillNo(billNoGroupBySub.get(term.getSubBillNo())));
    }
}
