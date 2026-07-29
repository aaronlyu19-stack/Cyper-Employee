package cn.caijiajia.loancore.component.cutday;

import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.component.service.repay.RepayIncomeTest;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;

import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/8/22 3:54 PM
 */
public class BuybackTest extends RepayIncomeTest {

    /**
     * 代偿及回购测试用例路径
     */
//    public static final String CASE_BASE_PATH = "compensate/income/case/";

    public static final Map<Integer, MockDataPath> REPAY_INCOME_CASE = Maps.newHashMap();

    static {
        // 单逾期，代偿，逾期且漏出账
        REPAY_INCOME_CASE.put(1, new MockDataPath("compensate_case1_req", "accting_case3_resp", "case1_loan", "compensate_case1_term", "case4_order", "case1_lendConfig", "repayConfig_accting_settle","compensate_case1_result_dto"));
        // 单逾期，代偿，逾期前漏出账, 联合贷
        REPAY_INCOME_CASE.put(2, new MockDataPath("compensate_joint_case1_req", "compensate_joint_case1_resp", "joint_case1_loan", "joint_case1_term", "case4_order", "joint_case1_lendConfig", "repayConfig_accting_settle","joint_case1_subLoan","joint_case1_subTerm","compensate_joint_case1_result_dto","compensate_joint_case1_result_subDto"));
        // 回购 分期已逾期且漏出账， 然后 逾期+提前结清，按计提金额
        REPAY_INCOME_CASE.put(3, new MockDataPath("buyback_case1_req", "buyback_case1_resp", "case1_loan", "compensate_case1_term", "case4_order", "case1_lendConfig", "repayConfig_accting_settle","buyback_case1_result_dto"));
        // 第一期已还清，剩余分期全部逾期， 触发回购
        REPAY_INCOME_CASE.put(4, new MockDataPath("buyback_case2_req", "buyback_case2_resp", "case1_loan", "accting_case4_term", "case4_order", "case1_lendConfig", "repayConfig_accting_settle","buyback_case2_result_dto"));
        // 第一期已还清，第2期逾期，逾期 + 提前结清， 触发回购，联合贷
        REPAY_INCOME_CASE.put(5, new MockDataPath("buyback_joint_case1_req", "buyback_joint_case1_resp", "joint_case1_loan", "joint_case2_term", "case4_order", "joint_case1_lendConfig", "repayConfig_accting_settle","joint_case1_subLoan","joint_case2_subTerm","buyback_joint_case1_result_dto","buyback_joint_case1_result_subDto"));
    }


    /**
     * 还款入账V2流程测试，验证全部数据库DO
     */
    @Test
    public void testRepayIncomeV2Process() {
        int key = 2;
        MockDataPath mockDataPath = REPAY_INCOME_CASE.get(key);
        processCheck(mockDataPath);
    }

    /**
     * 还款入账V2流程测试，验证全部数据库DO
     */
    @Test
    public void testAllRepayIncomeV2Process() {
        boolean allPass = true;
        for (Map.Entry<Integer, RepayIncomeTest.MockDataPath> entry : REPAY_INCOME_CASE.entrySet()) {
            RepayIncomeTest.MockDataPath mockDataPath = entry.getValue();
            try {
                processCheck(mockDataPath);
                System.out.println("校验通过，" + entry.getKey());
            } catch (Throwable e) {
                System.out.printf("校验异常，%s path：%s，msg:【%s】", entry.getKey(), mockDataPath.getCaseNo(), e);
                allPass = false;
            }
        }
        Assert.assertTrue(allPass);
    }

    public void processCheck(MockDataPath mockDataPath) {
        mockData(mockDataPath);
        RepayBO repayBO = readFile(CASE_BASE_PATH + mockDataPath.getCaseNo(), RepayBO.class);
        if (repayBO.getRepayAmount() == null) {
            repayBO.setRepayAmount(repayBO.getRepayDeductList().stream().mapToInt(RepayDeductBO::getDeductAmount).sum());
        }
        repayBO.getRepayDeductList().forEach(repayDeductBO -> repayDeductBO.setLeftDeductAmount(repayDeductBO.getDeductAmount()));
        RepayIncomeContextV2 context = repayService.commonRepayIncome(repayBO);
        checkResult(mockDataPath, context);
    }
}
