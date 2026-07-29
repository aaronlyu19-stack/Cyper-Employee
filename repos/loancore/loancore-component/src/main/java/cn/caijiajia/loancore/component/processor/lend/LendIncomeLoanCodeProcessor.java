package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 生成借款事件账务码
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class LendIncomeLoanCodeProcessor extends BaseLendProcessor<LendIncomeContext> {

    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;

    @Override
    public ExecuteStatus doProcess(LendIncomeContext context) {
        // 生成termId
        final LoanBO loan = context.getLoan();
        context.getCurrentTermList().forEach(term -> term.setTermId(termManager.generateTermId(loan.getBillNo(), loan.getLoanTerm(), term.getTermNo())));

        // 全部的账务码配置
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        // 生成借款事件账务码列表
        final Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = context.getLoanEventMappingConfigMap();
        final List<LoanCodeDO> accountingCodeList = this.generateLoanCode(context, loanEventMappingConfigMap, loanCodeConfigMap);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(accountingCodeList), ErrorResponseEnum.ACCOUNTING_CODE_NULL, "借款事件账务码列表为空");
        context.setLendLoanCodeList(accountingCodeList);
        context.setLoanCodeConfigMap(loanCodeConfigMap);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 构建放款事件账务码
     *
     * @param context
     * @return
     */
    private List<LoanCodeDO> generateLoanCode(LendIncomeContext context, Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap) {
        final LoanBO loan = ObjectUtil.getWithoutNull(context.getLoan());
        final List<TermWihBigDecimalBO> currentTermList = ObjectUtil.getWithoutNull(context.getCurrentTermList());
        LoanCodeInputBO accountingCodeInput = new LoanCodeInputBO();
        accountingCodeInput.setBizSerial(loan.getExBizOrderId());
        accountingCodeInput.setUid(loan.getUid());

        accountingCodeInput.setTransDate(context.getRechargeWithdrawDate() != null ? context.getRechargeWithdrawDate() : loan.getWithdrawDate().atStartOfDay());
        accountingCodeInput.setIncomeDate(LocalDateTime.now());
        accountingCodeInput.setLoanEventEnum(loanEventEnum());
        accountingCodeInput.setLoanEventMappingConfig(loanEventMappingConfigMap.get(loanEventEnum()));
        accountingCodeInput.setLoanCodeConfigMap(loanCodeConfigMap);
        // 账务事件变更明细
        accountingCodeInput.setLoanChangeBO(this.buildNewLoanChangeBO(loan, currentTermList));
        // 生成账务码
        LoanCodeGenerateService accountingCodeService = new LoanCodeGenerateService();
        return accountingCodeService.loanCode(accountingCodeInput).stream()
                .peek(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.NORMAL.name())).collect(Collectors.toList());
    }

    /**
     * 构建新增订单变更明细
     *
     * @param loan 借款对象
     * @param currentTermList 当前期列表
     * @return LoanChangeBO
     */
    private LoanChangeBO buildNewLoanChangeBO(LoanBO loan, List<TermWihBigDecimalBO> currentTermList) {
        LoanChangeBO loanChangeBO = new LoanChangeBO();
        loanChangeBO.setBillNo(loan.getBillNo());
        loanChangeBO.setAssetId(loan.getAssetId());
        loanChangeBO.setChannel(loan.getChannel());
        loanChangeBO.setProductCd(loan.getProductCd());
        loanChangeBO.setPreCutDayExceedStatus(OverDueStage.M0.name());
        loanChangeBO.setPostCutDayExceedStatus(OverDueStage.M0.name());
        List<TermBO> termBOS = LoanAmtReflectionUtil.termBOFormat(loan.getWithdrawAmt(), currentTermList);
        // 转换分期余额类型
        final List<TermChangeBO> termChangeBOList = termBOS.stream().map(termBO ->this.buildNewTermChangeBO(termBO, loan))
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
    private TermChangeBO buildNewTermChangeBO(TermBO term,LoanBO loanBO) {
        TermChangeBO termChangeBO = new TermChangeBO();
        termChangeBO.setTermNo(term.getTermNo());
        termChangeBO.setTermId(term.getTermId());
        termChangeBO.setPostOwnedOrg(loanBO.getBank());

        // 转换分期余额成分
        final Map<TermComponentType, Map<ComponentAmountType, AmountBO>> termComponentTypeMapMap = LoanAmtReflectionUtil.termBo2ComponentMap(term);
        if (!termComponentTypeMapMap.isEmpty()) {
            final List<TermComponentChangeBO> termComponentChangeBOList = termComponentTypeMapMap.entrySet().stream()
                    .map(entry -> entry.getValue().entrySet().stream().map(amountMap -> TermComponentChangeBO.builder()
                            .termComponentType(entry.getKey())
                            .amountBO(amountMap.getValue())
                            .componentAmountType(amountMap.getKey())
                            .build()).collect(Collectors.toList())).flatMap(List::stream).collect(Collectors.toList());
            termChangeBO.setTermComponentChangeBOS(termComponentChangeBOList);
        }
        return termChangeBO;
    }

    protected LoanEventEnum loanEventEnum() {
        return LoanEventEnum.CREATION;
    }


}