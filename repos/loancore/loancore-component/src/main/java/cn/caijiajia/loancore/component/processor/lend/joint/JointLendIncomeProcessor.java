package cn.caijiajia.loancore.component.processor.lend.joint;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermComponentChangeBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import cn.caijiajia.loancore.repository.LoanRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import cn.caijiajia.loancore.repository.dto.SubLoanSaveDTO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/14 10:24 AM
 */
@Component
public class JointLendIncomeProcessor extends BaseLendProcessor<JointLendIncomeContext> {

    @Autowired
    private LoanRepositoryProxy loanRepositoryProxy;
    @Autowired
    private OrderManager orderManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;


    @Override
    protected ExecuteStatus doProcess(JointLendIncomeContext context) {
        LoanBO loanBO = context.getLoan();

        LocalDate businessDate = ObjectUtil.getWithoutNull(context.getBusinessDate());
        LendConfig lendConfig = ObjectUtil.getWithoutNull(context.getLendConfig());
        LedgerSeqDO nextLedgerSeq = context.getNextLedgerSeq();
        OrderDO order = orderManager.newWithdrawOrder(context.getOrg(), context.getBusinessDateTime(), loanBO);
        // 创建贷款登记信息
        final LoanRegDO loanReg = loanManager.newLoanReg(loanBO, lendConfig, order);
        // 创建贷款定价及费用定价
        final LoanDefDO loanDef = loanManager.newLoanDef(loanBO, lendConfig, loanReg);
        // 初始化订单和分期
        final LoanDO loanDO = loanManager.newLoan(businessDate, loanReg, loanDef, loanBO, lendConfig);
        // 合并主分期
        List<TermDO> termList = mergeJointLoanTerm(loanDO, context.getJointSubloanSaveDTOList());
        loanDO.setTermNo(1);
        loanDO.setPmtDueDate(termList.stream().map(TermDO::getPmtDueDate).min(Comparator.naturalOrder()).orElseThrow(RuntimeException::new));
        loanDO.setGraceDate(termList.stream().map(TermDO::getGraceDate).min(Comparator.naturalOrder()).orElseThrow(RuntimeException::new));

        // 统计分期状态
        termList.forEach(term -> termManager.statTerm(term, businessDate, null));
        // 统计订单
        loanManager.statLoan(loanDO, termList);
        // 订单校验
        loanCheckManager.checkLoan(loanDO, termList);
        checkJointLoan(termList, context.getJointSubloanSaveDTOList());

        // 全部的账务码配置
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        // 生成借款事件账务码列表
        final Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap = context.getLoanEventMappingConfigMap();
        List<LoanCodeDO> accountingCodeList = generateLoanCode(loanDO, termList, context.getBusinessDateTime(), loanEventMappingConfigMap, loanCodeConfigMap);

        // 生成变更流水
        final List<Integer> termNos = termList.stream().map(TermDO::getTermNo).collect(Collectors.toList());
        final LoanLogDO loanLog = ledgerManager.generateLoanLog(LoanEventEnum.CREATION, null, loanDO, nextLedgerSeq, order, termNos);
        final List<TermLogDO> termLogList = termList.stream().map(term -> ledgerManager.generateTermLog(loanLog, null, term, null, null, null)).collect(Collectors.toList());

        // 初始化订单扩展
        final LoanExtDO loanExt = loanManager.newLoanExt(loanBO, loanDO, termList, null);

        LoanSaveDTO mainLoanSaveDTO = new LoanSaveDTO()
                .setExBizOrderId(loanBO.getExBizOrderId())
                .setOrder(order).setLoanReg(loanReg)
                .setLoanDef(loanDef)
                .setLoan(loanDO)
                .setTermList(termList)
                .setLoanLog(Lists.newArrayList(loanLog))
                .setTermLogList(termLogList)
                .setAccountingCodeList(accountingCodeList)
                .setLoanExt(loanExt)
                .setLedgerSeq(nextLedgerSeq);
        // 子借据字段补充
        fillSubData(context.getJointSubloanSaveDTOList(), loanDO.getBillNo());
        loanRepositoryProxy.saveLoanWithSubLoan(mainLoanSaveDTO, context.getJointSubloanSaveDTOList());
        return ExecuteStatus.CONTINUE;
    }


    private static void fillSubData(List<SubLoanSaveDTO> jointSubloanSaveDTOList, String mainBillNo) {
        jointSubloanSaveDTOList.forEach(subLoanSaveDTO -> {
            subLoanSaveDTO.getSubLoan().setMainBillNo(mainBillNo);
            subLoanSaveDTO.getSubTermList().forEach(subTermDO -> subTermDO.setMainBillNo(mainBillNo));
        });
    }

    private void checkJointLoan(List<TermDO> termList, List<SubLoanSaveDTO> jointSubloanSaveDTOList) {
        Map<Integer, List<SubTermDO>> termMap = jointSubloanSaveDTOList.stream()
                .flatMap(jointSubloanSaveDTO -> jointSubloanSaveDTO.getSubTermList().stream())
                .collect(Collectors.groupingBy(SubTermDO::getTermNo));
        loanCheckManager.checkJointTermList(termList, termMap);
    }

    private List<TermDO> mergeJointLoanTerm(LoanDO loanDO, List<SubLoanSaveDTO> subLoanSaveDTOS) {
        Map<Integer, TermDO> termMap = Maps.newHashMap();
        for (SubLoanSaveDTO subLoanSaveDTO : subLoanSaveDTOS) {
            List<SubTermDO> termList = subLoanSaveDTO.getSubTermList();
            for (SubTermDO subTerm : termList) {
                if (termMap.containsKey(subTerm.getTermNo())) {
                    TermDO mainTerm = termMap.get(subTerm.getTermNo());
                    mergeSubTermAmt(mainTerm, subTerm);
                } else {
                    TermDO mainTerm = termManager.newTerm(loanDO);
                    mainTerm.setPmtDueDate(subTerm.getPmtDueDate());
                    mainTerm.setGraceDate(subTerm.getGraceDate());
                    mainTerm.setTermNo(subTerm.getTermNo());
                    mainTerm.setBillNo(loanDO.getBillNo());
                    mainTerm.setTermId(termManager.generateTermId(loanDO.getBillNo(), loanDO.getLoanTerm(), mainTerm.getTermNo()));
                    mergeSubTermAmt(mainTerm, subTerm);
                    termMap.put(subTerm.getTermNo(), mainTerm);
                }
            }
        }
        return new ArrayList<>(termMap.values());
    }

    private void mergeSubTermAmt(TermDO mainTerm, SubTermDO subTerm) {
        mainTerm.setOrigSchdPrin(IntegerUtil.sum(mainTerm.getOrigSchdPrin(), subTerm.getOrigSchdPrin()));
        mainTerm.setOrigSchdInt(IntegerUtil.sum(mainTerm.getOrigSchdInt(), subTerm.getOrigSchdInt()));
        mainTerm.setOrigSchdGuarFee(IntegerUtil.sum(mainTerm.getOrigSchdGuarFee(), subTerm.getOrigSchdGuarFee()));
        mainTerm.setOrigSchdPen(IntegerUtil.sum(mainTerm.getOrigSchdPen(), subTerm.getOrigSchdPen()));
        mainTerm.setOrigSchdComp(IntegerUtil.sum(mainTerm.getOrigSchdComp()));
        mainTerm.setOrigSchdLateFee(IntegerUtil.sum(mainTerm.getOrigSchdLateFee()));
        mainTerm.setOrigSchdPreFee(IntegerUtil.sum(mainTerm.getOrigSchdPreFee(), subTerm.getOrigSchdPreFee()));
        mainTerm.setOrigSchdAmt(IntegerUtil.sum(mainTerm.getOrigSchdAmt(), subTerm.getOrigSchdAmt()));
        mainTerm.setSchdPrin(IntegerUtil.sum(mainTerm.getSchdPrin()));
        mainTerm.setSchdInt(IntegerUtil.sum(mainTerm.getSchdInt()));
        mainTerm.setSchdGuaranteeFee(IntegerUtil.sum(mainTerm.getSchdGuaranteeFee()));
        mainTerm.setSchdAmt(IntegerUtil.sum(mainTerm.getSchdAmt()));
        mainTerm.setCtdPrin(IntegerUtil.sum(mainTerm.getCtdPrin()));
        mainTerm.setCtdInt(IntegerUtil.sum(mainTerm.getCtdInt()));
        mainTerm.setCtdPen(IntegerUtil.sum(mainTerm.getCtdPen()));
        mainTerm.setCtdComp(IntegerUtil.sum(mainTerm.getCtdComp()));
        mainTerm.setCtdLateFee(IntegerUtil.sum(mainTerm.getCtdLateFee()));
        mainTerm.setCtdGuaranteeFee(IntegerUtil.sum(mainTerm.getCtdGuaranteeFee()));
        mainTerm.setAcruInt(IntegerUtil.sum(mainTerm.getAcruInt()));
        mainTerm.setAcruPen(IntegerUtil.sum(mainTerm.getAcruPen()));
        mainTerm.setAcruComp(IntegerUtil.sum(mainTerm.getAcruComp()));
        mainTerm.setCoupPrin(IntegerUtil.sum(mainTerm.getCoupPrin(), subTerm.getCoupPrin()));
        mainTerm.setCoupInt(IntegerUtil.sum(mainTerm.getCoupInt(), subTerm.getCoupInt()));
        mainTerm.setCoupGuarFee(IntegerUtil.sum(mainTerm.getCoupGuarFee(), subTerm.getCoupGuarFee()));
        mainTerm.setCoupAmt(IntegerUtil.sum(mainTerm.getCoupAmt(), subTerm.getCoupAmt()));
        mainTerm.setTotInt(IntegerUtil.sum(mainTerm.getTotInt()));
        mainTerm.setTotPen(IntegerUtil.sum(mainTerm.getTotPen()));
        mainTerm.setTotComp(IntegerUtil.sum(mainTerm.getTotComp()));
        mainTerm.setTotLateFee(IntegerUtil.sum(mainTerm.getTotLateFee()));
        mainTerm.setAcctingInt(IntegerUtil.sum(mainTerm.getAcctingInt(), subTerm.getAcctingInt()));
        mainTerm.setAcctingPen(IntegerUtil.sum(mainTerm.getAcctingPen(), subTerm.getAcctingPen()));
        mainTerm.setAdjPrin(IntegerUtil.sum(mainTerm.getAdjPrin(), subTerm.getAdjPrin()));
        mainTerm.setAdjInt(IntegerUtil.sum(mainTerm.getAdjInt(), subTerm.getAdjInt()));
        mainTerm.setAdjGuarFee(IntegerUtil.sum(mainTerm.getAdjGuarFee(), subTerm.getAdjGuarFee()));
        mainTerm.setAdjPen(IntegerUtil.sum(mainTerm.getAdjPen(), subTerm.getAdjPen()));
        mainTerm.setAdjComp(IntegerUtil.sum(mainTerm.getAdjComp()));
        mainTerm.setAdjLateFee(IntegerUtil.sum(mainTerm.getAdjLateFee()));
        mainTerm.setAdjPreFee(IntegerUtil.sum(mainTerm.getAdjPreFee(), subTerm.getAdjPreFee()));
        mainTerm.setAdjAmt(IntegerUtil.sum(mainTerm.getAdjAmt(), subTerm.getAdjAmt()));
        mainTerm.setSchdTotalPrin(IntegerUtil.sum(mainTerm.getSchdTotalPrin(), subTerm.getSchdTotalPrin()));
        mainTerm.setSchdTotalInt(IntegerUtil.sum(mainTerm.getSchdTotalInt(), subTerm.getSchdTotalInt()));
        mainTerm.setSchdTotalGuarFee(IntegerUtil.sum(mainTerm.getSchdTotalGuarFee(), subTerm.getSchdTotalGuarFee()));
        mainTerm.setSchdTotalPen(IntegerUtil.sum(mainTerm.getSchdTotalPen(), subTerm.getSchdTotalPen()));
        mainTerm.setSchdTotalComp(IntegerUtil.sum(mainTerm.getSchdTotalComp()));
        mainTerm.setSchdTotalLateFee(IntegerUtil.sum(mainTerm.getSchdTotalLateFee()));
        mainTerm.setSchdTotalPreFee(IntegerUtil.sum(mainTerm.getSchdTotalPreFee(), subTerm.getSchdTotalPreFee()));
        mainTerm.setSchdTotalAmt(IntegerUtil.sum(mainTerm.getSchdTotalAmt(), subTerm.getSchdTotalAmt()));
        mainTerm.setPaidPrin(IntegerUtil.sum(mainTerm.getPaidPrin(), subTerm.getPaidPrin()));
        mainTerm.setPaidInt(IntegerUtil.sum(mainTerm.getPaidInt(), subTerm.getPaidInt()));
        mainTerm.setPaidPen(IntegerUtil.sum(mainTerm.getPaidPen(), subTerm.getPaidPen()));
        mainTerm.setPaidLateFee(IntegerUtil.sum(mainTerm.getPaidLateFee()));
        mainTerm.setPaidComp(IntegerUtil.sum(mainTerm.getPaidComp()));
        mainTerm.setPaidGuaranteeFee(IntegerUtil.sum(mainTerm.getPaidGuaranteeFee(), subTerm.getPaidGuaranteeFee()));
        mainTerm.setPaidPreFee(IntegerUtil.sum(mainTerm.getPaidPreFee(), subTerm.getPaidPreFee()));
        mainTerm.setPaidAmt(IntegerUtil.sum(mainTerm.getPaidAmt(), subTerm.getPaidAmt()));
        mainTerm.setUnpaidPrin(IntegerUtil.sum(mainTerm.getUnpaidPrin(), subTerm.getUnpaidPrin()));
        mainTerm.setUnpaidInt(IntegerUtil.sum(mainTerm.getUnpaidInt(), subTerm.getUnpaidInt()));
        mainTerm.setUnpaidGuarFee(IntegerUtil.sum(mainTerm.getUnpaidGuarFee(), subTerm.getUnpaidGuarFee()));
        mainTerm.setUnpaidPen(IntegerUtil.sum(mainTerm.getUnpaidPen(), subTerm.getUnpaidPen()));
        mainTerm.setUnpaidComp(IntegerUtil.sum(mainTerm.getUnpaidComp()));
        mainTerm.setUnpaidLateFee(IntegerUtil.sum(mainTerm.getUnpaidLateFee()));
        mainTerm.setUnpaidPreFee(IntegerUtil.sum(mainTerm.getUnpaidPreFee(), subTerm.getUnpaidPreFee()));
        mainTerm.setUnpaidAmt(IntegerUtil.sum(mainTerm.getUnpaidAmt(), subTerm.getUnpaidAmt()));
        mainTerm.setRefundInt(IntegerUtil.sum(mainTerm.getRefundInt(), subTerm.getRefundInt()));
        mainTerm.setRefundPrin(IntegerUtil.sum(mainTerm.getRefundPrin(), subTerm.getRefundPrin()));
        mainTerm.setRefundGuarFee(IntegerUtil.sum(mainTerm.getRefundGuarFee(), subTerm.getRefundGuarFee()));
        mainTerm.setReturnDepositBal(IntegerUtil.sum(mainTerm.getReturnDepositBal(), subTerm.getReturnDepositBal()));
    }


    /**
     * 构建联合贷放款事件主借据账务码
     *
     * @param loan
     * @param termDOList
     * @param bizTime
     * @param loanEventMappingConfigMap
     * @param loanCodeConfigMap
     * @return
     */
    private List<LoanCodeDO> generateLoanCode(LoanDO loan, List<TermDO> termDOList, LocalDateTime bizTime,
                                              Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap) {
        LoanEventEnum loanEventEnum = LoanEventEnum.CREATION;
        LoanCodeInputBO accountingCodeInput = new LoanCodeInputBO();
        accountingCodeInput.setLoanEventEnum(loanEventEnum);
        accountingCodeInput.setBizSerial(loan.getExBizOrderId());
        accountingCodeInput.setUid(loan.getUid());
        accountingCodeInput.setTransDate(loan.getWithdrawDate().atStartOfDay());
        accountingCodeInput.setIncomeDate(LocalDateTime.now());
        accountingCodeInput.setLoanEventMappingConfig(loanEventMappingConfigMap.get(loanEventEnum));
        accountingCodeInput.setLoanCodeConfigMap(loanCodeConfigMap);
        // 账务事件变更明细
        accountingCodeInput.setLoanChangeBO(this.buildNewLoanChangeBO(loan, termDOList));
        // 生成账务码
        LoanCodeGenerateService accountingCodeService = new LoanCodeGenerateService();
        return accountingCodeService.loanCode(accountingCodeInput).stream()
                .peek(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.JOINT_LOAN_MAIN.name())).collect(Collectors.toList());
    }

    /**
     * 构建新增订单变更明细
     *
     * @param loan
     * @param termBOS
     * @return
     */
    private LoanChangeBO buildNewLoanChangeBO(LoanDO loan, List<TermDO> termBOS) {
        LoanChangeBO loanChangeBO = new LoanChangeBO();
        loanChangeBO.setBillNo(loan.getBillNo());
        loanChangeBO.setAssetId(loan.getAssetId());
        loanChangeBO.setChannel(loan.getChannel());
        loanChangeBO.setProductCd(loan.getProductCd());
        loanChangeBO.setPreCutDayExceedStatus(OverDueStage.M0.name());
        loanChangeBO.setPostCutDayExceedStatus(OverDueStage.M0.name());
        // 转换分期余额类型
        final List<TermChangeBO> termChangeBOList = termBOS.stream().map(this::buildNewTermChangeBO).collect(Collectors.toList());
        loanChangeBO.setTermChangeBOS(termChangeBOList);
        return loanChangeBO;
    }

    /**
     * 构建新增分期变更明细
     *
     * @param term
     * @return
     */
    private TermChangeBO buildNewTermChangeBO(TermDO term) {
        TermChangeBO termChangeBO = new TermChangeBO();
        termChangeBO.setTermNo(term.getTermNo());
        termChangeBO.setTermId(term.getTermId());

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

}
