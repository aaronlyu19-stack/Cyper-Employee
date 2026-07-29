package cn.caijiajia.loancore.component.processor.logincome.repay;

import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.adapter.repay.RepayIncomeAdapter;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 还款计算
 *
 * @description: RepayCalculatorProcessor
 * @author: zfl
 * @create: 2026-01-16 09:58
 **/
@Component
public class LogRepayCalculatorProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private RepayIncomeAdapter repayIncomeAdapter;
    @Autowired
    private RepayMapperProxy repayMapperProxy;
    @Autowired
    private RepayUtilService repayUtilService;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        LoanLogDTO loanLog = context.getLoanLog();
        List<TermLogDTO> termLogDTOS = context.getTermLog();
        LoanDO preLoanDO = context.getPreLoanDO();
        List<TermExtDO> preTermExtDOList = context.getPreTermExtDOList();
        List<TermDO> preTermDOList = context.getPreTermDOList();
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(preTermExtDOList, TermExtDO::getTermId);

        // 构建上期分期BO列表（快照）
        List<TermBO> preTermBoList = CollectionUtils.isEmpty(context.getTermBoList())
                ? preTermDOList.stream()
                .map(preTerm -> LoanQueryMapper.INSTANCE.convertTerm(preTerm, termExtDOMap.get(preTerm.getTermId())))
                .collect(Collectors.toList())
                : context.getTermBoList();
        // 复制上期数据
        List<TermBO> postTermBoList = repayMapperProxy.copyFromTermBO(preTermBoList);

        LoanBO postLoanBO = LoanQueryMapper.INSTANCE.convertLoan(preLoanDO);
        context.setTermBoList(postTermBoList);

        List<LoanRepayDetailDO> loanRepayDetailDOS = mockRepayDetailDOList(loanLog, termLogDTOS);
        Map<Integer, TermLogDTO> termLogMap = ClsCollectionUtil.toMap(termLogDTOS, TermLogDTO::getTermNo);
        RepayLoanBO repayLoanBO = RepayUtilService.buildRepayLoanBO(mockRepayFileDO(loanLog), loanRepayDetailDOS,
                postTermBoList, repayTermRechargeBOList(termLogMap, loanRepayDetailDOS));
        repayLoanBO.setRecharge(Indicator.Y);
        // 入账处理，更新termBO
        RepayIncomeByDeductBO repayIncomeByDeductBO = mockRepayIncomeByDeductBO(postLoanBO, postTermBoList, repayLoanBO, loanLog);
        int leftAmt = repayIncomeAdapter.incomeByDeduct(repayIncomeByDeductBO);
        ExceptionUtils.checkArgument(leftAmt == 0, "入账金额异常");
        Map<String, List<TermBO>> preInnerTermMap = ImmutableMap.of(postLoanBO.getBillNo(), preTermBoList);
        // 构建本次扣款最终订单变更明细
        List<LoanChangeBO> changeBOS = repayUtilService.transferChangeBOMap(repayIncomeByDeductBO.getLoanMap(), preInnerTermMap,
                repayIncomeByDeductBO.getTermsMap(), mockRepayBO(loanLog, repayIncomeByDeductBO), null);
        if (CollectionUtils.isEmpty(changeBOS)) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_DEDUCT_NOT_INCOME, String.format("扣款单：%s 未入账", loanLog.getAdjustId()));
        }
        // 构建LoanChangeBO
        LoanChangeBO loanChangeBO = CollectionUtils.isEmpty(changeBOS) ? null : changeBOS.get(0);
        context.setLoanChangeBO(loanChangeBO);

        // 提取各分期还款场景，保存到上下文供后续termLog使用
        if (CollectionUtils.isNotEmpty(repayLoanBO.getRepayTermList())) {
            Map<String, RepaySceneEnum> repaySceneMap = repayLoanBO.getRepayTermList().stream()
                    .collect(Collectors.toMap(RepayTermBO::getTermId, RepayTermBO::getRepaySceneEnum));
            context.setRepaySceneMap(repaySceneMap);
        }

        return ExecuteStatus.CONTINUE;
    }

    /**
     * 构建还款业务参数对象
     *
     * @param loanLog               订单日志
     * @param repayIncomeByDeductBO 入账信息
     * @return 还款业务参数对象
     */
    private RepayBO mockRepayBO(LoanLogDTO loanLog, RepayIncomeByDeductBO repayIncomeByDeductBO) {
        RepayBO repayBO = new RepayBO();
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        repayBO.setLoanEventEnum(LoanEventEnum.REPAY);
        repayBO.setRepaySerialNo(loanLog.getAdjustId());
        repayBO.setUid(loanLog.getUid());
        repayBO.setRepayDay(DateUtil.toLocalDate(loanLog.getDockingIncomeDate()));
        repayBO.setRepayAmount(BigDecimalUtil.intValue(loanLog.getRepayAmount()));
        repayBO.setRepayLoanList(repayIncomeByDeductBO.getRepayRechargeLoanBOList());
        repayBO.setRechargeRepayTime(loanLog.getDockingIncomeDate());
        return repayBO;

    }

    /**
     * 构建还款文件
     *
     * @param loanLog 订单日志
     * @return 还款文件
     */
    private LoanRepayFileDO mockRepayFileDO(LoanLogDTO loanLog) {
        LoanRepayFileDO repayFileDO = new LoanRepayFileDO();
        repayFileDO.setBatchNo("0");
        repayFileDO.setRepaySerialNo(loanLog.getAdjustId());
//        repayFileDO.setDeductType();
        repayFileDO.setUid(loanLog.getUid());
        repayFileDO.setRepayTime(loanLog.getDockingIncomeDate());
        repayFileDO.setRepayAmount(BigDecimalUtil.intValue(loanLog.getRepayAmount()));
        return repayFileDO;
    }

    /**
     * 构建还款明细列表
     *
     * @param loanLog     订单日志
     * @param termLogDTOS 分期日志列表
     * @return 还款明细列表
     */
    private List<LoanRepayDetailDO> mockRepayDetailDOList(LoanLogDTO loanLog, List<TermLogDTO> termLogDTOS) {
        return termLogDTOS.stream()
                .map(termLogDTO -> {
                    LoanRepayDetailDO detailDO = new LoanRepayDetailDO();
                    // 设置基本信息
                    detailDO.setBatchNo("0");
                    detailDO.setRepaySerialNo(loanLog.getAdjustId());
                    detailDO.setBillNo(termLogDTO.getBillNo());
                    detailDO.setUid(loanLog.getUid());
                    detailDO.setTermNo(termLogDTO.getTermNo());

                    // 设置还款金额（后值 - 前值 = 本次还款金额）
                    detailDO.setRepayPrin(BigDecimalUtil.intValue(
                            BigDecimalUtil.subtract(termLogDTO.getPostPaidPrin(), termLogDTO.getPrePaidPrin())));
                    detailDO.setRepayInt(BigDecimalUtil.intValue(
                            BigDecimalUtil.subtract(termLogDTO.getPostPaidInt(), termLogDTO.getPrePaidInt())));
                    detailDO.setRepayGuarfee(BigDecimalUtil.intValue(
                            BigDecimalUtil.subtract(termLogDTO.getPostPaidGuaranteeFee(), termLogDTO.getPrePaidGuarFee())));
                    detailDO.setRepayPen(BigDecimalUtil.intValue(
                            BigDecimalUtil.subtract(termLogDTO.getPostPaidPen(), termLogDTO.getPrePaidPen())));
                    detailDO.setRepayPreFee(BigDecimalUtil.intValue(
                            BigDecimalUtil.subtract(termLogDTO.getPostPaidPreFee(), termLogDTO.getPrePaidPreFee())));

                    // 设置代偿状态（默认为非代偿前还款）
                    detailDO.setCompensated(Indicator.N);

                    return detailDO;
                })
                .collect(Collectors.toList());
    }

    /**
     * 构建还款代偿列表
     *
     * @param loanRepayDetailDOS 还款文件明细
     * @param termLogMap         分期日志列表
     * @return 还款列表
     */
    public List<RepayTermRechargeBO> repayTermRechargeBOList(Map<Integer, TermLogDTO> termLogMap, List<LoanRepayDetailDO> loanRepayDetailDOS) {
        return loanRepayDetailDOS.stream()
                .map(repayDetailDO -> {
                    RepayTermRechargeBO repayTermRechargeBO = new RepayTermRechargeBO();
                    TermLogDTO termLogDTO = termLogMap.get(repayDetailDO.getTermNo());
                    repayTermRechargeBO.setRepayPrincipal(repayDetailDO.getRepayPrin());
                    repayTermRechargeBO.setRepayInterest(repayDetailDO.getRepayInt());
                    repayTermRechargeBO.setRepayGuaranteeFee(repayDetailDO.getRepayGuarfee());
                    repayTermRechargeBO.setRepayPen(repayDetailDO.getRepayPen());
                    repayTermRechargeBO.setRepayPreFee(repayDetailDO.getRepayPreFee());
                    repayTermRechargeBO.setTermNo(repayDetailDO.getTermNo());
                    repayTermRechargeBO.setPrincipal(BigDecimalUtil.intValue(termLogDTO.getPostSchdTotalPrin()));
                    repayTermRechargeBO.setInterest(BigDecimalUtil.intValue(termLogDTO.getPostSchdTotalInt()));
                    repayTermRechargeBO.setGuaranteeFee(BigDecimalUtil.intValue(termLogDTO.getPostSchdTotalGuarFee()));
                    repayTermRechargeBO.setPen(BigDecimalUtil.intValue(termLogDTO.getPostSchdTotalPen()));
                    repayTermRechargeBO.setPreFee(BigDecimalUtil.intValue(termLogDTO.getPostSchdTotalPreFee()));
                    return repayTermRechargeBO;
                })
                .collect(Collectors.toList());
    }

    private RepayIncomeByDeductBO mockRepayIncomeByDeductBO(LoanBO loan, List<TermBO> terms, RepayLoanBO repayLoanBO, LoanLogDTO loanLog) {
        RepayIncomeByDeductBO repayIncomeByDeductBO = new RepayIncomeByDeductBO();
        repayIncomeByDeductBO.setDeductBO(buildRepayDeductBO(loanLog));
        repayIncomeByDeductBO.setRepaySceneEnumListMap(RepayUtilService.orderRepayLoan(Lists.newArrayList(repayLoanBO)));
        repayIncomeByDeductBO.setLoanMap(ImmutableMap.of(loan.getBillNo(), loan));
        repayIncomeByDeductBO.setTermsMap(ImmutableMap.of(loan.getBillNo(), terms));
        repayIncomeByDeductBO.setRepayConfigMap(null);
        repayIncomeByDeductBO.setRepayRechargeLoanBOList(Lists.newArrayList(repayLoanBO));
        return repayIncomeByDeductBO;
    }

    private RepayDeductBO buildRepayDeductBO(LoanLogDTO loanLog) {
        RepayDeductBO repayDeductBO = new RepayDeductBO();
        repayDeductBO.setDeductAmount(BigDecimalUtil.intValue(loanLog.getRepayAmount()));
        repayDeductBO.setLeftDeductAmount(BigDecimalUtil.intValue(loanLog.getRepayAmount()));
        repayDeductBO.setDeductSuccessTime(loanLog.getDockingIncomeDate());
        // 文件回灌全是 合作伙伴扣款
        repayDeductBO.setDeductWayEnum(DeductWayEnum.PARTNER_DEDUCT);
        repayDeductBO.setDeductChannel(loanLog.getChannel());
        repayDeductBO.setDeductBizSerialNo(loanLog.getAdjustId());
        return repayDeductBO;
    }
}
