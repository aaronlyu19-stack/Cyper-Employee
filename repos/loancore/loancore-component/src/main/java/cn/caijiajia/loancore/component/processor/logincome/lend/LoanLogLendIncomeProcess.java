package cn.caijiajia.loancore.component.processor.logincome.lend;

import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.CouponBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.LoanRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.AccountDTO;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 放款入账处理器
 *
 * @description: LoanLogLendIncomeProcess
 * @author: zfl
 * @create: 2025-12-24 14:40
 **/
@Component
public class LoanLogLendIncomeProcess extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private OrderManager orderManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanSyncManager loanSyncManager;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;
    @Autowired
    private LoanRepositoryProxy loanRepositoryProxy;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    private static final String channel = "SHHB";

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        String uid = context.getUid();
        String billNo = context.getBillNo();
        String org = context.getOrg();
        LendConfig lendConfig = context.getLendConfig();

        final AccountDTO accountDTO = accountRepositoryProxy.queryAccount(
                uid,
                context.getLoanLog().getProductCd(),
                context.getLoanLog().getAssetId(),
                channel
        );
        LoanBO loanBO = this.newLoanBo(context.getLoanLog(), lendConfig, accountDTO.getAccount());
        final OrderDO order = orderManager.newWithdrawOrder(org, DateUtil.toLocalDateTime(context.getLoanLog().getTransDate()), loanBO);
        // 创建贷款登记信息
        final LoanRegDO loanReg = loanManager.newLoanReg(loanBO, lendConfig, order);
        // 创建贷款定价及费用定价
        final LoanDefDO loanDef = loanManager.newLoanDef(loanBO, lendConfig, loanReg, context.getLoanLog());
        // 初始化订单
        final LoanDO loan = loanManager.newLoan(loanBO.getLendDate(), loanReg, loanDef, loanBO, lendConfig);
        loan.setPmtDueDate(DateUtil.toLocalDate(ClsCollectionUtil.getMinByField(context.getTermLog(), TermLogDTO::getPmtDueDate)));
        loan.setGraceDate(DateUtil.toLocalDate(ClsCollectionUtil.getMinByField(context.getTermLog(), TermLogDTO::getGraceDate)));

        // 创建分期
        List<TermLogDTO> termLogs = context.getTermLog();
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termLogs) && termLogs.size() == loanBO.getLoanTerm(), "termLogs check error");
        final List<TermDO> termList = termLogs
                .stream()
                .map(termLog -> termManager.newTerm(lendConfig, loan, getTermWihBigDecimalBO(termLog)))
                .collect(Collectors.toList());

        // 初始化分期扩展信息
        List<TermExtDO> termExtDOS = termList
                .stream()
                .map(term -> termManager.newTermExt(term))
                .collect(Collectors.toList());

        // 根据账务码更新贷款信息
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(termExtDOS, TermExtDO::getTermId);
        loanCodeOperationService.updateLoanAndTermByLoanCode(DateUtil.toLocalDate(context.getLoanLog().getTransDate()), context.getLoanCodeDOS(), context.getLoanCodeConfigMap(), loan, termList, termExtDOMap);
        // todo 计提信息校验

        // 生成变更流水
        LedgerSeqDO nextLedgerSeq = ledgerManager.getNextLedgerSeq(uid, billNo);
        final LoanLogDO loanLog = ledgerManager.generateLoanLog(
                LoanEventEnum.CREATION,
                null,
                loan,
                nextLedgerSeq,
                order,
                ClsCollectionUtil.extractToList(termList, TermDO::getTermNo)
        );
        // 创建分期日志记录
        final List<TermLogDO> termLogList = termList
                .stream()
                .map(term -> ledgerManager.generateTermLog(loanLog, null, term, null, null, termExtDOMap.get(term.getTermId()), DateUtil.toLocalDateTime(context.getLoanLog().getTransDate())))
                .collect(Collectors.toList());
        // 创建分期扩展日志记录
        Map<String, TermLogDO> termLogDOMap = ClsCollectionUtil.toMap(termLogList, TermLogDO::getTermId);
        List<TermExtLogDO> termExtLogs = termExtDOS
                .stream()
                .map(termExtDO -> ledgerManager.generateTermExtLog(null, termExtDO, termLogDOMap.get(termExtDO.getTermId())))
                .collect(Collectors.toList());
        // 初始化订单扩展
        final LoanExtDO loanExt = loanManager.newLoanExt(context.getLoanLog());

        // 放款保存
        LoanSaveDTO loanSaveDTO = new LoanSaveDTO()
                .setExBizOrderId(loanBO.getExBizOrderId())
                .setOrder(order)
                .setLoanReg(loanReg)
                .setLoanDef(loanDef)
                .setLoan(loan)
                .setTermList(termList)
                .setTermExtDOList(termExtDOS)
                .setTermExtLogDOList(termExtLogs)
                .setLoanLog(Lists.newArrayList(loanLog))
                .setTermLogList(termLogList)
                .setAccountingCodeList(context.getLoanCodeDOS())
                .setLoanExt(loanExt)
                .setLedgerSeq(nextLedgerSeq);
        loanRepositoryProxy.saveLoan(loanSaveDTO);

        return ExecuteStatus.CONTINUE;
    }

    private TermWihBigDecimalBO getTermWihBigDecimalBO(TermLogDTO termLog) {
        return new TermWihBigDecimalBO()
                .setTermId(termLog.getTermId())
                .setTermNo(termLog.getTermNo())
                .setPmtDueDate(DateUtil.toLocalDate(termLog.getPmtDueDate()));
    }

    /**
     * 新建贷款业务对象
     *
     * @param loanLogDTO loanlog
     * @param lendConfig 放款配置
     * @param accountDO  账户
     * @return LoanBO
     */
    private LoanBO newLoanBo(LoanLogDTO loanLogDTO, LendConfig lendConfig, AccountDO accountDO) {
        LoanBO loanBO = new LoanBO();
        loanBO.setExBizOrderId(loanLogDTO.getAdjustId());
        loanBO.setUid(loanLogDTO.getUid());
        loanBO.setCustomerNo(accountDO.getCustomerNo());
        loanBO.setLoanAcctNo(accountDO.getAccountNo());
        loanBO.setRepaymentDay(accountDO.getPmtDay());
        loanBO.setOverDueStage(OverDueStage.M0.name());
        loanBO.setCutOverDueStage(OverDueStage.M0.name());
        loanBO.setStmtDay(accountDO.getStmtDay());
        loanBO.setBillNo(loanLogDTO.getBillNo());
        loanBO.setMainBillNo(loanLogDTO.getBillNo());
        loanBO.setLoanStatus(LoanStatus.N);
        //TODO 借款日期
        loanBO.setLendDate(DateUtil.toLocalDate(loanLogDTO.getLendingDate()));
        loanBO.setWithdrawDate(DateUtil.toLocalDate(loanLogDTO.getLendingDate()));
        loanBO.setBank(loanLogDTO.getBank());
        loanBO.setAssetId(loanLogDTO.getAssetId());
        loanBO.setIsJointLoan(Indicator.N);
        loanBO.setProductCd(loanLogDTO.getProductCd());
        loanBO.setBankCardId(loanLogDTO.getBankCardId());
        loanBO.setLoanTerm(loanLogDTO.getLoanTerm());
        loanBO.setWithdrawAmt(loanLogDTO.getLoanPrin());
        loanBO.setChannel(channel);
//        loanBO.setRepayMethod();
//        loanBO.setRechargeFirstTermDueDate();
//        loanBO.setRiskIntRate(loanLogDTO.getIntRate());
        loanBO.setInterestRate(loanLogDTO.getIntRate());
        loanBO.setRiskIntRate(loanLogDTO.getRiskIntRate());
        loanBO.setExternalComprehensiveRate(loanLogDTO.getExternalComprehensiveRate());
        loanBO.setLendPurpose(loanLogDTO.getLendPurpose());
        loanBO.setJointLoan(Indicator.N);
//        loanBO.setFundCostIntRate(loanLogDTO.getIntRate());
//        loanBO.setRealFundCostIntRate();
//        loanBO.setFreeRepay();
        loanBO.setCycleIntervalValue(lendConfig.getCycleIntervalValue());
        // TODO: 2025/12/24 放款优惠券
        loanBO.setCoupon(JSON.parseObject(loanLogDTO.getCoupInfo(), CouponBO.class));
        // TODO
        loanBO.setInterestDate(DateUtil.toLocalDate(loanLogDTO.getLendingDate()));
        loanBO.setRepayMethodParameterNo(lendConfig.getRepayMethodParameterNo());
        loanBO.setStmtRepayDateParameterNo(lendConfig.getStmtRepayDateParameterNo());
        loanBO.setMappingRepayDateParameterNo(lendConfig.getMappingRepayDateParameterNo());
        loanBO.setAdjustRepayDateParameterNo(lendConfig.getAdjustRepayDateParameterNo());
        loanBO.setGuaranteeParameterNo(lendConfig.getGuaranteeParameterNo());
        loanBO.setDoubleGuaranteeParameterNo(lendConfig.getGuaranteeParameterNo());
        loanBO.setPenParameterNo(lendConfig.getPenParameterNo());
        loanBO.setRateParameterNo(lendConfig.getRateParameterNo());
        loanBO.setFreeRepayParameterNo(lendConfig.getFreeRepayParameterNo());
        loanBO.setCollaborativeEntity(lendConfig.getDoubleGuaranteeParameterNo());
        return loanBO;
    }
}
