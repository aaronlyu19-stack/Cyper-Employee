package cn.caijiajia.loancore.component.service.loancode;

import cn.caijiajia.loancore.common.bean.LoanAmountDefinitionData;
import cn.caijiajia.loancore.common.bean.TermAmountDefinitionData;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.loancode.LoanFundWithCode;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.enums.TransAttribute;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * desc: 账务码处理类
 *
 * @author 1+7
 * @date 2024/8/19 5:38 PM
 */
@Component
public class LoanCodeOperationService {

    @Autowired
    private Configs configs;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanCheckManager loanCheckManager;

    /**
     * 基于TC更新业务对象
     *
     * @param loanFundWithCode 资金账务入账对象
     */
    public void updateLoanFundByLoanCode(LoanFundWithCode loanFundWithCode) {
        Map<Long, LoanCodeConfigDO> loanCodeConfigMap = loanFundWithCode.getLoanCodeConfigMap().entrySet().stream()
                .flatMap(entry -> entry.getValue().stream())
                .collect(Collectors.toMap(LoanCodeConfigDO::getId, Function.identity()));
        // 过滤虚TC
        List<LoanCodeDO> actualCodeList = loanFundWithCode.getLoanCodeDOS().stream()
                .filter(loanCodeDO -> TransAttribute.VIRTUAL != loanCodeConfigMap.get(loanCodeDO.getLoanCodeConfigId()).getTransAttribute())
                .collect(Collectors.toList());
        // 变更后分期数据
        final Map<String, List<LoanCodeDO>> loanCodeTermMap = actualCodeList.stream().collect(Collectors.groupingBy(LoanCodeDO::getTermId));
        loanFundWithCode.getTermFundList().forEach(term -> {
            List<LoanCodeDO> loanCodeList = loanCodeTermMap.get(term.getTermId());
            if (CollectionUtils.isNotEmpty(loanCodeList)) {
                this.updateTermFundByLoanCodes(term, loanCodeList, loanCodeConfigMap);
            }
        });
        // 变更后借据数据
        List<LoanCodeDO> loanCodeList = actualCodeList.stream()
                .filter(e -> loanFundWithCode.getLoanFund().getBillNo().equals(e.getBillNo()))
                .filter(e -> LoanComponentType.getByName(e.getBalanceComponent()) != null)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(loanCodeList)) {
            this.updateLoanFundByLoanCode(loanFundWithCode.getLoanFund(), loanCodeList, loanCodeConfigMap);
        }
    }

    /**
     * 基于TC更新业务对象
     *
     * @param preTerm 账务
     * @param loanCodeList LoanCodeDO
     * @param loanCodeConfigMap LoanCodeConfigDO
     */
    private void updateTermFundByLoanCodes(TermFundDO preTermFund, List<LoanCodeDO> loanCodeList, Map<Long, LoanCodeConfigDO> loanCodeConfigMap) {
        for (LoanCodeDO codeBO : loanCodeList) {
            LoanCodeConfigDO config = loanCodeConfigMap.get(codeBO.getLoanCodeConfigId());
            if (TradeDimension.TERM != config.getDimension()) {
                continue;
            }
            this.updateTermFundByTC(preTermFund, TermComponentType.getByAlias(codeBO.getBalanceComponent()), config.getTargetAmtTypeMap(), codeBO.getAmount());
            this.updateTermStatusByTC(preTermFund, codeBO);

        }
    }

    /**
     * 更新账务状态
     * @param preTerm 账务
     * @param loanCodeDO LoanCodeDO
     */
    private void updateTermStatusByTC(TermFundDO preTerm, LoanCodeDO loanCodeDO) {
        preTerm.setDueLabel(loanCodeDO.getDueLabel());
        preTerm.setActualLabel(loanCodeDO.getActualLabel());
    }


    private void updateTermFundByTC(TermFundDO preTermFund, TermComponentType termComponentType, Map<ComponentAmountType, Direction> influenceAmtType, int amount) {
        for (Map.Entry<ComponentAmountType, Direction> entry : influenceAmtType.entrySet()) {
            int thisAmt = amount;
            if (Direction.MINUS == entry.getValue()) {
                thisAmt = -thisAmt;
            }
            int preVal = LoanAmtReflectionUtil.getTermIntAmt(preTermFund, new TermAmountDefinitionData(termComponentType, entry.getKey()));
            LoanAmtReflectionUtil.updateTerm(preTermFund, new TermAmountDefinitionData(termComponentType, entry.getKey()), preVal + thisAmt);
        }
    }

    private void updateLoanFundByLoanCode(LoanFundDO preLoanFund, List<LoanCodeDO> loanCodeList, Map<Long, LoanCodeConfigDO> loanCodeConfigMap) {
        for (LoanCodeDO codeBO : loanCodeList) {
            LoanCodeConfigDO config = loanCodeConfigMap.get(codeBO.getLoanCodeConfigId());
            if (TradeDimension.BILL != config.getDimension()) {
                continue;
            }
            this.updateLoanFundByTC(preLoanFund, LoanComponentType.valueOf(codeBO.getBalanceComponent()), codeBO.getAmount());
        }
    }

    private void updateLoanFundByTC(LoanFundDO preLoanFund, LoanComponentType termComponentType, int amount) {
        // TODO 暂无场景
    }

    /**
     * 基于TC更新业务对象
     *
     * @param loanWithCode 账务入账对象
     */
    public void updateLoanByLoanCode(LoanWithCode loanWithCode) {
        Map<Long, LoanCodeConfigDO> loanCodeConfigMap = loanWithCode.getLoanCodeConfigMap().entrySet().stream()
                .flatMap(entry -> entry.getValue().stream())
                .collect(Collectors.toMap(LoanCodeConfigDO::getId, Function.identity()));
        // 过滤虚TC
        List<LoanCodeDO> actualCodeBOS = loanWithCode.getLoanCodeDOS().stream()
                .filter(loanCodeDO -> TransAttribute.VIRTUAL != loanCodeConfigMap.get(loanCodeDO.getLoanCodeConfigId()).getTransAttribute())
                .collect(Collectors.toList());
        // 变更后分期数据
        updatePostClsTermList(loanWithCode.getClsTermList(),loanWithCode.getClsTermExtMap(),
                actualCodeBOS, loanCodeConfigMap);
        // 变更后借据数据 // 暂无
        updatePostClsLoan(loanWithCode.getClsLoan(),
                actualCodeBOS, loanCodeConfigMap);
    }

    /**
     * 根据账务码更新贷款信息
     *
     * @param transDate 业务日期
     * @param loanCodeDOS LoanCodeDO
     * @param loanCodeConfigMap LoanCodeConfigDO
     * @param loan 贷款对象
     * @param termList 分期列表
     * @param termExtDOMap 分期扩展信息
     */
    public void updateLoanAndTermByLoanCode(LocalDate transDate, List<LoanCodeDO> loanCodeDOS, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                            LoanDO loan, List<TermDO> termList, Map<String, TermExtDO> termExtDOMap) {
        LoanWithCode loanWithAccountingCode = new LoanWithCode();
        loanWithAccountingCode.setClsLoan(loan);
        loanWithAccountingCode.setClsTermExtMap(termExtDOMap);
        loanWithAccountingCode.setClsTermList(termList);
        loanWithAccountingCode.setLoanCodeDOS(loanCodeDOS);
        loanWithAccountingCode.setLoanCodeConfigMap(loanCodeConfigMap);
        this.updateLoanByLoanCode(loanWithAccountingCode);
        // 统计分期状态
        termList.forEach(term -> termManager.statTerm(term, termExtDOMap != null ? termExtDOMap.get(term.getTermId()) : null, transDate, null));
        // 统计订单
        loanManager.statLoan(loan, termList);
        // 订单校验
        loanCheckManager.checkLoan(loan, termList);
    }


    private void updatePostClsLoan(LoanDO preLoan, List<LoanCodeDO> loanCodeDOS, Map<Long, LoanCodeConfigDO> loanCodeConfigMap) {
        List<LoanCodeDO> codeBOS = loanCodeDOS.stream()
                .filter(e -> preLoan.getBillNo().equals(e.getBillNo()))
                .filter(e -> LoanComponentType.getByName(e.getBalanceComponent()) != null)
                .collect(Collectors.toList());
        updateLoanByLoanCode(preLoan, codeBOS, loanCodeConfigMap);
    }

    private void updatePostClsTermList(List<TermDO> preTermList,Map<String,TermExtDO> preTermExtMap, List<LoanCodeDO> loanCodeDOS, Map<Long, LoanCodeConfigDO> loanCodeConfigMap) {
        preTermList.forEach(term -> {
            List<LoanCodeDO> codeBOS = loanCodeDOS.stream()
                    .filter(e -> term.getTermId().equals(e.getTermId()))
                    .collect(Collectors.toList());
            updateTermByLoanCodes(term, MapUtils.isEmpty(preTermExtMap) ? null : preTermExtMap.get(term.getTermId()), codeBOS, loanCodeConfigMap);
        });
    }

    private void updateLoanByLoanCode(LoanDO clsLoan, List<LoanCodeDO> loanCodeDOS, Map<Long, LoanCodeConfigDO> loanCodeConfigMap) {
        for (LoanCodeDO codeBO : loanCodeDOS) {
            LoanCodeConfigDO config = loanCodeConfigMap.get(codeBO.getLoanCodeConfigId());
            if (TradeDimension.BILL != config.getDimension()) {
                continue;
            }
            updateLoanByTC(clsLoan, LoanComponentType.valueOf(codeBO.getBalanceComponent()),config.getTargetAmtTypeMap(), codeBO.getAmount());
        }
    }

    private void updateTermByLoanCodes(TermDO preTerm,TermExtDO preTermExt, List<LoanCodeDO> loanCodeDOS,
                                       Map<Long, LoanCodeConfigDO> loanCodeConfigMap) {
        Map<String, List<String>> termExtComponentAmountTypes = configs.getTermExtComponentAmountTypes();
        for (LoanCodeDO codeBO : loanCodeDOS) {
            LoanCodeConfigDO config = loanCodeConfigMap.get(codeBO.getLoanCodeConfigId());
            if (TradeDimension.TERM != config.getDimension()) {
                continue;
            }
            updateTermByTC(preTerm,preTermExt, TermComponentType.getByAlias(codeBO.getBalanceComponent()), config.getTargetAmtTypeMap(),termExtComponentAmountTypes, codeBO.getAmount());
            updateTermStatusByTC(preTerm, codeBO);
        }
    }


    /**
     * 更新账务状态
     * @param preTerm 账务
     * @param loanCodeDO LoanCodeDO
     */
    private void updateTermStatusByTC(TermDO preTerm, LoanCodeDO loanCodeDO) {
        if (loanCodeDO.getCompensatedStatus() != null) {
            preTerm.setCompensated(loanCodeDO.getCompensatedStatus());
        }
        if (loanCodeDO.getBuyback() != null) {
            preTerm.setBuyback(loanCodeDO.getBuyback());
        }
        if (loanCodeDO.getOutAccountStatus() != null) {
            preTerm.setOutAccount(loanCodeDO.getOutAccountStatus());
        }
        if (loanCodeDO.getLabelOwned() != null) {
            preTerm.setOwnedOrg(loanCodeDO.getLabelOwned());
        }
    }

    /**
     * 基于TC更新业务对象
     * @param preTerm 分期
     * @param preTermExt 分期扩展
     * @param termComponentType 分期金额成分
     * @param influenceAmtType 分期金额类型
     * @param termExtComponentAmountTypes 扩展表包含分期金额类型字段
     * @param amount 金额
     */

    private  void updateTermByTC(TermDO preTerm,
                                 TermExtDO preTermExt,
                                 TermComponentType termComponentType,
                                 Map<ComponentAmountType, Direction> influenceAmtType,
                                 Map<String, List<String>> termExtComponentAmountTypes,
                                 int amount) {
        for (Map.Entry<ComponentAmountType, Direction> entry : influenceAmtType.entrySet()) {
            int thisAmt = amount;
            if (Direction.MINUS == entry.getValue()) {
                thisAmt = -thisAmt;
            }
            if (MapUtils.isNotEmpty(termExtComponentAmountTypes) && CollectionUtils.isNotEmpty(termExtComponentAmountTypes.get(entry.getKey().name()))
                    && termExtComponentAmountTypes.get(entry.getKey().name()).contains(termComponentType.name())) {
                ExceptionUtils.checkArgument(preTermExt != null, "扩展表不存在");
                int preVal = LoanAmtReflectionUtil.getTermIntAmt(preTermExt, new TermAmountDefinitionData(termComponentType, entry.getKey()));
                LoanAmtReflectionUtil.updateTerm(preTermExt, new TermAmountDefinitionData(termComponentType, entry.getKey()), preVal + thisAmt);
            }else{
                int preVal = LoanAmtReflectionUtil.getTermIntAmt(preTerm, new TermAmountDefinitionData(termComponentType, entry.getKey()));
                LoanAmtReflectionUtil.updateTerm(preTerm, new TermAmountDefinitionData(termComponentType, entry.getKey()), preVal + thisAmt);
            }
        }
    }

    /**
     * 基于TC更新业务对象
     * @param loanDO 账务
     * @param loanComponentType 账务金额成分
     * @param influenceAmtType 账务金额类型
     * @param amount 金额
     */
    private void updateLoanByTC(LoanDO loanDO, LoanComponentType loanComponentType,Map<ComponentAmountType, Direction> influenceAmtType, int amount) {
        for (Map.Entry<ComponentAmountType, Direction> entry : influenceAmtType.entrySet()) {
            int thisAmt = amount;
            if (Direction.MINUS == entry.getValue()) {
                thisAmt = -thisAmt;
            }
            int preVal = LoanAmtReflectionUtil.getLoanIntAmt(loanDO, new LoanAmountDefinitionData(loanComponentType, entry.getKey()));
            LoanAmtReflectionUtil.updateLoan(loanDO, new LoanAmountDefinitionData(loanComponentType, entry.getKey()), preVal + thisAmt);
        }
    }
}
