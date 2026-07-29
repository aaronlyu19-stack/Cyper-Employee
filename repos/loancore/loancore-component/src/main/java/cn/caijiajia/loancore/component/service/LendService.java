package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.req.LendTrialReq;
import cn.caijiajia.loancore.common.req.fund.FundLendIncomeReq;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.resp.LendTrialResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.mapper.LendMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendIncomeContext;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendTrialContext;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.processor.lend.context.LendTrialContext;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.enums.FundLendIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.lend.JointLendIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.lend.JointLendTrialProcessorType;
import cn.caijiajia.loancore.function.enums.processor.lend.LendIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.lend.LendTrialProcessorType;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 借款相关组件工厂
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class LendService {

    @Autowired
    private ProcessorChain processorChain;
    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Autowired
    private ParameterGatewayProxy parameterGatewayProxy;

    /**
     * 借款试算
     *
     * @param req 借款试算业务对象
     * @return LendTrialResp
     */
    @DistLock(lockKeyPreFix = "loancore:lendTrial:", lockKey = "#req.reqSerial")
    public LendTrialResp lendTrial(LendTrialReq req) {
        // 借款对象转换
        final LoanBO loanBO = LendMapper.INSTANCE.convertLendTrialContext(req);
        LendConfig lendConfig = parameterGatewayProxy.getLendConfig(loanBO);
        ExceptionUtils.checkArgumentWithExtraMsg(lendConfig != null, ErrorResponseEnum.ACCOUNTING_CONFIG_NULL);
        boolean jointLoan = lendConfig.getJointLoanConfig() != null && lendConfig.getJointLoanConfig().isJointLoan();
        if (jointLoan) {
            JointLendTrialContext context = new JointLendTrialContext();
            context.setLoan(loanBO);
            loanBO.setJointLoan(Indicator.Y);
            context.setLendConfig(lendConfig);
            // 执行调用处理器链
            processorChain.doProcess(context, JointLendTrialProcessorType.getProcessorList());
            return context.getResult();
        } else {
            LendTrialContext context = new LendTrialContext();
            context.setLoan(loanBO);
            loanBO.setJointLoan(Indicator.N);
//            context.setLendConfig(lendConfig);
            // 执行调用处理器链
            processorChain.doProcess(context, LendTrialProcessorType.getProcessorList());
            return context.getResult();
        }
    }

    /**
     * 借款入账
     *
     * @param req 借款入账业务对象
     * @return LendIncomeResp
     */
    @DistLock(lockKeyPreFix = "loancore:lendIncome:", lockKey = {"#req.uid"})
    public LendIncomeResp lendIncome(LendIncomeReq req) {
        final SystemStatusDO systemStatus = dailyRepositoryProxy.querySystemStatus();
        // 初始化借款上下文，用于在处理器链中传递数据
        final LoanBO loanBO = LendMapper.INSTANCE.convertLendIncomeContext(req);
        // 借款对象转换
        boolean jointLoan = Indicator.isTrue(req.getWithdraw().getJointLoan());
        if (jointLoan) {
            JointLendIncomeContext context = new JointLendIncomeContext();
            context.setOrg(systemStatus.getOrg());
            context.setBusinessDate(systemStatus.getBusinessDate());
            context.setLoan(loanBO);
            // 执行调用处理器链
            processorChain.doProcess(context, JointLendIncomeProcessorType.getProcessorList());
            return context.getResult();
        } else {
            LendIncomeContext context = new LendIncomeContext();
            context.setOrg(systemStatus.getOrg());
            context.setBusinessDate(systemStatus.getBusinessDate());
            context.setLoan(loanBO);
            // 设置回灌放款时间
            context.setRechargeWithdrawDate(req.getRechargeWithdrawDate() == null ? null : DateUtil.toLocalDateTime(req.getRechargeWithdrawDate()));
            // 执行调用处理器链
            processorChain.doProcess(context, LendIncomeProcessorType.getProcessorList());
            return context.getResult();
        }
    }

    /**
     * 资金借款入账
     *
     * @param req 借款入账业务对象
     * @return LendIncomeResp
     */
    @DistLock(lockKeyPreFix = "loancore:fundLendIncome:", lockKey = {"#req.uid"})
    public LendIncomeResp fundLendIncome(FundLendIncomeReq req) {
        final SystemStatusDO systemStatus = dailyRepositoryProxy.querySystemStatus();
        // 初始化借款上下文，用于在处理器链中传递数据
        final LoanBO loanBO = LendMapper.INSTANCE.convertLendIncomeContext(req);
        LendIncomeContext context = new LendIncomeContext();
        context.setOrg(systemStatus.getOrg());
        context.setBusinessDate(systemStatus.getBusinessDate());
        context.setLoan(loanBO);
        // 设置回灌放款时间
        context.setRechargeWithdrawDate(req.getRechargeWithdrawDate() == null ? null : DateUtil.toLocalDateTime(req.getRechargeWithdrawDate()));
        // 执行调用处理器链
        processorChain.doProcess(context, FundLendIncomeProcessorType.getProcessorList());
        return context.getResult();
    }


}
