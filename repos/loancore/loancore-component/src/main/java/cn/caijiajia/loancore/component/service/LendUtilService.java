package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.constant.Constants;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.gateway.SeqClient;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.component.processor.lend.context.LendIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.config.parameter.bean.JointLoanAssetConfig;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LendUtilService {

    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private OrderManager orderManager;
    @Autowired
    private SeqClient seqClient;
    @Autowired
    private LoanCodeOperationService accountingCodeOperationService;


    /**
     * 借款计算本息的年化利率逻辑。
     */
    public BigDecimal lendInterestAnnualRate(LendConfig lendConfig, BigDecimal interestRate) {
        if (Indicator.isTrue(lendConfig.getGuarantee())) {
            // 有保费场景下本息计算利率需要用保费切线
            return lendConfig.getGuaranteeFeeTangent();
        }
        return interestRate;
    }


    /**
     * 封装入账对象
     * @param context 放款入账上线文
     * @param nextLedgerSeq 借据下次序列号
     * @return 入账对象
     */
    public LoanSaveDTO transferIncomeObj(LendIncomeContext context, LedgerSeqDO nextLedgerSeq) {
        final String org = ObjectUtil.getWithoutNull(context.getOrg());
        final LocalDate businessDate = ObjectUtil.getWithoutNull(context.getBusinessDate());
        final LoanBO loanBO = ObjectUtil.getWithoutNull(context.getLoan());
        final LendConfig lendConfig = ObjectUtil.getWithoutNull(context.getLendConfig());
        final List<LoanCodeDO> accountingCodeList = ObjectUtil.getWithoutNull(context.getLendLoanCodeList());
        final Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = ObjectUtil.getWithoutNull(context.getLoanCodeConfigMap());
        final List<TermWihBigDecimalBO> currentTermList = ObjectUtil.getWithoutNull(context.getCurrentTermList());
        // 创建贷款订单支付流水
        final OrderDO order = orderManager.newWithdrawOrder(org, context.getBusinessDateTime(), loanBO);
        order.setCreatedAt(LocalDateTime.of(businessDate, LocalTime.now()));
        // 创建贷款登记信息
        final LoanRegDO loanReg = loanManager.newLoanReg(loanBO, lendConfig, order);
        // 创建贷款定价及费用定价
        final LoanDefDO loanDef = loanManager.newLoanDef(loanBO, lendConfig, loanReg);
        // 初始化订单和分期
        final LoanDO loan = loanManager.newLoan(businessDate, loanReg, loanDef, loanBO, lendConfig);
        final List<TermDO> termList = currentTermList.stream().map(term -> termManager.newTerm(lendConfig, loan, term)).collect(Collectors.toList());
        loan.setTermNo(1);
        loan.setPmtDueDate(termList.stream().map(TermDO::getPmtDueDate).min(Comparator.naturalOrder()).orElseThrow(RuntimeException::new));
        loan.setGraceDate(termList.stream().map(TermDO::getGraceDate).min(Comparator.naturalOrder()).orElseThrow(RuntimeException::new));

        // 通过账务码更新业务对象
        LoanWithCode loanWithAccountingCode = new LoanWithCode();
        loanWithAccountingCode.setClsLoan(loan);
        loanWithAccountingCode.setClsTermList(termList);
        loanWithAccountingCode.setLoanCodeDOS(accountingCodeList);
        loanWithAccountingCode.setLoanCodeConfigMap(loanCodeConfigMap);
        accountingCodeOperationService.updateLoanByLoanCode(loanWithAccountingCode);

        // 统计分期状态
        termList.forEach(term -> termManager.statTerm(term, businessDate, null));
        // 统计订单
        loanManager.statLoan(loan, termList);

        // 订单校验
        loanCheckManager.checkLoan(loan, termList);

        // 生成变更流水
        final List<Integer> termNos = termList.stream().map(TermDO::getTermNo).collect(Collectors.toList());
        final LoanLogDO loanLog = ledgerManager.generateLoanLog(LoanEventEnum.CREATION, null, loan, nextLedgerSeq, order, termNos);
        final List<TermLogDO> termLogList = termList.stream().map(term -> ledgerManager.generateTermLog(loanLog, null, term, null, null, null)).collect(Collectors.toList());

        // 初始化订单扩展
        final LoanExtDO loanExt = loanManager.newLoanExt(loanBO, loan, termList, null);

        // 保存订单
        return new LoanSaveDTO()
                .setExBizOrderId(loanBO.getExBizOrderId())
                .setOrder(order)
                .setLoanReg(loanReg)
                .setLoanDef(loanDef)
                .setLoan(loan)
                .setTermList(termList)
                .setLoanLog(Lists.newArrayList(loanLog))
                .setTermLogList(termLogList)
                .setAccountingCodeList(accountingCodeList)
                .setLoanExt(loanExt)
                .setLedgerSeq(nextLedgerSeq);
    }

    /**
     * 联合贷子借据号
     * @param billNoPreFix  借据号前缀（by资方）
     * @return 资方缩写前缀(XD/FB)+J+时间戳(20250401)+序号（7位）
     */
    public String generateJointBillNo(String billNoPreFix) {
        JSONObject jsonObject = new JSONObject(seqClient.getBatchSeqNum(Constants.JOINT_SUB_BILL_NO_KEY));
        Date date = jsonObject.getDate("date");
        Integer value = jsonObject.getInteger("value");
        return billNoPreFix + Constants.JOINT_SUB_BILL_NO_FLAG + DateUtil.convertString(DateUtil.toLocalDate(date), "yyyyMMdd") + String.format("%07d", value);
    }

    /**
     * 联合贷金额拆分
     * @param jointLoanAssetConfigList 联合贷配置
     * @param loanPrin  总金额
     * @return  key:出资方，val：出资金额
     */
    public static Map<String, Integer> splitJointAmt(List<JointLoanAssetConfig> jointLoanAssetConfigList, Integer loanPrin) {
        Map<String,Integer> jointLoanAssetMap = jointLoanAssetConfigList.stream()
                .collect(
                        Collectors.toMap(JointLoanAssetConfig::getJointLoanAsset,
                                config -> BigDecimalUtil.intValue(new BigDecimal(loanPrin).multiply(config.getContributionRatio())))
                );
        String backUpAsset = jointLoanAssetConfigList.stream().filter(JointLoanAssetConfig::isBackUp)
                .map(JointLoanAssetConfig::getJointLoanAsset).findFirst()
                .orElseThrow(() -> new RuntimeException("无联合贷兜底方"));
        int backUpPrin = loanPrin - jointLoanAssetMap.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(backUpAsset)).mapToInt(Map.Entry::getValue).sum();
        jointLoanAssetMap.put(backUpAsset, backUpPrin);
        return jointLoanAssetMap;
    }

}
