package cn.caijiajia.loancore.loancorebatch;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.cutday.CutDayConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.*;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2025/2/24 10:33
 */
@Service
public class LoanInfoService {

    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;


    /**
     * 加载日切上下文
     *
     * @param uid 用户uid
     * @param id  订单唯一编号
     * @return 日切上下文
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public CutDayContext loadCutDayContext(CutDayContext context, String uid, long id) {
        setFiledNull(context);
        context.setUid(uid);
        context.setId(id);
        // ~ 添加业务日期
        context.setBizDate(BatchGlobalContext.getBizDate());// ~ 添加借据信息
        LoanDO loan = loanQueryService.findLoan(uid, id);
        ExceptionUtils.checkNotNull(loan, "loan find error");
        context.setLoanDO(loan);
        context.setOrg(loan.getOrg());
        LoanExtDO loanExtDO = loanQueryService.findLoanExt(uid, loan.getBillNo());
        // ~ 添加借据扩展信息
        context.setLoanExtDO(loanExtDO);
        // ~ 获取分期信息
        List<TermDO> term = termQueryService.findTerm(loan.getUid(), Lists.newArrayList(loan.getBillNo()));
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(term) && term.size() == loan.getLoanTerm(), "tem find error");
        context.setTermDOList(term);
        if (term.stream().allMatch(termDO -> termDO.getTermStatus().isEnd())
                && loan.getLoanStatus().isEnd()) {
            context.setIsPayOff(true);
            return context;
        }
        // ~ 获取订单序列对象
        Map<String, LedgerSeqDO> currentLedgerSeqMap = ledgerManager.getCurrentLedgerSeqMap(loan.getUid(), Lists.newArrayList(loan.getBillNo()));
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(currentLedgerSeqMap), "currentLedgerSeq find error");
        context.setCurrentLedgerSeqMap(currentLedgerSeqMap);
        // ~ 联合贷添加子分期和子期供
        if (Indicator.isTrue(loan.getIsJointLoan())) {
            //  ~ 添加子借据信息
            List<SubLoanDO> subLoanDOS = loanQueryService.findSubLoanByMainBill(uid, loan.getBillNo());
            ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(subLoanDOS) && subLoanDOS.size() > 1, "subLoan find error");
            context.setSubLoanDos(LoanMapper.INSTANCE.convertLoanDO(subLoanDOS, loan));
            // 添加子序列信息
            ledgerManager.addSubLedgerSeq(subLoanDOS, loan, currentLedgerSeqMap);
            context.setCurrentLedgerSeqMap(currentLedgerSeqMap);
            // ~ 添加子借据扩展信息
            List<LoanExtDO> subLoanExtendDos = getLoanExtDOS(subLoanDOS, loan);
            context.setSubLoanExtDos(subLoanExtendDos.stream().collect(Collectors.toMap(LoanExtDO::getBillNo, loanExtDO1 -> loanExtDO1)));
            //  ~ 添加子期供信息
            List<SubTermDO> subTermDOS = termQueryService.findSubTermByMainBills(uid, Lists.newArrayList(loan.getBillNo()));
            ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(subTermDOS), "subTermDOS find error");
            Map<String, List<TermDO>> subTemMap = TermMapper.INSTANCE.convertTermDO(subTermDOS, term)
                    .stream().collect(Collectors.groupingBy(TermDO::getBillNo));
            ExceptionUtils.checkArgument(subTemMap.size() > 1, "subTerm size error");
            subTemMap.values().forEach(
                    subTemList->ExceptionUtils.checkArgument(subTemList.size() == loan.getLoanTerm(), "subTerm size error")
            );
            context.setSubTemMap(subTemMap);
        }

        // ~ 加载日切配置
        CutDayConfig cutDayConfig = parameterGatewayProxy.getCutDayConfig(loan.getProductCd(), loan.getAssetId(), loan.getChannel());
        context.setCutDayConfig(cutDayConfig);
        // ~ 加载账务吗配置
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        context.setLoanCodeConfigMap(loanCodeConfigMap);
        return context;
    }

    /**
     * 加载分期扩展信息
     *
     * @param context 日切上下文
     * @return 日切上下文
     */
    public void addTermExt(CutDayContext context){
        String uid = context.getUid();
        LoanDO loanDO = context.getLoanDO();
        //  ~ 添加子期供信息
        List<TermExtDO> termExtList = termQueryService.findTermExt(uid, loanDO.getBillNo());
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termExtList) && termExtList.size() == loanDO.getLoanTerm(), "termExtList find error");
        context.setTermExtDOList(termExtList);
    }

    /**
     * 获取子期供信息
     *
     * @param subLoanDOS 子借据信息
     * @param loan       主借据信息
     * @return 子期供信息
     */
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

    /**
     * 加载代偿上下文
     *
     * @param uid    用户uid
     * @param billNo 订单号
     * @return 代偿上下文
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void loadCompensateContext(String uid, String billNo, CompensateContext context) {
        setFiledNull(context);
        context.setUid(uid);
        context.setBillNo(billNo);
        context.setBizDate(BatchGlobalContext.getBizDate());
        // ~ 添加借据信息
        LoanDO loan = loanQueryService.findLoan(uid, billNo);
        ExceptionUtils.checkNotNull(loan, "loan find error");
        context.setLoanDO(loan);
        // ~ 获取订单序列对象
        List<LedgerSeqDO> currentLedgerSeq = ledgerManager.getCurrentLedgerSeq(loan.getUid(), Lists.newArrayList(loan.getBillNo()));
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(currentLedgerSeq), "currentLedgerSeq find error");
        context.setLedgerSeqDO(currentLedgerSeq.get(0));
        // ~ 获取分期信息
        List<TermDO> term = termQueryService.findTerm(loan.getUid(), Lists.newArrayList(loan.getBillNo()));
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(term) && term.size() == loan.getLoanTerm(), "tem find error");
        context.setTermDOList(term);
        // ~ 加载账务吗配置
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        context.setLoanCodeConfigMap(loanCodeConfigMap);
    }

    /**
     * 添加用户汇总信息上下文
     *
     * @param uid            用户uid
     * @param summaryContext 汇总上下文
     */
    public void loadSummaryContext(String uid, SummaryContext summaryContext) {
        setFiledNull(summaryContext);
        summaryContext.setUid(uid);
        // ~ 添加账户号
        List<AccountDO> accountDOS = accountRepositoryProxy.queryAccountList(uid);
        // ~ 添加客户信息
        CustomerSummaryDO customerSummary = accountRepositoryProxy.queryCustomerSummaryByUid(uid);
        summaryContext.setSummaryDO(customerSummary);

        summaryContext.setSummaryDO(customerSummary);
        summaryContext.setAccountDOs(accountDOS);
    }

    /**
     * 将对象所有属性设置为null
     *
     * @param t   对象
     * @param <T> 泛型
     */
    private <T> void setFiledNull(T t) {
        if (t == null) {
            return;
        }
        Class<?> clazz = t.getClass();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            try {
                field.set(t, null);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * 回购相关数据加载
     * @param uid       uid
     * @param billNo    借据号
     * @param context   回购上下文
     */
    public void loadBuybackContext(String uid, String billNo, BuybackContext context) {
        setFiledNull(context);
        context.setUid(uid);
        context.setBillNo(billNo);
        context.setBizDate(BatchGlobalContext.getBizDate());
        // ~ 添加借据信息
        LoanDO loan = loanQueryService.findLoan(uid, billNo);
        ExceptionUtils.checkNotNull(loan, "loan find error");
        context.setLoanDO(loan);
        // ~ 获取订单序列对象
        List<LedgerSeqDO> currentLedgerSeq = ledgerManager.getCurrentLedgerSeq(loan.getUid(), Lists.newArrayList(loan.getBillNo()));
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(currentLedgerSeq), "currentLedgerSeq find error");
        context.setLedgerSeqDO(currentLedgerSeq.get(0));
        // ~ 获取分期信息
        List<TermDO> term = termQueryService.findTerm(loan.getUid(), Lists.newArrayList(loan.getBillNo()));
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(term) && term.size() == loan.getLoanTerm(), "tem find error");
        context.setTermDOList(term);
        // ~ 加载账务吗配置
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = loanCodeRepositoryProxy.queryLoanCodeConfigMap();
        context.setLoanCodeConfigMap(loanCodeConfigMap);
    }
}
