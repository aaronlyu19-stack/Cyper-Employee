package cn.caijiajia.loancore.component.service.repay;

import cn.caijiajia.loancore.common.req.RepayIncomeQueryReq;
import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.component.bo.common.RepayGrayConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.repay.context.*;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.enums.FundRepayApplyProcessorType;
import cn.caijiajia.loancore.function.enums.FundRepayClearProcessorType;
import cn.caijiajia.loancore.function.enums.FundRepayIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.FundRepaySchdActualIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.CompensateRepayProcessorType;
import cn.caijiajia.loancore.function.enums.processor.repay.RepayApplyProcessorType;
import cn.caijiajia.loancore.function.enums.processor.repay.RepayClearProcessorType;
import cn.caijiajia.loancore.function.enums.processor.repay.income.RepayIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.repay.income.RepayIncomeProcessorTypeV2;
import cn.caijiajia.loancore.function.enums.processor.repay.trial.RepayTrialProcessorType;
import cn.caijiajia.loancore.function.enums.processor.repay.trial.RepayTrialProcessorTypeV2;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 信贷账户相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/3
 */
@Service
public class RepayService {

    @Autowired
    private ProcessorChain processorChain;
    @Autowired
    @Setter
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private RepayMapperProxy repayMapperProxy;
    @Autowired
    private ConfigsProxy configsProxy;

    /**
     * 还款试算
     *
     * @param repayBO 还款业务对象
     * @return RepayTrialResp
     */
    @DistLock(lockKeyPreFix = "loancore:repayTrial:", lockKey = {"#repayBO.repaySerialNo"})
    public RepayTrialResp repayTrial(RepayBO repayBO) {
        // 获取系统日期
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();

        boolean grayFlag = isGray(repayBO.getUid(), repayBO.getRepayLoanList());
        if (grayFlag) {
            RepayTrialContextV2 context = new RepayTrialContextV2();
            context.setOrg(systemStatusDO.getOrg());
            context.setBusinessDate(systemStatusDO.getBusinessDate());
            context.setRepayBO(repayBO);
            // 执行调用处理器链
            processorChain.doProcess(context, RepayTrialProcessorTypeV2.getProcessorList());
            return context.getResult();
        } else {
            RepayTrialContext context = new RepayTrialContext();
            context.setOrg(systemStatusDO.getOrg());
            context.setBusinessDate(systemStatusDO.getBusinessDate());
            context.setRepayBO(repayBO);
            // 执行调用处理器链
            processorChain.doProcess(context, RepayTrialProcessorType.getProcessorList());
            return context.getResult();
        }
    }

    private boolean isGray(String uid, List<RepayLoanBO> repayLoanList) {
        RepayGrayConfig repayGrayConfig = configsProxy.getRepayGrayConfig();
        if (repayGrayConfig == null || repayGrayConfig.getRepayGrayType() == null || repayGrayConfig.getUidPrefixes() == null) {
            return false;
        }
        if (repayGrayConfig.getRepayGrayType() == RepayGrayConfig.RepayGrayType.BY_UID) {
            if (CollectionUtils.isEmpty(repayGrayConfig.getUidPrefixes())) {
                return true;
            }
            return repayGrayConfig.getUidPrefixes().stream().anyMatch(uid::startsWith);
        } else if (repayGrayConfig.getRepayGrayType() == RepayGrayConfig.RepayGrayType.CONTAIN_JOINT_LOAN) {
            List<String> repayBillNos = repayLoanList.stream().map(RepayLoanBO::getBillNo).collect(Collectors.toList());
            List<LoanDO> loanDOList = loanQueryService.findLoan(uid, repayBillNos);
            return loanDOList.stream().anyMatch(loan -> Indicator.isTrue(loan.getIsJointLoan()));
        }
        return false;
    }


    /**
     * 还款申请
     *
     * @param repayBO 还款业务对象
     * @return RepayApplyResp
     */
    @DistLock(lockKeyPreFix = "loancore:repayApply:", lockKey = {"#repayBO.uid"})
    public RepayApplyResp repayApply(RepayBO repayBO) {
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.APPLY);
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        RepayApplyContext context = new RepayApplyContext();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setRepayBO(repayBO);

        // 执行调用处理器链
        processorChain.doProcess(context, RepayApplyProcessorType.getProcessorList());
        return context.getResult();
    }

    /**
     * 还款入账
     *
     * @param repayBO 还款业务对象
     * @return RepayIncomeResp
     */
    @DistLock(lockKeyPreFix = "loancore:repayIncome:", lockKey = {"#repayBO.uid"})
    public RepayIncomeResp repayIncome(RepayBO repayBO) {
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        repayBO.setCompensate(Indicator.N);
        repayBO.setLoanEventEnum(LoanEventEnum.REPAY);
        repayBO.setTrial(Indicator.N);
        boolean grayFlag = isGray(repayBO.getUid(), repayBO.getRepayLoanList());
        if (grayFlag) {
            RepayIncomeContextV2 context = new RepayIncomeContextV2();
            context.setOrg(systemStatusDO.getOrg());
            context.setBusinessDate(systemStatusDO.getBusinessDate());
            context.setRepayBO(repayBO);
            // 执行调用处理器链
            processorChain.doProcess(context, RepayIncomeProcessorTypeV2.getProcessorList());
            return RepayIncomeResp.newSuccessResp(new RepayIncomeResp()).setRepayIncomeLoanMap(context.getRepayIncomeLoanMap());
        } else {

            RepayIncomeContext context = new RepayIncomeContext();
            context.setOrg(systemStatusDO.getOrg());
            context.setBusinessDate(systemStatusDO.getBusinessDate());
            context.setRepayBO(repayBO);

            // 执行调用处理器链
            processorChain.doProcess(context, RepayIncomeProcessorType.getProcessorList());
            return RepayIncomeResp.newSuccessResp(new RepayIncomeResp()).setRepayIncomeLoanMap(context.getRepayIncomeLoanMap());

        }

    }

    /**
     * 还款解锁
     *
     * @param repayBO 还款业务对象
     * @return RepayClearResp
     */
    @DistLock(lockKeyPreFix = "loancore:repayClear:", lockKey = {"#repayBO.repaySerialNo"})
    public RepayClearResp repayClear(RepayBO repayBO) {
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.CLEAR);
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.CLEAR);
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        RepayClearContext context = new RepayClearContext();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setRepayBO(repayBO);

        // 执行调用处理器链
        processorChain.doProcess(context, RepayClearProcessorType.getProcessorList());
        return context.getResult();
    }

    /**
     * 资金账-还款申请
     *
     * @param repayBO 还款业务对象
     * @return RepayApplyResp
     */
    @DistLock(lockKeyPreFix = "loancore:fundRepayApply:", lockKey = {"#repayBO.uid"})
    public RepayApplyResp fundRepayApply(RepayBO repayBO) {
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.APPLY);
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        RepayApplyContext context = new RepayApplyContext();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setRepayBO(repayBO);

        // 执行调用处理器链
        processorChain.doProcess(context, FundRepayApplyProcessorType.getProcessorList());
        return context.getResult();
    }

    /**
     * 资金还款应结入账
     *
     * @param repayBO 还款业务对象
     * @return RepayIncomeResp
     */
    @DistLock(lockKeyPreFix = "loancore:fundRepaySchdActualIncome:", lockKey = {"#repayBO.uid"})
    public RepayIncomeResp fundRepaySchdActualIncome(RepayBO repayBO) {
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        repayBO.setTrial(Indicator.N);
        repayBO.setSchdActual(Indicator.Y);
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        RepayIncomeContext context = new RepayIncomeContext();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setRepayBO(repayBO);

        // 执行调用处理器链
        processorChain.doProcess(context, FundRepaySchdActualIncomeProcessorType.getProcessorList());
        return RepayIncomeResp.newSuccessResp(new RepayIncomeResp()).setRepayIncomeLoanMap(context.getRepayIncomeLoanMap());
    }

    /**
     * 还款入账
     *
     * @param repayBO 还款业务对象
     * @return RepayIncomeResp
     */
    @DistLock(lockKeyPreFix = "loancore:fundRepayIncome:", lockKey = {"#repayBO.uid"})
    public RepayIncomeResp fundRepayIncome(RepayBO repayBO) {
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        repayBO.setCompensate(Indicator.N);
        repayBO.setTrial(Indicator.N);
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        RepayIncomeContext context = new RepayIncomeContext();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setRepayBO(repayBO);

        // 执行调用处理器链
        processorChain.doProcess(context, FundRepayIncomeProcessorType.getProcessorList());
        return RepayIncomeResp.newSuccessResp(new RepayIncomeResp()).setRepayIncomeLoanMap(context.getRepayIncomeLoanMap());
    }

    /**
     * 资金账-还款解锁
     *
     * @param repayBO 还款业务对象
     * @return RepayApplyResp
     */
    @DistLock(lockKeyPreFix = "loancore:fundRepayClear:", lockKey = {"#repayBO.repaySerialNo"})
    public RepayClearResp fundRepayClear(RepayBO repayBO) {
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.CLEAR);
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        RepayClearContext context = new RepayClearContext();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setRepayBO(repayBO);

        // 执行调用处理器链
        processorChain.doProcess(context, FundRepayClearProcessorType.getProcessorList());
        return context.getResult();
    }

    /**
     * 查询还款入账明细
     * 1. 根据锁单流水号查询cls_order获取入账流水号
     * 2. 根据入账流水号查询cls_term_log组装入账明细
     *
     * @param req 还款流水查询请求
     * @return RepayIncomeQueryResp
     */
    public RepayIncomeQueryResp repayIncomeQuery(RepayIncomeQueryReq req) {
        final String uid = req.getUid();
        final List<OrderDO> orderList = loanQueryService.findOrderListByOrigOrderId(uid, req.getRepaySerialNo());
        if (CollectionUtils.isNotEmpty(orderList)) {
            final List<String> extBizOrderIdList = orderList.stream()
                    .map(OrderDO::getExtBizOrderId)
                    .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(extBizOrderIdList)) {
                final List<TermLogDO> termLogs = termQueryService.findRepayTermLog(uid, extBizOrderIdList);
                if (CollectionUtils.isNotEmpty(termLogs)) {
                    List<String> billNos = termLogs.stream().map(TermLogDO::getBillNo).collect(Collectors.toList());
                    List<SubLoanDO> subLoanDOs = loanQueryService.findSubLoanDOS(uid, billNos);
                    List<SubTermLogDO> subTermLogs = termQueryService.findRepaySubTermLog(uid, extBizOrderIdList);
                    // 主入账明细
                    final Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = repayMapperProxy.convertRepayIncomeDetail(uid, termLogs, subLoanDOs, subTermLogs);

                    return BaseResp.newSuccessResp(new RepayIncomeQueryResp().setRepayIncomeLoanMap(repayIncomeLoanMap))
                            .setRepayIncomeLoanDetails(repayIncomeLoanMap.entrySet().stream().flatMap(entry -> entry.getValue().stream()).collect(Collectors.toList()));
                }
            }
        }
        return BaseResp.newSuccessResp(new RepayIncomeQueryResp());
    }


    /**
     * 代偿还款入账
     * @param repayBO 还款业务对象
     * @return RepayIncomeContext
     */
    public RepayIncomeContext compensateRepayIncome(RepayBO repayBO) {
        repayBO.setCompensate(Indicator.Y);
        repayBO.setTrial(Indicator.N);
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        RepayIncomeContext context = new RepayIncomeContext();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setRepayBO(repayBO);
        // 执行调用处理器链
        processorChain.doProcess(context, CompensateRepayProcessorType.getProcessorList());
        return context;
    }

    /**
     * 代偿回购通用入账逻辑
     * @param repayBO 还款参数
     * @return 入账响应
     */
    public RepayIncomeContextV2 commonRepayIncome(RepayBO repayBO) {
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        repayBO.setTrial(Indicator.N);
        final SystemStatusDO systemStatusDO = dailyRepositoryProxy.querySystemStatus();
        RepayIncomeContextV2 context = new RepayIncomeContextV2();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(repayBO.getRepayDay());
        context.setRepayBO(repayBO);
        // 执行调用处理器链
        processorChain.doProcess(context, RepayIncomeProcessorTypeV2.getProcessorList());
        return context;
    }

}
