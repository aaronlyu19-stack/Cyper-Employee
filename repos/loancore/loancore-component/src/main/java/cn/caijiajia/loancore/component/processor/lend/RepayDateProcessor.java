package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.mapper.DueDateMapper;
import cn.caijiajia.loancore.component.processor.adapter.lend.TermDueDateAdapter;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;
import cn.caijiajia.loancore.function.bo.TermDueDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 放款还款日计算组件
 * 1. 计算还款日期数列表
 * 2. 计算每期计息方式
 * 3. 转换当前分期计划列表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class RepayDateProcessor extends BaseLendProcessor<LendContext> {

    @Autowired
    private TermDueDateAdapter termDueDateAdapter;

    @Override
    protected ExecuteStatus doProcess(LendContext context) {
        // 1.计算还款日期数列表
        final List<TermDueDate> termDueDates = termDueDateAdapter.calculateTermDueDate(context);
        // 2.转换当前分期计划列表
        final List<TermWihBigDecimalBO> currentTermList = DueDateMapper.INSTANCE.convertCurrentTermList(termDueDates);
        // 3.首期是否按日计息
        boolean flag = termDueDateAdapter.calculateFirstTermInterestType(context, termDueDates);
        context.setCurrentTermList(currentTermList);
        context.setFirstCalcInterestByDay(flag);
        return ExecuteStatus.CONTINUE;
    }

}
