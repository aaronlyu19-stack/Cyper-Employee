package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.mapper.PrincipalAndInterestMapper;
import cn.caijiajia.loancore.component.processor.adapter.lend.TermPrincipalAndInterestAdapter;
import cn.caijiajia.loancore.component.processor.lend.context.LendContext;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * <pre>
 * 放款本息计算组件
 * 1. 计算本息还款计划列表
 * 2. 更新当前分期计划列表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class PrincipalInterestProcessor extends BaseLendProcessor<LendContext> {

    @Autowired
    private TermPrincipalAndInterestAdapter termPrincipalAndInterestAdapter;

    @Override
    protected ExecuteStatus doProcess(LendContext context) {
        final List<TermWihBigDecimalBO> termList = ObjectUtil.getWithoutNull(context.getCurrentTermList());
        // 1. 计算本息还款计划列表
        final List<TermPrincipalInterest> termPrincipalInterestList = termPrincipalAndInterestAdapter.calculateTermPrincipalAndInterest(context);
        final Map<Integer, TermPrincipalInterest> termPrincipalInterestMap = ClsCollectionUtil.toMap(termPrincipalInterestList, TermPrincipalInterest::getTermNo, Function.identity());
        // 2. 更新当前分期计划列表
        termList.forEach(term -> PrincipalAndInterestMapper.INSTANCE.updateTermPrincipalAndInterest(termPrincipalInterestMap.get(term.getTermNo()), term));
        context.setCurrentTermList(termList);
        return ExecuteStatus.CONTINUE;
    }
}
