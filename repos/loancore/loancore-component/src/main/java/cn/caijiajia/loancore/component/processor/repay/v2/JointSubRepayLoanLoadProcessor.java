package cn.caijiajia.loancore.component.processor.repay.v2;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.SubLoanBO;
import cn.caijiajia.loancore.component.bo.common.SubTermBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/20 4:53 PM
 */
@Component
public class JointSubRepayLoanLoadProcessor extends BaseRepayProcessor<RepayContext> {
    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;

    @Override
    protected ExecuteStatus doProcess(RepayContext contextV2) {
        RepayBO repayBO = contextV2.getRepayBO();
        List<String> jointBillNos = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getBillNo).collect(Collectors.toList());
        // 加载子借据信息
        Map<String, List<SubLoanBO>> subLoanMap = loanQueryService.findSubLoanGroupByMainBills(repayBO.getUid(), jointBillNos);
        List<SubTermBO> subTermDOList = termQueryService.findSubTermBOByMainBills(repayBO.getUid(), jointBillNos);
        Map<String, List<SubTermBO>> subTermMap = subTermDOList.stream().collect(Collectors.groupingBy(SubTermBO::getSubBillNo));

        RepayBO jointRepayBO = buildSubRepayBO(repayBO, subLoanMap, subTermMap);
        // 子借据数据
        Map<String, LoanBO> jointLoanMap = buildJointSubLoanBO(subLoanMap, contextV2.getLoanMap());
        // 子分期数据
        Map<String, List<TermBO>> jointTermMap = buildJointSubTermBO(subTermMap, contextV2.getTermMap());
        // 深拷贝当前分期
        final Map<String, List<TermBO>> jointCurrentTermMap = LoanQueryMapper.INSTANCE.snapshotTermMap(jointTermMap);

        contextV2.getSubRepayBO().setRepayBO(jointRepayBO).setSubLoanMap(jointLoanMap).setSubTermMap(jointTermMap).setSubJointCurrentTermMap(jointCurrentTermMap);
        return ExecuteStatus.CONTINUE;
    }


    private static Map<String, List<TermBO>> buildJointSubTermBO(Map<String, List<SubTermBO>> subTermMap, Map<String, List<TermBO>> mainTermMap) {
        return subTermMap.values().stream().flatMap(Collection::stream).map(e->{
            TermBO subTermBO =  LoanQueryMapper.INSTANCE.convertTerm(e);
            TermBO mainTermBO = mainTermMap.get(e.getMainBillNo()).stream().filter(mainTerm -> mainTerm.getTermNo()
                    .equals(e.getTermNo())).findFirst().orElseThrow(() -> new RuntimeException(String.format("无对应主分期数据,%s", e.getTermId())));
            subTermBO.setOverdueDays(mainTermBO.getOverdueDays());
            subTermBO.setOverdueStage(mainTermBO.getOverdueStage());
            subTermBO.setCompensated(mainTermBO.getCompensated());
            subTermBO.setOutAccount(mainTermBO.getOutAccount());
            subTermBO.setBuyback(mainTermBO.getBuyback());
            return subTermBO;
        }).collect(Collectors.groupingBy(TermBO::getBillNo));
    }

    private static Map<String, LoanBO> buildJointSubLoanBO(Map<String, List<SubLoanBO>> subLoanMap, Map<String, LoanBO> mainLoanMap) {
        return subLoanMap.values().stream().flatMap(Collection::stream)
                .collect(Collectors.toMap(SubLoanBO::getSubBillNo,
                        subLoanBO -> transferLoanBOBySub(subLoanBO, mainLoanMap.get(subLoanBO.getMainBillNo()))
                ));
    }

    private static RepayBO buildSubRepayBO(RepayBO repayBO, Map<String, List<SubLoanBO>> subLoanMap, Map<String, List<SubTermBO>> subTermMap) {
        RepayBO jointRepayBO = RepayMapper.INSTANCE.copy(repayBO);
        // 扣款单信息共用一个
        jointRepayBO.setRepayDeductList(repayBO.getRepayDeductList());
        List<RepayLoanBO> jointRepayLoanList = repayBO.getRepayLoanList().stream()
                .filter(repayLoanBO -> subLoanMap.containsKey(repayLoanBO.getBillNo())).map(repayLoanBO -> {
                    ExceptionUtils.checkArgument(Indicator.isFalse(repayLoanBO.getRecharge()), "暂不支持联合贷借据回灌");
                    return subLoanMap.get(repayLoanBO.getBillNo()).stream().map(subLoanBO -> {
                        RepayLoanBO subRepayLoanBO = RepayMapper.INSTANCE.copy(repayLoanBO);
                        List<SubTermBO> subTermBOS = subTermMap.get(subLoanBO.getSubBillNo());
                        List<RepayTermBO> subTermDOs = repayLoanBO.getRepayTermList().stream().map(repayTermBO -> {
                            SubTermBO subTermDO = subTermBOS.stream().filter(subTerm -> repayTermBO.getTermNo().equals(subTerm.getTermNo())).findFirst().get();
                            RepayTermBO subRepayTermBO = new RepayTermBO();
                            subRepayTermBO.setTermId(subTermDO.getTermId());
                            subRepayTermBO.setTermNo(repayTermBO.getTermNo());
                            subRepayTermBO.setRepaySceneEnum(repayTermBO.getRepaySceneEnum());
                            return subRepayTermBO;
                        }).collect(Collectors.toList());
                        subRepayLoanBO.setBillNo(subLoanBO.getSubBillNo());
                        subRepayLoanBO.setRepayTermList(subTermDOs);
                        return subRepayLoanBO;
                    }).collect(Collectors.toList());
                }).flatMap(Collection::stream).collect(Collectors.toList());
        // 加载子借据信息
        jointRepayBO.setRepayLoanList(jointRepayLoanList);
        return jointRepayBO;
    }


    /**
     * 子借据信息转换
     *
     * @param subLoanBO 子借据
     * @param mainLoan 主借据
     * @return 主借据
     */
    public static LoanBO transferLoanBOBySub(SubLoanBO subLoanBO, LoanBO mainLoan) {
        return new LoanBO()
                .setUid(subLoanBO.getUid())
                .setBillNo(subLoanBO.getSubBillNo())
                .setMainBillNo(subLoanBO.getMainBillNo())
                .setLoanTerm(subLoanBO.getLoanTerm())
                .setBank(subLoanBO.getBank())
                .setAssetId(subLoanBO.getAssetId())
                .setLoanStatus(subLoanBO.getLoanStatus())
                .setFundCostIntRate(subLoanBO.getFundCostIntRate())
                .setProductCd(mainLoan.getProductCd())
                .setInterestDate(mainLoan.getInterestDate())
                .setChannel(mainLoan.getChannel())
                .setRiskIntRate(mainLoan.getRiskIntRate())
                .setInterestRate(mainLoan.getInterestRate())
                .setWithdrawDate(mainLoan.getWithdrawDate())
                .setOverDueStage(mainLoan.getOverDueStage())
                .setCutOverDueStage(mainLoan.getCutOverDueStage())
                .setJointLoan(Indicator.Y)
                ;
    }
}
