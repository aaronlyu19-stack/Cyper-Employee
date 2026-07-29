package cn.caijiajia.loancore.loancorebatch.processor.daily.file.service;

import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.req.WithdrawInfo;
import cn.caijiajia.loancore.common.req.fund.FundLendIncomeReq;
import cn.caijiajia.loancore.common.req.fund.FundWithdrawInfo;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.resp.RepayApplyResp;
import cn.caijiajia.loancore.common.resp.RepayClearResp;
import cn.caijiajia.loancore.common.resp.RepayIncomeResp;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.lend.ZhxFundCfgBo;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.component.bo.tag.AssetTaggingBo;
import cn.caijiajia.loancore.component.bo.tag.ObtainedLabelContext;
import cn.caijiajia.loancore.component.bo.tag.TermTaggingBo;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.service.LendService;
import cn.caijiajia.loancore.component.service.deduct.DeductService;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermFundQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.component.service.sync.AdjustUtilService;
import cn.caijiajia.loancore.component.service.sync.FundAdjustUtilService;
import cn.caijiajia.loancore.component.service.sync.SyncTermService;
import cn.caijiajia.loancore.component.service.tag.TagService;
import cn.caijiajia.loancore.dal.dao.IGuaranteeBankInfoDao;
import cn.caijiajia.loancore.dal.dao.ILoanCompensateDetailFileDao;
import cn.caijiajia.loancore.dal.dao.ILoanCompensateFileDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanRepayFileConvert;
import cn.caijiajia.loancore.function.util.DigitalUtils;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import cn.caijiajia.loancore.loancorebatch.context.CompensateFileContext;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.loancorebatch.context.LoanFileContext;
import cn.caijiajia.loancore.loancorebatch.context.RepayFileContext;
import cn.caijiajia.loancore.repository.LoanFileIncomeRepositoryProxy;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class FileDataService {
    @Autowired
    private LendService lendService;
    @Autowired
    private RepayService repayService;
    @Autowired
    private SyncTermService syncTermService;
    @Autowired
    private AdjustUtilService adjustUtilService;
    @Autowired
    private FundAdjustUtilService fundAdjustUtilService;
    @Autowired
    private FundLoanQueryService fundLoanQueryService;
    @Autowired
    private DeductService deductService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private TermFundQueryService termFundQueryService;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ConfigsProxy configsProxy;
    @Autowired
    private LoanFileIncomeRepositoryProxy loanFileIncomeRepositoryProxy;
    @Autowired
    private TagService tagService;

    private static final String SCHD = "_schd";

    /**
     * lend
     *
     * @param fileContext fileContext
     */
    public void lend(LendFileContext fileContext) {
        ZhxFundCfgBo zhxFundCfgBo = configsProxy.getZhxFundCfgBo(fileContext.getLendFileDO().getAssetId());
        GuaranteeBankInfoDO guaranteeBank = findGuaranteeBank(fileContext.getLendFileDO().getBank(), fileContext.getLendFileDO().getAssetId(), zhxFundCfgBo);
        LendIncomeResp lendIncomeResp = lendService.fundLendIncome(buildFundLendIncomeReq(fileContext, zhxFundCfgBo, guaranteeBank));
        ExceptionUtils.checkArgument(lendIncomeResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), lendIncomeResp.getRespDesc());
        lendIncomeResp = lendService.lendIncome(buildLendIncomeReq(fileContext, zhxFundCfgBo, guaranteeBank));
        ExceptionUtils.checkArgument(lendIncomeResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), lendIncomeResp.getRespDesc());

    }

    /**
     * syncTerm
     *
     * @param fileContext fileContext
     */
    public void syncTerm(LoanFileContext fileContext) {
        //资金账未结清才同步
        LoanFundDO loan = fundLoanQueryService.findLoan(fileContext.getLoanFileDO().getUid(), fileContext.getLoanFileDO().getBillNo());
        ExceptionUtils.checkArgument(Objects.nonNull(loan), "资金账不存在");
        if (!loan.getLoanStatus().isEnd()) {
            SyncTermBO syncTermBO = buildSyncTermBO(fileContext);
            //处理缩期的场景
            syncTermBO.setSyncTermItemBOS(fundAdjustUtilService.rechargeEarlySettleEnhance(syncTermBO.getUid(), syncTermBO.getBillNo(), syncTermBO.getSyncTermItemBOS()));
            List<TermBO> termBOS = syncTermService.syncFundAdjust(syncTermBO);
            ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termBOS), "同步资金账失败");
        }
        SyncTermBO syncTermBO = buildSyncTermBO(fileContext);
        //处理缩期的场景
        syncTermBO.setSyncTermItemBOS(adjustUtilService.rechargeEarlySettleEnhance(syncTermBO.getUid(), syncTermBO.getBillNo(), syncTermBO.getSyncTermItemBOS()));
        List<TermBO> termBOS = syncTermService.syncAdjust(syncTermBO);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termBOS), "同步客户账失败");
    }

    /**
     * batchRepay
     *
     * @param fileContext fileContext
     */
    public void batchRepay(RepayFileContext fileContext) {
        Map<String, LoanRepayFileDO> repayFileDOMap = fileContext.getRepayFileDOMap();
        repayFileDOMap.values()
                .stream().sorted(Comparator.comparing(LoanRepayFileDO::getRepayTime))
                .forEach(repayFileDO -> {
                    //~还款前代偿执行
                    compensateBeforeRepay(fileContext, repayFileDO);
                    // ~ 执行还款
                    repay(fileContext, repayFileDO);
                });
    }

    /**
     * 代偿前还款执行
     *
     * @param fileContext fileContext
     * @param repayFileDO repayFileDO
     */
    private void compensateBeforeRepay(RepayFileContext fileContext, LoanRepayFileDO repayFileDO) {
        List<LoanRepayDetailDO> loanRepayDetailDOS = fileContext.getRepayDetailMap().get(repayFileDO.getRepaySerialNo());
        // ~ 如果是代偿后还款，且订单未代偿，先执行代偿
        List<LoanRepayDetailDO> compensateRepay = loanRepayDetailDOS.stream()
                .filter(loanRepayDetailDO -> Indicator.Y == loanRepayDetailDO.getCompensated())
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(compensateRepay)) {
            return;
        }
        List<String> billNos = compensateRepay.stream().map(LoanRepayDetailDO::getBillNo).collect(Collectors.toList());
        // ~ 判断当前分期是否已代偿
        List<TermFundDO> termFundDOS = termFundQueryService.findTerm(repayFileDO.getUid(), billNos);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termFundDOS), "获取分期计划失败");
        Map<String, Map<Integer, TermFundDO>> termDoMap = termFundDOS.stream()
                .collect(Collectors.groupingBy(TermFundDO::getBillNo,
                        Collectors.toMap(TermFundDO::getTermNo, Function.identity())));
        // ~ 过滤已代偿的分期，剩余的需先执行代偿
        List<LoanRepayDetailDO> shouldCompensateRepayList = compensateRepay.stream()
                .filter(repayDetailDO -> {
                    ExceptionUtils.checkArgument(MapUtils.isNotEmpty(termDoMap.get(repayDetailDO.getBillNo()))
                            && termDoMap.get(repayDetailDO.getBillNo()).get(repayDetailDO.getTermNo()) != null, "获取分期计划失败");
                    ActualLabelEnum actualLabel = termDoMap.get(repayDetailDO.getBillNo()).get(repayDetailDO.getTermNo()).getActualLabel();
                    return !Lists.newArrayList(ActualLabelEnum.compensatory, ActualLabelEnum.buyback).contains(actualLabel);
                }).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(shouldCompensateRepayList)) {
            // 执行代偿
            Map<String, List<LoanRepayDetailDO>> loanRepayDetailMap = shouldCompensateRepayList.stream()
                    .collect(Collectors.groupingBy(LoanRepayDetailDO::getBillNo));
            loanRepayDetailMap.forEach((billNo, repayDetailDOS) -> {
                // 代偿文件 理论上只有一条
                checkAndCompensate(fileContext, billNo, repayDetailDOS);
            });
        }
    }

    /**
     * 校验并执行还款前代偿
     *
     * @param fileContext    还款文件
     * @param billNo         借据号
     * @param repayDetailDOS 还款明细
     */
    private void checkAndCompensate(RepayFileContext fileContext, String billNo, List<LoanRepayDetailDO> repayDetailDOS) {
        List<LoanCompensateFileDO> loanCompensateFileDOS = daoFactory.getDao(ILoanCompensateFileDao.class)
                .findByBillNo(
                        billNo,
                        fileContext.getUid(),
                        Lists.newArrayList(FileTaskStatusEnum.INIT.name(), FileTaskStatusEnum.FAIL.name())
                );
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loanCompensateFileDOS) && loanCompensateFileDOS.size() == 1, ErrorResponseEnum.FILE_DATA_NOT_EXIST, "代偿数据缺失");
        LoanCompensateFileDO compensateFileDO = loanCompensateFileDOS.get(0);

        // 代偿前校验
        List<LoanCompensateDetailFileDO> compensateDetailFileDOS = daoFactory.getDao(ILoanCompensateDetailFileDao.class)
                .findAllByCondition(
                        compensateFileDO.getBatchNo(),
                        compensateFileDO.getBizKey(),
                        compensateFileDO.getUid()
                );
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(compensateDetailFileDOS), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "代偿明细数据缺失");
        if (compensateFileDO.getCompensateType() == CompensateType.LOAN) {
            OptionalInt min = compensateDetailFileDOS.stream().mapToInt(LoanCompensateDetailFileDO::getTermNo).min();
            ExceptionUtils.checkArgument(min.isPresent(), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "获取最小期数失败");
            OptionalInt repayMin = repayDetailDOS.stream().mapToInt(LoanRepayDetailDO::getTermNo).min();
            ExceptionUtils.checkArgument(repayMin.isPresent(), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "获取最小期数失败");
            ExceptionUtils.checkArgument(min.getAsInt() <= repayMin.getAsInt(), "回购期数大于代偿后还款期数");
        } else {
            List<Integer> compensateTermNos = compensateDetailFileDOS.stream()
                    .map(LoanCompensateDetailFileDO::getTermNo).collect(Collectors.toList());
            // ~ 判断需代偿期数是否都有代偿明细
            repayDetailDOS.forEach(repayDetailDO -> ExceptionUtils.checkArgument(compensateTermNos
                    .contains(repayDetailDO.getTermNo()), ErrorResponseEnum.FILE_DATA_NOT_EXIST, "代偿明细数据缺失"));
        }
        // ~ 执行代偿
        CompensateFileContext compensateContext = new CompensateFileContext();
        compensateContext.setId(String.valueOf(compensateFileDO.getId()));
        compensateContext.setUid(compensateFileDO.getUid());
        compensateContext.setLoanCompensateFileDO(compensateFileDO);
        compensateContext.setLoanCompensateDetailFileDOS(compensateDetailFileDOS);

        compensate(compensateContext);
        loanFileIncomeRepositoryProxy.saveCompensateFile(
                Collections.singletonList(compensateFileDO),
                FileTaskStatusEnum.SUCCESS.name(),
                null
        );
    }

    /**
     * repay
     *
     * @param fileContext fileContext
     * @param repayFileDO repayFileDO
     */
    public void repay(RepayFileContext fileContext, LoanRepayFileDO repayFileDO) {
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(fileContext.getTermFileDoMap()), "Term detail is empty");

        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(fileContext.getRepayDetailMap())
                        && CollectionUtils.isNotEmpty(fileContext.getRepayDetailMap().get(repayFileDO.getRepaySerialNo())),
                "Repay detail is empty");
        List<LoanRepayDetailDO> repayDetailDOList = fileContext.getRepayDetailMap().get(repayFileDO.getRepaySerialNo());

        Set<String> billNos = repayDetailDOList.stream().map(LoanRepayDetailDO::getBillNo).collect(Collectors.toSet());
        //资金账未结清才还款
        List<LoanFundDO> loans = fundLoanQueryService.findLoan(repayFileDO.getUid(), new ArrayList<>(billNos));
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loans), "获取资金账数据失败");
        fundRepay(fileContext, repayFileDO, loans, billNos, repayDetailDOList);
        //客户账记账
        RepayBO repayBO = customerRepay(loans, repayDetailDOList, repayFileDO, fileContext.getTermFileDoMap());
        //客户账扣款记账
        deductIncome(repayBO);
    }

    private void fundRepay(RepayFileContext fileContext, LoanRepayFileDO repayFileDO, List<LoanFundDO> loans,
                           Set<String> billNos, List<LoanRepayDetailDO> repayDetailDOList) {
        // 查询分期，过滤对资结清的分期
        Map<String, List<TermBO>> termMap = termFundQueryService.loadTermMap(repayFileDO.getUid(), new ArrayList<>(billNos));
        Map<String, Map<Integer, TermBO>> termMapMap = termMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .collect(Collectors.toMap(TermBO::getTermNo, Function.identity()))));
        List<LoanRepayDetailDO> needRepayDetails = repayDetailDOList.stream()
                .filter(repayDetailDO -> {
                    TermBO termBO = termMapMap.get(repayDetailDO.getBillNo()).get(repayDetailDO.getTermNo());
                    return !termBO.getTermStatus().isEnd();
                }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(needRepayDetails)) {
            return;
        }
        List<String> filterBillNos = needRepayDetails.stream().map(LoanRepayDetailDO::getBillNo).collect(Collectors.toList());
        List<LoanFundDO> filterFundDos = loans.stream()
                .filter(loanFundDO -> filterBillNos.contains(loanFundDO.getBillNo()))
                .collect(Collectors.toList());
        LoanRepayFileDO needRepayFile = LoanRepayFileConvert.INSTANCE.convertLoanRepayFileDO(repayFileDO);
        needRepayFile.setRepayAmount(needRepayDetails.stream().mapToInt(LoanRepayDetailDO::repayTotal).sum());
        //入账应结算
        fundRepaySchdActual(termMap, filterFundDos, needRepayDetails, needRepayFile, fileContext.getTermFileDoMap());
        //入账实结算
        fundRepay(termMap, filterFundDos, needRepayDetails, needRepayFile, fileContext.getTermFileDoMap());
    }

    /**
     * 代偿执行
     *
     * @param fileContext fileContext
     */
    public void compensate(CompensateFileContext fileContext) {
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(fileContext.getLoanCompensateDetailFileDOS()), "compensate detail is empty");
        LoanCompensateFileDO compensateFileDO = fileContext.getLoanCompensateFileDO();
        //资金账未结清才还款
        LoanFundDO loan = fundLoanQueryService.findLoan(compensateFileDO.getUid(), compensateFileDO.getBillNo());
        if (loan.getLoanStatus().isEnd()) {
            return;
        }
        List<TermBO> termBOS = termFundQueryService.loadTermMap(compensateFileDO.getUid(), Lists.newArrayList(compensateFileDO.getBillNo())).get(compensateFileDO.getBillNo());
        //入账应结算
        fundRepaySchdActual(fileContext, termBOS, loan);
        //入账实结算
        fundRepay(fileContext, termBOS, loan);
        //打标
        obtainedTag(fileContext);
    }

    /**
     * deductIncome
     *
     * @param repayBO repayBO
     */
    private void deductIncome(RepayBO repayBO) {
        DeductBO deductBO = new DeductBO();
        deductBO.setUid(repayBO.getUid());
        deductBO.setDeductInfoList(FileDataMapper.INSTANCE.convertDeductInfo(repayBO.getRepayDeductList()));
        List<LoanCodeDO> loanCodeDOS = deductService.deductIncome(deductBO);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loanCodeDOS), "扣款记账失败");
    }

    /**
     * fundRepaySchdActual
     *
     * @param termMap           分期
     * @param loans             借据
     * @param repayDetailDOList 还款明细
     * @param repayFileDO       还款文件
     * @param termFileDoMap     还款计划文件
     */
    private void fundRepaySchdActual(Map<String, List<TermBO>> termMap, List<LoanFundDO> loans,
                                     List<LoanRepayDetailDO> repayDetailDOList,
                                     LoanRepayFileDO repayFileDO,
                                     Map<String, List<LoanTermFileDO>> termFileDoMap) {
        RepayBO repayBO = buildRepayBO(RepayBO.RepayInterfaceType.APPLY, Indicator.N, Indicator.Y, termMap, loans, repayDetailDOList, repayFileDO, termFileDoMap);
        String schBizSerial = repayBO.getRepaySerialNo() + SCHD;
        repayBO.setRepaySerialNo(schBizSerial);
        repayBO.getRepayDeductList().forEach(
                deductBO -> deductBO.setDeductBizSerialNo(schBizSerial)
        );
        RepayApplyResp repayApplyResp = repayService.fundRepayApply(repayBO);
        ExceptionUtils.checkArgument(repayApplyResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayApplyResp.getRespDesc());

        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        repayBO.setLoanEventEnum(LoanEventEnum.REPAY);
        RepayIncomeResp repayIncomeResp = repayService.fundRepaySchdActualIncome(repayBO);
        ExceptionUtils.checkArgument(repayIncomeResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayIncomeResp.getRespDesc());

        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.CLEAR);
        RepayClearResp repayClearResp = repayService.fundRepayClear(repayBO);
        ExceptionUtils.checkArgument(repayClearResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayClearResp.getRespDesc());
    }

    /**
     * fundRepaySchdActual
     *
     * @param fileContext fileContext
     * @param termMap     termMap
     * @param loans       loans
     */
    private void fundRepaySchdActual(CompensateFileContext fileContext, List<TermBO> termList, LoanFundDO loan) {
        RepayBO repayBO = buildRepayBOCompensate(fileContext, RepayBO.RepayInterfaceType.INCOME, Indicator.Y, Indicator.Y, termList, loan);
        String schBizSerial = repayBO.getRepaySerialNo() + SCHD;
        repayBO.setRepaySerialNo(schBizSerial);
        repayBO.getRepayDeductList().forEach(
                deductBO -> deductBO.setDeductBizSerialNo(schBizSerial)
        );
        CompensateType compensateType = fileContext.getLoanCompensateFileDO().getCompensateType();
        if (compensateType == CompensateType.TERM) {
            repayBO.setLoanEventEnum(LoanEventEnum.REPAY_COMPENSATE);
        } else {
            repayBO.setLoanEventEnum(LoanEventEnum.BUYBACK);
        }
        RepayIncomeResp repayIncomeResp = repayService.fundRepaySchdActualIncome(repayBO);
        ExceptionUtils.checkArgument(repayIncomeResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayIncomeResp.getRespDesc());
    }

    /**
     * fundRepay
     *
     * @param fileContext fileContext
     * @param termMap     termBOS
     * @param loans       loan
     */
    private void fundRepay(CompensateFileContext fileContext, List<TermBO> termList, LoanFundDO loan) {
        RepayBO repayBO = buildRepayBOCompensate(fileContext, RepayBO.RepayInterfaceType.INCOME, Indicator.N, Indicator.N, termList, loan);
        CompensateType compensateType = fileContext.getLoanCompensateFileDO().getCompensateType();
        if (compensateType == CompensateType.TERM) {
            repayBO.setLoanEventEnum(LoanEventEnum.COMPENSATION_SETTLEMENT);
        } else {
            repayBO.setLoanEventEnum(LoanEventEnum.BUYBACK_SETTLEMENT);
        }
        RepayIncomeResp repayIncomeResp = repayService.fundRepayIncome(repayBO);
        ExceptionUtils.checkArgument(repayIncomeResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayIncomeResp.getRespDesc());

    }

    /**
     * fundRepay
     *
     * @param termMap           分期
     * @param loans             借据
     * @param repayDetailDOList 还款明细
     * @param repayFileDO       还款文件
     * @param termFileDoMap     还款计划文件
     */
    private void fundRepay(Map<String, List<TermBO>> termMap,
                           List<LoanFundDO> loans,
                           List<LoanRepayDetailDO> repayDetailDOList,
                           LoanRepayFileDO repayFileDO,
                           Map<String, List<LoanTermFileDO>> termFileDoMap) {
        RepayBO repayBO = buildRepayBO(RepayBO.RepayInterfaceType.APPLY, Indicator.N, Indicator.N, termMap, loans, repayDetailDOList, repayFileDO, termFileDoMap);
        RepayApplyResp repayApplyResp = repayService.fundRepayApply(repayBO);
        ExceptionUtils.checkArgument(repayApplyResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayApplyResp.getRespDesc());

        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        repayBO.setLoanEventEnum(LoanEventEnum.SETTLEMENT);
        RepayIncomeResp repayIncomeResp = repayService.fundRepayIncome(repayBO);
        ExceptionUtils.checkArgument(repayIncomeResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayIncomeResp.getRespDesc());

        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.CLEAR);
        RepayClearResp repayClearResp = repayService.fundRepayClear(repayBO);
        ExceptionUtils.checkArgument(repayClearResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayClearResp.getRespDesc());
    }

    /**
     * customerRepay
     *
     * @param fileContext fileContext
     * @param loans       loan
     * @return RepayBO
     */
    private RepayBO customerRepay(List<LoanFundDO> loans,
                                  List<LoanRepayDetailDO> repayDetailDOList,
                                  LoanRepayFileDO repayFileDO,
                                  Map<String, List<LoanTermFileDO>> termFileDoMap) {
        Set<String> billNos = loans.stream().map(LoanFundDO::getBillNo).collect(Collectors.toSet());
        Map<String, List<TermBO>> termMap = termQueryService.loadTermMap(repayFileDO.getUid(), Lists.newArrayList(billNos));
        RepayBO repayBO = buildRepayBO(RepayBO.RepayInterfaceType.APPLY, Indicator.N, Indicator.N, termMap, loans, repayDetailDOList, repayFileDO, termFileDoMap);
        RepayApplyResp repayApplyResp = repayService.repayApply(repayBO);
        ExceptionUtils.checkArgument(repayApplyResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayApplyResp.getRespDesc());

        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        RepayIncomeResp repayIncomeResp = repayService.repayIncome(repayBO);
        ExceptionUtils.checkArgument(repayIncomeResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayIncomeResp.getRespDesc());

        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.CLEAR);
        RepayClearResp repayClearResp = repayService.repayClear(repayBO);
        ExceptionUtils.checkArgument(repayClearResp.getRespCode().equals(String.valueOf(ErrorResponseEnum.SUCCESS.getCode())), repayClearResp.getRespDesc());
        return repayBO;
    }

    /**
     * customerRepay
     *
     * @param fileContext fileContext
     * @param termBOS     分期明细
     */
    private void obtainedTag(CompensateFileContext fileContext) {
        LoanCompensateFileDO compensateFileDO = fileContext.getLoanCompensateFileDO();
        List<LoanCompensateDetailFileDO> compensateDetailFileDOS = fileContext.getLoanCompensateDetailFileDOS();
        List<TermBO> termBOS = termQueryService.loadTerm(compensateFileDO.getUid(), compensateFileDO.getBillNo());
        Map<Integer, TermBO> termBOMap = termBOS.stream()
                .collect(Collectors.toMap(TermBO::getTermNo, Function.identity()));
        AssetTaggingBo assetTaggingBo = buildAssetTaggingBo(fileContext, compensateDetailFileDOS, termBOMap, compensateFileDO);
        tagService.tagIncome(assetTaggingBo);
    }

    /**
     * 构建归属标打标BO
     *
     * @param fileContext             代偿上下文
     * @param compensateDetailFileDOS 代偿明细
     * @param termBOMap               分期明细
     * @param compensateFileDO        代偿文件
     * @return AssetTaggingBo
     */
    private static AssetTaggingBo buildAssetTaggingBo(CompensateFileContext fileContext, List<LoanCompensateDetailFileDO> compensateDetailFileDOS,
                                                      Map<Integer, TermBO> termBOMap, LoanCompensateFileDO compensateFileDO) {
        AssetTaggingBo assetTaggingBo = new AssetTaggingBo();
        assetTaggingBo.setUid(fileContext.getUid());
        assetTaggingBo.setBillNo(fileContext.getLoanCompensateFileDO().getBillNo());
        assetTaggingBo.setBatchNo(fileContext.getLoanCompensateFileDO().getBizKey());
        List<TermTaggingBo> termTaggingBos = compensateDetailFileDOS.stream()
                .map(compensateDetailFileDO -> {
                    return buildTermTaggingBo(termBOMap, compensateDetailFileDO, compensateDetailFileDO.getTermNo());
                })
                .collect(Collectors.toList());
        // 回购，缩期场景补全其他分期的获取标
        if (compensateDetailFileDOS.size() == 1 && compensateFileDO.getCompensateType() == CompensateType.LOAN) {
            LoanCompensateDetailFileDO compensateDetailFileDO = compensateDetailFileDOS.get(0);
            for (int i = 1; i <= termBOMap.size(); i++) {
                if (compensateDetailFileDO.getTermNo() >= i) {
                    continue;
                }
                TermTaggingBo termTaggingBo = buildTermTaggingBo(termBOMap, compensateDetailFileDO, i);
                termTaggingBos.add(termTaggingBo);
            }
        }
        assetTaggingBo.setAssetTaggingList(termTaggingBos);
        return assetTaggingBo;
    }

    /**
     * 构建归属标打标BO
     *
     * @param termBOMap              分期明细
     * @param compensateFileDO       代偿文件
     * @param compensateDetailFileDO 代偿明细
     * @param termNo                 分期编号
     * @return TermTaggingBo
     */
    private static TermTaggingBo buildTermTaggingBo(Map<Integer, TermBO> termBOMap,
                                                    LoanCompensateDetailFileDO compensateDetailFileDO,
                                                    Integer termNo) {
        TermTaggingBo termTaggingBo = new TermTaggingBo();
        termTaggingBo.setTermId(termBOMap.get(termNo).getTermId());
        termTaggingBo.setTagKind(TagKind.O);
        termTaggingBo.setTagType(compensateDetailFileDO.getCompensateType() == CompensateType.LOAN ? TagType.BUYBACK : TagType.COMPENSATE);
        termTaggingBo.setTagTime(DateUtil.toDate(LocalDateUtil.nowWithTargetDate(DateUtil.toLocalDate(compensateDetailFileDO.getCompensateDate()))));
        ObtainedLabelContext obtainedContext = new ObtainedLabelContext();
        obtainedContext.setBuyBackAmount(termBOMap.get(termNo).getUnpaidAmount());
        termTaggingBo.setTagContent(JSON.toJSONString(obtainedContext));
        return termTaggingBo;
    }

    /**
     * 构建还款BO
     *
     * @param interfaceType     接口类型
     * @param compensate        是否补偿
     * @param schdActual        是否是计划还款
     * @param termMap           分期明细
     * @param loans             订单
     * @param repayDetailDOList 还款明细
     * @param repayFileDO       还款文件
     * @param termFileDoMap     期文件
     * @return RepayBO
     */
    private RepayBO buildRepayBO(RepayBO.RepayInterfaceType interfaceType,
                                 Indicator compensate, Indicator schdActual,
                                 Map<String, List<TermBO>> termMap, List<LoanFundDO> loans,
                                 List<LoanRepayDetailDO> repayDetailDOList,
                                 LoanRepayFileDO repayFileDO,
                                 Map<String, List<LoanTermFileDO>> termFileDoMap) {
        RepayBO repayBO = FileDataMapper.INSTANCE.convertRepayBO(repayFileDO);
        repayBO.setCompensate(compensate);
        repayBO.setTrial(Indicator.N);
        repayBO.setInterfaceType(interfaceType);
        repayBO.setSchdActual(schdActual);
        Map<String, List<LoanRepayDetailDO>> repayDetailMap = repayDetailDOList.stream().collect(Collectors.groupingBy(LoanRepayDetailDO::getBillNo));
        List<RepayLoanBO> repayLoanBOS = loans.stream()
                .map(loan -> RepayUtilService.buildRepayLoanBO(repayFileDO, repayDetailMap.get(loan.getBillNo()),
                        termMap.get(loan.getBillNo()),
                        buildRepayRecharge(termMap.get(loan.getBillNo()), repayDetailMap.get(loan.getBillNo()), loan.getBillNo(), termFileDoMap)))
                .collect(Collectors.toList());
        repayBO.setRepayLoanList(repayLoanBOS);
        // 设置回灌还款时间
        repayBO.setRechargeRepayTime(repayFileDO.getRepayTime());

        int repayTotal = repayDetailDOList.stream().mapToInt(LoanRepayDetailDO::repayTotal).sum();
        repayBO.setRepayDeductList(Lists.newArrayList(buildRepayDeductBO(repayFileDO.getRepayTime(), repayFileDO.getRepaySerialNo(), loans.get(0), repayTotal)));
        return repayBO;
    }

    /**
     * buildRepayBOCompensate
     *
     * @param fileContext   fileContext
     * @param interfaceType interfaceType
     * @param compensate    compensate
     * @param schdActual    schdActual
     * @param loans         loans
     * @param termMap       termMap
     * @return RepayBO
     */
    private RepayBO buildRepayBOCompensate(CompensateFileContext fileContext, RepayBO.RepayInterfaceType interfaceType,
                                           Indicator compensate, Indicator schdActual, List<TermBO> terms, LoanFundDO loan) {
        LoanCompensateFileDO compensateFileDO = fileContext.getLoanCompensateFileDO();
        RepayBO repayBO = FileDataMapper.INSTANCE.convertRepayBO(compensateFileDO);
        repayBO.setCompensate(compensate);
        repayBO.setTrial(Indicator.N);
        repayBO.setInterfaceType(interfaceType);
        repayBO.setSchdActual(schdActual);
        List<LoanCompensateDetailFileDO> compensateDetailFileDOS = fileContext.getLoanCompensateDetailFileDOS();
        RepayLoanBO repayLoanBOS = buildRepayLoanBO(compensateFileDO, compensateDetailFileDOS
                , terms, buildRepayRecharge(fileContext, terms));
        repayBO.setRepayLoanList(Lists.newArrayList(repayLoanBOS));
        repayBO.setRechargeRepayTime(fileContext.getLoanCompensateFileDO().getCompensateDate());
        int repayTotal = compensateFileDO.getCompensateAmount();
        repayBO.setRepayDeductList(Lists.newArrayList(buildRepayDeductBO(LocalDateUtil
                        .toDate(LocalDateUtil.nowWithTargetDate(DateUtil.toLocalDate(compensateFileDO.getCompensateDate()))),
                compensateFileDO.getBizKey(), loan, repayTotal)));
        return repayBO;
    }


    /**
     * buildRepayDeductBO
     *
     * @param deductSuccessTime deductSuccessTime
     * @param deductBizSerialNo deductBizSerialNo
     * @param loan              loan
     * @param repayTotal        repayTotal
     * @return RepayDeductBO
     */
    private RepayDeductBO buildRepayDeductBO(Date deductSuccessTime, String deductBizSerialNo, LoanFundDO loan, int repayTotal) {
        RepayDeductBO repayDeductBO = new RepayDeductBO();
        repayDeductBO.setDeductAmount(repayTotal);
        repayDeductBO.setLeftDeductAmount(repayTotal);
        repayDeductBO.setDeductSuccessTime(deductSuccessTime);
        // 文件回灌全是 合作伙伴扣款
        repayDeductBO.setDeductWayEnum(DeductWayEnum.FUND_DEDUCT);
        repayDeductBO.setDeductChannel(loan.getAssetId());
        repayDeductBO.setDeductBizSerialNo(deductBizSerialNo);
        return repayDeductBO;
    }


    /**
     * 构建还款文件
     *
     * @param loanCompensateFileDO    代偿文件
     * @param compensateDetailFileDOS 代偿明细文件
     * @param termBOS                 分期计划
     * @param rechargeBOList          回灌分期计划
     * @return RepayLoanBO
     */
    private RepayLoanBO buildRepayLoanBO(LoanCompensateFileDO loanCompensateFileDO,
                                         List<LoanCompensateDetailFileDO> compensateDetailFileDOS,
                                         List<TermBO> termBOS,
                                         List<RepayTermRechargeBO> rechargeBOList) {
        Map<Integer, String> termIdMap = termBOS.stream().collect(Collectors.toMap(TermBO::getTermNo, TermBO::getTermId));
        RepayLoanBO repayLoanBO = new RepayLoanBO();
        repayLoanBO.setRecharge(Indicator.Y);
        repayLoanBO.setBillNo(loanCompensateFileDO.getBillNo());
        List<RepayTermBO> repayTermBOS = compensateDetailFileDOS.stream()
                .map(it -> RepayUtilService.buildRepayTermBo(it.getTermNo(), termIdMap))
                .collect(Collectors.toList());
        List<RepayTermBO> termBOList = RepayUtilService.buildRepayTermBoByRechargeBo(rechargeBOList, repayTermBOS, termIdMap);
        if (CollectionUtils.isNotEmpty(termBOList)) {
            repayTermBOS.addAll(termBOList);
        }
        repayLoanBO.setRepayTermList(repayTermBOS);
        // 计算还款模式
        Map<RepaySceneEnum, Set<Integer>> repaySceneMap = RepayUtilService.repaySceneEnum(repayTermBOS, termBOS,
                loanCompensateFileDO.getCompensateDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        repayTermBOS.forEach(it -> {
            it.setRepaySceneEnum(buildRepayScene(it, repaySceneMap));
        });
        repayLoanBO.setRepayTermRechargeList(rechargeBOList);
        return repayLoanBO;
    }


    /**
     * buildRepayScene
     *
     * @param repayFileDO repayFileDO
     * @return RepaySceneEnum
     */
    private RepaySceneEnum buildRepayScene(RepayTermBO repayTermBO, Map<RepaySceneEnum, Set<Integer>> repaySceneMap) {
        Optional<RepaySceneEnum> first = repaySceneMap.keySet().stream().filter(repaySceneEnum -> repaySceneMap.get(repaySceneEnum).contains(repayTermBO.getTermNo())).findFirst();
        ExceptionUtils.checkArgument(first.isPresent(), "还款模式不存在" + repayTermBO.getTermId());
        return first.get();
    }


    /**
     * buildSyncTermBO
     *
     * @param context context
     * @return SyncTermBO
     */
    private SyncTermBO buildSyncTermBO(LoanFileContext context) {
        SyncTermBO syncTermBO = new SyncTermBO();
        List<SyncTermItemBO> syncTermItemBOS = FileDataMapper.INSTANCE.convertSyncTermItemBO(context.getLoanTermFileDOList());
        syncTermBO.setSyncTermItemBOS(syncTermItemBOS);
        syncTermBO.setUid(context.getLoanFileDO().getUid());
        syncTermBO.setBillNo(context.getLoanFileDO().getBillNo());
        syncTermBO.setAdjustSerialNo(SimpleUUIDUtils.generator());
        return syncTermBO;
    }

    /**
     * buildLendIncomeReq
     *
     * @param fileContext   fileContext
     * @param zhxFundCfgBo  zhxFundCfgBo
     * @param guaranteeBank guaranteeBank
     * @return LendIncomeReq
     */
    private LendIncomeReq buildLendIncomeReq(LendFileContext fileContext, ZhxFundCfgBo zhxFundCfgBo, GuaranteeBankInfoDO guaranteeBank) {
        LendIncomeReq lendIncomeReq = new LendIncomeReq();
        lendIncomeReq.setCustomerNo(fileContext.getCustomerNo());
        lendIncomeReq.setUid(fileContext.getLendFileDO().getUid());
        lendIncomeReq.setRechargeWithdrawDate(fileContext.getLendFileDO().getWithdrawDate());
        lendIncomeReq.setReqSerial(fileContext.getLendFileDO().getExBizOrderId());
        lendIncomeReq.setBizSerial(fileContext.getLendFileDO().getExBizOrderId());
        WithdrawInfo withdrawInfo = FileDataMapper.INSTANCE.convertWithdrawInfo(fileContext.getLendFileDO());
        withdrawInfo.setCollaborativeEntity(guaranteeBank.getCollaborativeEntity());
        withdrawInfo.setGuaranteeCompany(zhxFundCfgBo.getGuaranteeCompany());
        lendIncomeReq.setWithdraw(withdrawInfo);
        lendIncomeReq.setRechargeTermList(FileDataMapper.INSTANCE.convertRechargeTerm(fileContext.getLoanTermFileDOList()));
        return lendIncomeReq;
    }

    /**
     * buildFundLendIncomeReq
     *
     * @param fileContext   fileContext
     * @param zhxFundCfgBo  zhxFundCfgBo
     * @param guaranteeBank guaranteeBank
     * @return FundLendIncomeReq
     */
    private FundLendIncomeReq buildFundLendIncomeReq(LendFileContext fileContext, ZhxFundCfgBo zhxFundCfgBo, GuaranteeBankInfoDO guaranteeBank) {
        FundLendIncomeReq lendIncomeReq = new FundLendIncomeReq();
        lendIncomeReq.setCustomerNo(fileContext.getCustomerNo());
        lendIncomeReq.setUid(fileContext.getLendFileDO().getUid());
        lendIncomeReq.setRechargeWithdrawDate(fileContext.getLendFileDO().getWithdrawDate());
        lendIncomeReq.setReqSerial(fileContext.getLendFileDO().getExBizOrderId());
        lendIncomeReq.setBizSerial(fileContext.getLendFileDO().getExBizOrderId());
        FundWithdrawInfo fundWithdrawInfo = FileDataMapper.INSTANCE.convertFundWithdrawInfo(fileContext.getLendFileDO());
        fundWithdrawInfo.setRealFundCostIntRate(zhxFundCfgBo.getRealFundCostIntRate());
        fundWithdrawInfo.setGuaranteeCompany(zhxFundCfgBo.getGuaranteeCompany());
        fundWithdrawInfo.setCollaborativeEntity(guaranteeBank.getCollaborativeEntity());
        lendIncomeReq.setWithdraw(fundWithdrawInfo);
        lendIncomeReq.setRechargeTermList(FileDataMapper.INSTANCE.convertRechargeTerm(fileContext.getLoanTermFileDOList()));
        return lendIncomeReq;
    }

    /**
     * findGuaranteeBank
     *
     * @param bank         bank
     * @param assetId      assetId
     * @param zhxFundCfgBo zhxFundCfgBo
     * @return GuaranteeBankInfoDO
     */
    private GuaranteeBankInfoDO findGuaranteeBank(String bank, String assetId, ZhxFundCfgBo zhxFundCfgBo) {
        IGuaranteeBankInfoDao dao = daoFactory.getDao(IGuaranteeBankInfoDao.class);
        GuaranteeBankInfoDO guaranteeBankInfo = dao.findGuaranteeBankInfo(bank, assetId, zhxFundCfgBo.getGuaranteeModel());
        ExceptionUtils.checkArgument(guaranteeBankInfo != null, "合作主体不存在");
        return guaranteeBankInfo;
    }

    /**
     * buildRepayRecharge
     *
     * @param termBOS           termBOS
     * @param billNo            billNo
     * @param repayDetailDOList repayDetailDOList
     * @param loanTermMap       loanTermMap
     * @return List<RepayTermRechargeBO>
     */
    private List<RepayTermRechargeBO> buildRepayRecharge(List<TermBO> termBOS,
                                                         List<LoanRepayDetailDO> repayDetailDOList,
                                                         String billNo,
                                                         Map<String, List<LoanTermFileDO>> loanTermMap) {
        //构建还款调整明细
        List<SyncTermItemBO> syncTermItemBOS = FileDataMapper.INSTANCE.convertSyncTermItemBO(loanTermMap.get(billNo));
        syncTermItemBOS = AdjustUtilService.rechargeEarlySettleEnhance(syncTermItemBOS, termBOS);
        List<RepayTermRechargeBO> rechargeBOList = FileDataMapper.INSTANCE.convertRepayRechargeBO(syncTermItemBOS);
        //还款入账分期
        Map<Integer, LoanRepayDetailDO> repayMap = repayDetailDOList.stream()
                .collect(Collectors.toMap(LoanRepayDetailDO::getTermNo, item -> item));
        //以调整分期作为还款
        for (RepayTermRechargeBO item : rechargeBOList) {
            if (repayMap.containsKey(item.getTermNo())) {
                //复制还款入账明细
                LoanRepayDetailDO detailDO = repayMap.get(item.getTermNo());
                FileDataMapper.INSTANCE.copyRepayTermRechargeBO(detailDO, item);
            } else {
                //只有调整，设置还款金额是0
                item.initRepay();
            }
        }
        return rechargeBOList;
    }

    /**
     * 构建还款回灌对象
     *
     * @param fileContext fileContext
     * @param termBOS     termBOS
     * @return List<RepayTermRechargeBO>
     */
    private List<RepayTermRechargeBO> buildRepayRecharge(CompensateFileContext fileContext,
                                                         List<TermBO> termBOS) {
        LoanCompensateFileDO compensateFileDO = fileContext.getLoanCompensateFileDO();
        List<LoanCompensateDetailFileDO> compensateDetailFileDOS = fileContext.getLoanCompensateDetailFileDOS();
        // ~ 校验代偿金额
        if (compensateFileDO.getCompensateType() == CompensateType.LOAN) {
            int compensatePrin = compensateDetailFileDOS.stream().mapToInt(LoanCompensateDetailFileDO::getCompensatePrin).sum();
            // ~ 校验待还本金和回购本金一致
            int unpaidPrincipal = termBOS.stream()
                    .mapToInt(TermBO::getUnpaidPrincipal)
                    .sum();
            ExceptionUtils.checkArgument(unpaidPrincipal == compensatePrin, ErrorResponseEnum.COMPENSATE_CHECK_NULL,
                    String.format("待还本金不一致,订单：%s,待还本金：%s,回购金额：%s", compensateFileDO.getBillNo(), unpaidPrincipal, compensatePrin));
        } else {
            ExceptionUtils.checkArgument(compensateDetailFileDOS.size() == 1, ErrorResponseEnum.COMPENSATE_CHECK_NULL, "代偿只能单期代偿");
            int compensatePrin = compensateDetailFileDOS.get(0).getCompensatePrin();
            // ~ 校验待还本金和代偿本金一致
            Optional<TermBO> first = termBOS.stream().filter(termBO -> termBO.getTermNo().equals(compensateDetailFileDOS.get(0).getTermNo())).findFirst();
            ExceptionUtils.checkArgument(first.isPresent() && first.get().getUnpaidPrincipal().equals(compensatePrin), ErrorResponseEnum.COMPENSATE_CHECK_NULL,
                    String.format("代偿本金不等于待还本金,订单：%s", compensateFileDO.getBillNo()));
        }
        //回购缩期场景补全分期
        if (compensateFileDO.getCompensateType() == CompensateType.LOAN && compensateDetailFileDOS.size() == 1) {
            LoanCompensateDetailFileDO compensateDetailFileDO = compensateDetailFileDOS.get(0);
            //~ 校验待还最小期数=回购开始期数
            OptionalInt min = termBOS.stream()
                    .filter(item -> !item.getTermStatus().isEnd())
                    .mapToInt(TermBO::getTermNo)
                    .min();
            ExceptionUtils.checkArgument(min.isPresent(), ErrorResponseEnum.COMPENSATE_CHECK_NULL,
                    String.format("订单已结清,订单：%s", compensateFileDO.getBillNo()));
            ExceptionUtils.checkArgument(min.getAsInt() == compensateDetailFileDO.getTermNo(), ErrorResponseEnum.COMPENSATE_CHECK_NULL,
                    String.format("待还最小期数不一致,订单：%s,待还最小期数：%s,回购开始期数：%s", compensateFileDO.getBillNo(), min.getAsInt(), compensateDetailFileDO.getTermNo()));
            return termBOS.stream()
                    .filter(item -> !item.getTermStatus().isEnd())
                    .sorted(Comparator.comparingInt(TermBO::getTermNo))
                    .map(item -> {
                        if (item.getTermNo().equals(compensateDetailFileDO.getTermNo())) {
                            return getRepayTermRechargeBO(compensateDetailFileDO, item);
                        } else {
                            return initEmptyTermRechargeBo(item.getTermNo());
                        }
                    })
                    .collect(Collectors.toList());
        } else {
            LoanCompensateDetailFileDO compensateDetailFileDO = compensateDetailFileDOS.get(0);
            Optional<TermBO> first = termBOS.stream().filter(termBO -> termBO.getTermNo().equals(compensateDetailFileDO.getTermNo())).findFirst();
            ExceptionUtils.checkArgument(first.isPresent(), "获取分期失败");
            return Collections.singletonList(getRepayTermRechargeBO(compensateDetailFileDO, first.get()));
        }
    }

    /**
     * 获取还款入账明细
     *
     * @param compensateDetailFileDO 代偿文件
     * @param termBO                 TermBO
     * @return RepayTermRechargeBO
     */
    private RepayTermRechargeBO getRepayTermRechargeBO(LoanCompensateDetailFileDO compensateDetailFileDO,
                                                       TermBO termBO) {
        RepayTermRechargeBO repayTermRechargeBO = new RepayTermRechargeBO();
        repayTermRechargeBO.setRepayPrincipal(compensateDetailFileDO.getCompensatePrin());
        repayTermRechargeBO.setRepayInterest(compensateDetailFileDO.getCompensateInt());
        repayTermRechargeBO.setRepayGuaranteeFee(compensateDetailFileDO.getCompensateGuarFee());
        repayTermRechargeBO.setRepayPen(compensateDetailFileDO.getCompensatePen());
        repayTermRechargeBO.setRepayPreFee(0);
        repayTermRechargeBO.setTermNo(compensateDetailFileDO.getTermNo());
        repayTermRechargeBO.setPrincipal(DigitalUtils.plus(termBO.getPaidPrincipal(), compensateDetailFileDO.getCompensatePrin()));
        repayTermRechargeBO.setInterest(DigitalUtils.plus(termBO.getPaidInterest(), compensateDetailFileDO.getCompensateInt()));
        repayTermRechargeBO.setGuaranteeFee(DigitalUtils.plus(termBO.getPaidGuaranteeFee(), compensateDetailFileDO.getCompensateGuarFee()));
        repayTermRechargeBO.setPen(DigitalUtils.plus(termBO.getPaidPenalty(), compensateDetailFileDO.getCompensatePen()));
        repayTermRechargeBO.setPreFee(0);
        return repayTermRechargeBO;
    }

    /**
     * 获取还款入账明细
     *
     * @param compensateDetailFileDO 代偿文件
     * @return RepayTermRechargeBO
     */
    private RepayTermRechargeBO initEmptyTermRechargeBo(Integer termNo) {
        RepayTermRechargeBO repayTermRechargeBO = new RepayTermRechargeBO();
        repayTermRechargeBO.setRepayPrincipal(0);
        repayTermRechargeBO.setRepayInterest(0);
        repayTermRechargeBO.setRepayGuaranteeFee(0);
        repayTermRechargeBO.setRepayPen(0);
        repayTermRechargeBO.setRepayPreFee(0);
        repayTermRechargeBO.setTermNo(termNo);
        repayTermRechargeBO.setPrincipal(0);
        repayTermRechargeBO.setInterest(0);
        repayTermRechargeBO.setGuaranteeFee(0);
        repayTermRechargeBO.setPen(0);
        repayTermRechargeBO.setPreFee(0);
        return repayTermRechargeBO;
    }

}
