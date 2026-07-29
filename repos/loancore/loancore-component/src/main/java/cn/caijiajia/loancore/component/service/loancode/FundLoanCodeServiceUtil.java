package cn.caijiajia.loancore.component.service.loancode;

import cn.caijiajia.loancore.component.bo.loancode.LoanFundWithCode;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class FundLoanCodeServiceUtil {
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;
    @Autowired
    private LoanFundManager loanFundManager;
    @Autowired
    private TermFundManager termFundManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private LoanFundCheckManager loanFundCheckManager;

    /**
     * 1.根据账务码入账
     * 2.统计订单和分期信息
     * 3.订单和分期自平衡校验
     *
     * @param loanCodeDOList    账务码列表
     * @param loanCodeConfigMap 账务码配置列表
     * @param businessDate      业务时间
     * @param loanFundMap       借据数据
     * @param termFundMap       期供数据
     */
    public void updateLoanDataByLoanCode(List<LoanCodeDO> loanCodeDOList,
                                         Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap,
                                         LocalDate businessDate,
                                         Map<String, LoanFundDO> loanFundMap,
                                         Map<String, List<TermFundDO>> termFundMap,
                                         Date rechargeRepayTime) {
        Map<String, List<LoanCodeDO>> loanCodeByBill = loanCodeDOList.stream().collect(Collectors.groupingBy(LoanCodeDO::getBillNo));
        loanCodeDOList.stream().map(LoanCodeDO::getBillNo).distinct().forEach(billNo -> {
            LoanFundDO loanFundDO = loanFundMap.get(billNo);
            List<TermFundDO> termFundList = termFundMap.get(billNo);
            //  账务码入账
            LoanFundWithCode loanFundWithCode = LoanFundWithCode.builder()
                    .loanCodeDOS(loanCodeByBill.get(billNo))
                    .loanCodeConfigMap(loanCodeConfigMap)
                    .loanFund(loanFundDO)
                    .termFundList(termFundList).build();
            new LoanCodeOperationService().updateLoanFundByLoanCode(loanFundWithCode);
            // 统计分期状态
            termFundList.forEach(term -> termFundManager.statTermFund(term, businessDate, rechargeRepayTime));
            // 统计订单
            loanFundManager.statLoanFund(loanFundDO, termFundList);
            // 分期金额自平衡校验
            loanFundCheckManager.checkLoanFund(loanFundDO, termFundList);
        });
    }


}
