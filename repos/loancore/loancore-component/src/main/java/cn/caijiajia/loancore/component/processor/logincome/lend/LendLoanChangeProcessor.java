package cn.caijiajia.loancore.component.processor.logincome.lend;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.mapper.LendMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 放款流程构建账务码输入Processor
 *
 * @author wangzhicheng
 **/
@Component
public class LendLoanChangeProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private TermManager termManager;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        LoanBO loanBO = LendMapper.INSTANCE.convertLoanBO(context);
        context.getTermLog().forEach(termLogDTO ->
                termLogDTO.setTermId(termManager.generateTermId(
                        loanBO.getBillNo(),
                        loanBO.getLoanTerm(),
                        termLogDTO.getTermNo()
                )));
        LoanChangeBO loanChangeBO = buildNewLoanChangeBO(
                loanBO,
                LendMapper.INSTANCE.convertTermWihBigDecimalBOList(context.getTermLog())
        );
        context.setLoanBO(loanBO);
        context.setLoanChangeBO(loanChangeBO);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 构建新增借款变更明细
     *
     * @param loan 借款对象
     * @param currentTermList 当前分期列表
     * @return 借款变更明细
     */
    private LoanChangeBO buildNewLoanChangeBO(LoanBO loan,
                                              List<TermWihBigDecimalBO> currentTermList) {
        LoanChangeBO loanChangeBO = new LoanChangeBO();
        loanChangeBO.setBillNo(loan.getBillNo());
        loanChangeBO.setAssetId(loan.getAssetId());
        loanChangeBO.setChannel(loan.getChannel());
        loanChangeBO.setProductCd(loan.getProductCd());
        loanChangeBO.setPreCutDayExceedStatus(OverDueStage.M0.name());
        loanChangeBO.setPostCutDayExceedStatus(OverDueStage.M0.name());
        List<TermBO> termBOS = LoanAmtReflectionUtil.termBOFormat(loan.getWithdrawAmt(), currentTermList);
        // 转换分期余额类型
        final List<TermChangeBO> termChangeBOList = termBOS
                .stream()
                .map(termBO -> this.buildNewTermChangeBO(termBO, loan))
                .collect(Collectors.toList());
        loanChangeBO.setTermChangeBOS(termChangeBOList);
        return loanChangeBO;
    }

    /**
     * 构建新增分期变更明细
     *
     * @param term 分期对象
     * @param loanBO 借款对象
     * @return 分期变更明细
     */
    private TermChangeBO buildNewTermChangeBO(TermBO term, LoanBO loanBO) {
        TermChangeBO termChangeBO = new TermChangeBO();
        termChangeBO.setTermNo(term.getTermNo());
        termChangeBO.setTermId(term.getTermId());
        termChangeBO.setPostOwnedOrg(loanBO.getBank());

        // 转换分期余额成分
        final Map<TermComponentType, Map<ComponentAmountType, AmountBO>> termComponentTypeMapMap = LoanAmtReflectionUtil.termBo2ComponentMap(term);
        if (!termComponentTypeMapMap.isEmpty()) {
            final List<TermComponentChangeBO> termComponentChangeBOList = termComponentTypeMapMap.entrySet()
                    .stream()
                    .map(entry -> entry.getValue()
                            .entrySet()
                            .stream()
                            .map(amountMap ->
                                    TermComponentChangeBO.builder()
                                            .termComponentType(entry.getKey())
                                            .amountBO(amountMap.getValue())
                                            .componentAmountType(amountMap.getKey())
                                            .build())
                            .collect(Collectors.toList()))
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
            termChangeBO.setTermComponentChangeBOS(termComponentChangeBOList);
        }
        return termChangeBO;
    }
}
