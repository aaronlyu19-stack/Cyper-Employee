package cn.caijiajia.loancore.component.service.cutday;

import cn.caijiajia.loancore.common.req.DeductInfo;
import cn.caijiajia.loancore.common.resp.RepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.CompensateMsgBo;
import cn.caijiajia.loancore.component.bo.common.SubCompensateMsgBO;
import cn.caijiajia.loancore.component.bo.compensate.CompensateIncomeBO;
import cn.caijiajia.loancore.component.bo.cutday.CompensateBO;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.bo.cutday.ShiftOverDueStageBO;
import cn.caijiajia.loancore.component.bo.repay.DeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.gateway.MqClient;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.service.cutday.constant.MessageExchangeConstant;
import cn.caijiajia.loancore.component.service.deduct.DeductService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Setter
public class CompensateService {

    @Autowired
    private RepayService repayService;
    @Autowired
    private DeductService deductService;
    @Autowired
    private ShiftOverDueStageService shiftOverDueStageService;
    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Autowired
    private MqClient mqClient;
    @Value("${spring.application.name}")
    private String springApplicationName;

    /**
     * 执行代偿
     *
     * @param compensateBO 代偿业务对象
     */
    public void compensate(CompensateIncomeBO compensateBO) {
        if (Objects.isNull(compensateBO.getTermDO()) || !CompensateStatus.P.equals(compensateBO.getTermDO().getCompensated())) {
            return;
        }
        String serialNo = SimpleUUIDUtils.generator();
        int unpaidAmt = LoanAmtReflectionUtil.totalAmtByType(compensateBO.getTermDO(), ComponentAmountType.UNPAID);
        DeductInfo deductInfo = buildCompensateDeductInfo(compensateBO, serialNo, unpaidAmt);
        // 代偿扣款
        deductService.deductIncome(buildDeductBO(compensateBO, deductInfo));
        // 代偿入账
        RepayBO compensateIncomeBO = buildRepayBO(compensateBO, deductInfo, serialNo, unpaidAmt);
        // 常规订单代偿先保持现有逻辑不变，联合贷走新流程入账
        Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap;
        if (Indicator.isTrue(compensateBO.getLoanDO().getIsJointLoan())) {
            repayIncomeLoanMap = repayService.commonRepayIncome(compensateIncomeBO).getRepayIncomeLoanMap();
        } else {
            repayIncomeLoanMap = repayService.compensateRepayIncome(compensateIncomeBO).getRepayIncomeLoanMap();
        }
        // 代偿后结转
        shiftOverdueStage(compensateBO);
        // 代偿消息
        compensateMessage(serialNo, compensateBO.getLoanDO(), repayIncomeLoanMap);
    }

    /**
     * 代偿/回购消息发生
     *
     * @param serialNo           流水号
     * @param loanDO             本次借据信息
     * @param repayIncomeLoanMap 入账结果
     */
    public void compensateMessage(String serialNo, LoanDO loanDO, Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap) {
        RepayIncomeLoanDetail incomeLoanDetail = repayIncomeLoanMap.values().stream().flatMap(Collection::stream)
                .filter(detail -> loanDO.getBillNo().equals(detail.getBillNo()))
                .collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
                    ExceptionUtils.checkArgument(list.size() == 1);
                    return list.get(0);
                }));
        List<SubCompensateMsgBO> subCompensateMsgBOList = null;
        if (incomeLoanDetail.getJointRepayIncomeLoanDetails() != null) {
            subCompensateMsgBOList = incomeLoanDetail.getJointRepayIncomeLoanDetails().stream().map(subIncome -> SubCompensateMsgBO.builder()
                    .subBillNo(subIncome.getSubBillNo())
                    .subAssetId(subIncome.getSubAssetId())
                    .compensatePrincipal(subIncome.getRepayPrincipal())
                    .backup(subIncome.getBackup())
                    .build()).collect(Collectors.toList());
        }
        CompensateMsgBo compensateMsgBo = CompensateMsgBo.builder()
                .uid(loanDO.getUid())
                .productCd(loanDO.getProductCd())
                .channel(loanDO.getChannel())
                .compensatePrincipal(incomeLoanDetail.getRepayPrincipal())
                .transSerial(serialNo)
                .assetId(loanDO.getAssetId())
                .billNo(loanDO.getBillNo())
                .isJointLoan(loanDO.getIsJointLoan())
                .subCompensateMsgBOList(subCompensateMsgBOList)
                .occurAt(new Date())
                .build();
        mqClient.sendMq(springApplicationName + MessageExchangeConstant.LOAN_EXCHANGE_COMPENSATE, compensateMsgBo);
    }

    private void shiftOverdueStage(CompensateIncomeBO compensateBO) {

        LoanDO loan = loanQueryService.findLoan(compensateBO.getLoanDO().getUid(), compensateBO.getLoanDO().getBillNo());
        if (loan.getLoanStatus().isEnd()) {
            return;
        }
        List<TermDO> termList = termQueryService.findTerm(compensateBO.getLoanDO().getUid(), Lists.newArrayList(compensateBO.getLoanDO().getBillNo()));
        LedgerSeqDO currentLedgerSeq = ledgerManager.getCurrentLedgerSeq(loan.getUid(), loan.getBillNo());

        ShiftOverDueStageBO shiftOverDueStageBO = buildShiftBo(compensateBO.getBizDate(), compensateBO.getLoanCodeConfigMap(), loan, termList, currentLedgerSeq);
        // 执行结转
        CutDayResult cutDayResult = shiftOverDueStageService.shiftOverdueStage(shiftOverDueStageBO);
        // 数据库更新
        updateShiftOverdue(shiftOverDueStageBO, loan, termList, cutDayResult, currentLedgerSeq);
    }

    private void updateShiftOverdue(ShiftOverDueStageBO shiftOverDueStageBO, LoanDO loan, List<TermDO> termList, CutDayResult cutDayResult, LedgerSeqDO currentLedgerSeq) {
        List<SubLoanDO> subLoanDOCollect = Lists.newArrayList();
        List<SubTermDO> subTermDOCollect = Lists.newArrayList();
        // ~ 添加子订单
        List<LoanDO> subLoanDos = shiftOverDueStageBO.getSubLoanDos();
        if (CollectionUtils.isNotEmpty(subLoanDos)) {
            List<SubLoanDO> subLoanDOS = LoanMapper.INSTANCE.convertSubLoanDO(subLoanDos, loan, shiftOverDueStageBO.getSubLoanExtDos());
            subLoanDOCollect.addAll(subLoanDOS);
        }
        // ~ 添加子分期
        Map<String, List<TermDO>> subTemMap = shiftOverDueStageBO.getSubTemMap();
        if (MapUtils.isNotEmpty(subTemMap)) {
            List<SubTermDO> subTermDos = subTemMap.values().stream()
                    .flatMap(subTemList -> TermMapper.INSTANCE.convertSubTermDOList(subTemList, loan).stream())
                    .collect(Collectors.toList());
            subTermDOCollect.addAll(subTermDos);
        }
        // ~ 数据保存
        dailyRepositoryProxy.cutDay(Lists.newArrayList(loan), Lists.newArrayList(), termList, Lists.newArrayList(cutDayResult.getLoanLogDO()),
                cutDayResult.getTermLogDOS(), cutDayResult.getLoanCodeDOS(), Lists.newArrayList(currentLedgerSeq),
                subLoanDOCollect, subTermDOCollect, cutDayResult.getSubLoanLogDOS(), cutDayResult.getSubTermLogDOS(), null, null);
    }

    private ShiftOverDueStageBO buildShiftBo(LocalDate bizDate, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap, LoanDO loan,
                                             List<TermDO> termList, LedgerSeqDO currentLedgerSeq) {
        ShiftOverDueStageBO shiftOverDueStageBO = new ShiftOverDueStageBO();
        shiftOverDueStageBO.setBizDate(bizDate);
        shiftOverDueStageBO.setLoanDO(loan);
        shiftOverDueStageBO.setTermDOList(termList);
        shiftOverDueStageBO.setLoanCodeConfigMap(loanCodeConfigMap);
        Map<String, LedgerSeqDO> currentLedgerSeqMap = Maps.newHashMap();
        currentLedgerSeqMap.put(loan.getBillNo(), currentLedgerSeq);
        // ~ 联合贷添加子分期和子期供
        if (Indicator.isTrue(loan.getIsJointLoan())) {
            //  ~ 添加子借据信息
            List<SubLoanDO> subLoanDOS = loanQueryService.findSubLoanByMainBill(loan.getUid(), loan.getBillNo());
            ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(subLoanDOS) && subLoanDOS.size() > 1, "subLoan find error");
            shiftOverDueStageBO.setSubLoanDos(LoanMapper.INSTANCE.convertLoanDO(subLoanDOS, loan));
            // ~ 添加子序列信息
            ledgerManager.addSubLedgerSeq(subLoanDOS, loan, currentLedgerSeqMap);
            // ~ 添加子借据扩展信息
            List<LoanExtDO> subLoanExtendDos = getLoanExtDOS(subLoanDOS, loan);
            shiftOverDueStageBO.setSubLoanExtDos(subLoanExtendDos.stream().collect(Collectors.toMap(LoanExtDO::getBillNo, loanExtDO1 -> loanExtDO1)));
            //  ~ 添加子期供信息
            List<SubTermDO> subTermDOS = termQueryService.findSubTermByMainBills(loan.getUid(), Lists.newArrayList(loan.getBillNo()));
            ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(subTermDOS), "subTermDOS find error");
            Map<String, List<TermDO>> subTemMap = TermMapper.INSTANCE.convertTermDO(subTermDOS, termList)
                    .stream().collect(Collectors.groupingBy(TermDO::getBillNo));
            ExceptionUtils.checkArgument(subTemMap.size() > 1, "subTerm size error");
            subTemMap.values().forEach(
                    subTemList -> ExceptionUtils.checkArgument(subTemList.size() == loan.getLoanTerm(), "subTerm size error")
            );
            shiftOverDueStageBO.setSubTemMap(subTemMap);
        }
        shiftOverDueStageBO.setCurrentLedgerSeqMap(currentLedgerSeqMap);
        return shiftOverDueStageBO;
    }

    private static List<LoanExtDO> getLoanExtDOS(List<SubLoanDO> subLoanDOS, LoanDO loan) {
        return subLoanDOS.stream()
                .map(subLoanDO -> {
                    LoanExtDO subLoanExtDO = new LoanExtDO();
                    subLoanExtDO.setUid(loan.getUid());
                    subLoanExtDO.setBillNo(subLoanDO.getSubBillNo());
                    if (subLoanDO.getAcctingAccuracyAmt() != null) {
                        LoanExtensionInfoDO extension = new LoanExtensionInfoDO();
                        extension.setAcctingAccuracyAmt(subLoanDO.getAcctingAccuracyAmt());
                        subLoanExtDO.setExtension(extension);
                    }
                    return subLoanExtDO;
                }).collect(Collectors.toList());
    }

    private static DeductBO buildDeductBO(CompensateIncomeBO compensateBO, DeductInfo deductInfo) {
        compensateBO.getTermDO().setCompensated(CompensateStatus.Y);
        return new DeductBO()
                .setUid(compensateBO.getLoanDO().getUid())
                .setCompensateDeduct(Indicator.Y)
                .setLoanDO(compensateBO.getLoanDO())
                .setTermDO(compensateBO.getTermDO())
                .setLoanCodeConfigMap(compensateBO.getLoanCodeConfigMap())
                .setDeductInfoList(Lists.newArrayList(deductInfo));
    }

    private DeductInfo buildCompensateDeductInfo(CompensateIncomeBO compensateBO, String serialNo, int unpaidAmt) {
        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductSuccessTime(LocalDateUtil.toDate(LocalDateUtil.nowWithTargetDate(compensateBO.getBizDate())));
        deductInfo.setDeductChannel(compensateBO.getLoanDO().getGuarPartnerCd());
        deductInfo.setDeductAmount(unpaidAmt);
        deductInfo.setDeductBizSerialNo(serialNo);
        deductInfo.setDeductWayEnum(DeductWayEnum.COMPENSATION_DEDUCT);
        deductInfo.setOrder(1);
        return deductInfo;
    }

    private RepayBO buildRepayBO(CompensateIncomeBO compensateIncomeBO, DeductInfo deductInfo, String serialNo, int unpaidAmt) {
        RepayBO repayBO = new RepayBO();
        repayBO.setLoanEventEnum(LoanEventEnum.REPAY_COMPENSATE);
        repayBO.setCompensate(Indicator.Y);
        repayBO.setTrial(Indicator.N);
        repayBO.setRepaySerialNo(serialNo);
        repayBO.setUid(compensateIncomeBO.getLoanDO().getUid());
        repayBO.setRepayDay(compensateIncomeBO.getBizDate());
        repayBO.setInputAmount(Indicator.Y);
        repayBO.setDeductType(DeductType.COMPENSATION_REPAY);
        repayBO.setRepayAmount(unpaidAmt);
        repayBO.setRepayDeductList(Lists.newArrayList(RepayMapper.INSTANCE.convertRepayDeduct(deductInfo)));
        repayBO.setRepayLoanList(Lists.newArrayList(buildRepayLoanBO(compensateIncomeBO)));
        return repayBO;
    }

    private RepayLoanBO buildRepayLoanBO(CompensateIncomeBO compensateIncomeBO) {
        RepayTermBO repayTermBO = new RepayTermBO();
        repayTermBO.setRepaySceneEnum(RepaySceneEnum.OVERDUE_REPAY);
        repayTermBO.setTermNo(compensateIncomeBO.getTermDO().getTermNo());
        repayTermBO.setTermId(compensateIncomeBO.getTermDO().getTermId());
        RepayLoanBO repayLoanBO = new RepayLoanBO();
        repayLoanBO.setBillNo(compensateIncomeBO.getLoanDO().getBillNo());
        repayLoanBO.setRepayTermList(Lists.newArrayList(repayTermBO));
        return repayLoanBO;
    }

    /**
     * 代偿预打标
     *
     * @param compensateBO 代偿上下文
     */
    public void prepareCompensate(@Valid CompensateBO compensateBO) {
        List<TermDO> termDOS = filterBaseCompensateTermDOList(compensateBO);
        if (compensateBO.getCompensateConfig().getSupportCompensate() != null && Indicator.isFalse(compensateBO.getCompensateConfig().getSupportCompensate())) {
            return;
        }
        for (TermDO termDO : termDOS) {
            //逾期天数大于等于代偿天数
            if (Objects.nonNull(compensateBO.getCompensateConfig().getCompensateDays()) && IntegerUtil.null2Zero(termDO.getOverdueDays()) >= compensateBO.getCompensateConfig().getCompensateDays()) {
                //打上预代偿标记
                termDO.setCompensated(CompensateStatus.P);
                if (Indicator.isTrue(compensateBO.getLoanDO().getIsJointLoan())) {
                    Map<String, List<TermDO>> subTemMap = compensateBO.getSubTemMap();
                    subTemMap.values().forEach(subTemList -> subTemList
                            .stream().filter(subTermDO -> subTermDO.getTermNo().equals(termDO.getTermNo()))
                            .forEach(subTermDO -> subTermDO.setCompensated(CompensateStatus.P))
                    );
                }
            }
        }
    }


    private static List<TermDO> filterBaseCompensateTermDOList(CompensateBO compensateBO) {
        //未结清 未代偿
        return compensateBO.getTermDOList().stream()
                .filter(termDO -> !termDO.getTermStatus().isEnd() && CompensateStatus.notCompensated(termDO.getCompensated()))
                .filter(termDO -> compensateBO.getBizDate().isAfter(termDO.getPmtDueDate())).collect(Collectors.toList());
    }

}
