package cn.caijiajia.fundcore.service.jointloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.CustomerLimitGroupLevelInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanXdCreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * 联合贷场景小贷出资金额在贷余额超限校验 单元测试
 * REQ-34370: ��合贷小贷在贷余额超20W借款拦截
 * 注意：系统金额单位为「分」，20W元 = 20000000分
 *
 * 测试目标：JointLoanService#adjustLeadBankLimit 方法中
 * 新增的灰度开关控制在贷余额超限校验逻辑
 *
 * @author AI-Assistant
 * @date 2026/04/08
 */
public class JointLoanServiceXdBalanceCheckTest extends BaseMockTest {

    @InjectMocks
    private JointLoanService jointLoanService;

    @Mock
    private AccountLimitQueryService accountLimitQueryService;
    @Mock
    private FocusLoanXdCreditLimitService focusLoanXdCreditLimitService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private SequenceUtil sequenceUtil;
    @Mock
    private StandardGrayChecker standardGrayChecker;
    @Mock
    private ConfigurationService configurationService;

    // ========== 辅助方法 ==========

    /**
     * 构建联合贷放款参数，设置牵头行出资金额
     */
    private Object[] buildAdjustLeadBankLimitArgs(int xdLendAmount) {
        LendForm lendForm = LendForm.builder().build();
        lendForm.setUid("test_uid_001");
        lendForm.setBank("ZYCFCV6");
        lendForm.setAmount(5000000); // 总借款金额5W（联合贷场景）
        lendForm.setBizType("XD");

        CreditInfo creditInfo = new CreditInfo();
        creditInfo.setChannel("FOCUS_LOAN_XD");

        LendProcessParam lendProcessParam = LendProcessParam.builder().build();
        SubLoanReceiptBo leadBankBo = new SubLoanReceiptBo();
        leadBankBo.setSubFund("FOCUS_LOAN_XD");
        leadBankBo.setSubLoanDueLoanAmount(xdLendAmount); // 小贷出资金额
        lendProcessParam.setLeadBankBo(leadBankBo);

        return new Object[]{lendForm, creditInfo, lendProcessParam};
    }

    private AccountInfoResp buildAccountInfo(Integer approveAmount, Integer availAmount) {
        AccountInfoResp resp = new AccountInfoResp();
        resp.setApproveAmount(approveAmount);
        resp.setAvailAmount(availAmount);
        return resp;
    }

    /**
     * 构建灰度开关配置：xdLendBalanceCheckSwitch 开启，全量放行
     */
    private FunSwitchSmartGrayConfig buildGrayConfigSwitchOn() {
        String json = "{\"switchMap\":{\"xdLendBalanceCheckSwitch\":{\"signal\":true}}}";
        return JSONObject.parseObject(json, FunSwitchSmartGrayConfig.class);
    }

    /**
     * 通过反射调用 private adjustLeadBankLimit 方法
     */
    private StatusEnum invokeAdjustLeadBankLimit(LendForm lendForm, CreditInfo creditInfo,
                                                  LendProcessParam lendProcessParam) {
        try {
            Method method = JointLoanService.class.getDeclaredMethod(
                    "adjustLeadBankLimit", LendForm.class, CreditInfo.class, LendProcessParam.class);
            method.setAccessible(true);
            return (StatusEnum) method.invoke(jointLoanService, lendForm, creditInfo, lendProcessParam);
        } catch (Exception e) {
            if (e.getCause() instanceof RuntimeException) {
                throw (RuntimeException) e.getCause();
            }
            throw new RuntimeException("调用 adjustLeadBankLimit 异常", e);
        }
    }

    private void mockCommonDependencies(AccountInfoResp accountInfo) {
        Mockito.when(accountLimitQueryService.getAccountInfo(Mockito.any())).thenReturn(accountInfo);
        Mockito.when(focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfo(
                Mockito.anyString(), Mockito.anyString())).thenReturn(new CustomerLimitGroupLevelInfo());
        // 默认开启灰度开关
        Mockito.when(configs.getFunGrayConfig()).thenReturn(buildGrayConfigSwitchOn());
    }

    // ========== 在贷余额超限校验测试 ==========

    /**
     * 场景1: 联合贷小贷出资+在贷余额未超限 → 校验通过
     * approveAmount=30W元, availAmount=15W元 → 在贷=15W元
     * 小贷出资 3W元, 总计 18W元 < 20W元 → 通过
     * 且 3W < 15W可用额度 → 不需要调额，直接SUCCESS
     */
    @Test
    public void testJointLoanXdBalance_notExceed_shouldPass() {
        int xdLendAmount = 3000000; // 小贷出资3W元
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 15000000);

        mockCommonDependencies(accountInfo);

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        Assert.assertEquals(StatusEnum.SUCCESS, result);
    }

    /**
     * 场景2: 联合贷小贷出资+在贷余额超限 → 校验失败，返回FAIL
     * approveAmount=30W元, availAmount=8W元 → 在贷=22W元
     * 小贷出资 1W元, 总计 23W元 > 20W元 → 拦截
     */
    @Test
    public void testJointLoanXdBalance_exceed_shouldFail() {
        int xdLendAmount = 1000000; // 小贷出资1W元
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 8000000);

        mockCommonDependencies(accountInfo);

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        Assert.assertEquals(StatusEnum.FAIL, result);
    }

    /**
     * 场景3: 联合贷小贷出资+在贷余额恰好等于阈值 → 不超限（> 才拦截），校验通过
     * approveAmount=30W元, availAmount=12W元 → 在贷=18W元
     * 小贷出资 2W元, 总计 20W元 = 20W元 → 通过
     */
    @Test
    public void testJointLoanXdBalance_equalThreshold_shouldPass() {
        int xdLendAmount = 2000000; // 小贷出资2W元
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 12000000);

        mockCommonDependencies(accountInfo);

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        Assert.assertEquals(StatusEnum.SUCCESS, result);
    }

    /**
     * 场景4: 联合贷小贷��资+在贷余额刚超阈值1分 → 校验失败
     * approveAmount=30W元, availAmount=12W元 → 在贷=18W元
     * 小贷出资 2000001分（2W元+1分）, totalAfterLend = 20000001 > 20000000 → 拦截
     */
    @Test
    public void testJointLoanXdBalance_exceedByOneFen_shouldFail() {
        int xdLendAmount = 2000001; // 小贷出资2W元+1分
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 12000000);

        mockCommonDependencies(accountInfo);

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        Assert.assertEquals(StatusEnum.FAIL, result);
    }

    /**
     * 场景5: accountInfo 查询失败（返回 null）→ 直接返回 FAIL（原有逻辑）
     */
    @Test
    public void testJointLoanXdBalance_accountInfoNull_shouldFail() {
        int xdLendAmount = 1000000;
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);

        Mockito.when(accountLimitQueryService.getAccountInfo(Mockito.any())).thenReturn(null);
        Mockito.when(focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfo(
                Mockito.anyString(), Mockito.anyString())).thenReturn(null);

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        Assert.assertEquals(StatusEnum.FAIL, result);
    }

    /**
     * 场景6: 阈值配置为空 → 使用默认值 20W 进行校验
     * 在贷 22W元, 小贷出资 1W元 → 23W > 20W（默认值）→ 拦截
     */
    @Test
    public void testJointLoanXdBalance_thresholdNull_shouldUseDefault() {
        int xdLendAmount = 1000000; // 小贷出资1W元
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 8000000); // 在贷=22W元

        mockCommonDependencies(accountInfo);

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        Assert.assertEquals(StatusEnum.FAIL, result);
    }

    // ========== 灰度开关测试 ==========

    /**
     * 场景7: 灰度开关关闭 → 跳过在贷余额校验，即使余额超限也不拦截
     * 在贷22W元 + 小贷出资1W元 = 23W > 20W，但灰度关闭不校验
     * 原有逻辑: xdLendAmount=1000000 <= availAmount=8000000 → 直接放行
     */
    @Test
    public void testJointLoanXdBalance_graySwitchOff_shouldSkipCheck() {
        int xdLendAmount = 1000000; // 小贷出资1W元
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 8000000); // 在贷=22W元

        Mockito.when(accountLimitQueryService.getAccountInfo(Mockito.any())).thenReturn(accountInfo);
        Mockito.when(focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfo(
                Mockito.anyString(), Mockito.anyString())).thenReturn(new CustomerLimitGroupLevelInfo());
        // 灰度开关关闭（不 mock funGrayConfig，默认返回 null → 开关关闭）

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        // 灰度关闭，跳过余额校验，走原有逻辑：1W < 8W可用额度 → 放行
        Assert.assertEquals(StatusEnum.SUCCESS, result);
    }

    /**
     * 场景8: 灰度开关按 uid 维度控制，匹配的 uid 应触发校验
     */
    @Test
    public void testJointLoanXdBalance_graySwitchOnForUid_shouldCheck() {
        int xdLendAmount = 1000000; // 小贷出资1W元
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);
        AccountInfoResp accountInfo = buildAccountInfo(30000000, 8000000); // 在贷=22W元

        Mockito.when(accountLimitQueryService.getAccountInfo(Mockito.any())).thenReturn(accountInfo);
        Mockito.when(focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfo(
                Mockito.anyString(), Mockito.anyString())).thenReturn(new CustomerLimitGroupLevelInfo());
        // 灰度开关仅对 test_uid_001 开启
        String json = "{\"switchMap\":{\"xdLendBalanceCheckSwitch\":{\"signal\":true,\"keyIn\":\"test_uid_001\"}}}";
        Mockito.when(configs.getFunGrayConfig()).thenReturn(
                JSONObject.parseObject(json, FunSwitchSmartGrayConfig.class));

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        // uid 在灰度名单中，校验生效，余额超限被拦截
        Assert.assertEquals(StatusEnum.FAIL, result);
    }

    /**
     * 场景9: approveAmount 为 null → 兜底为 0，usedAmount 为负数，不会误拦截
     */
    @Test
    public void testJointLoanXdBalance_approveAmountNull_shouldNotBlock() {
        int xdLendAmount = 1000000; // 小贷出资1W元
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);
        AccountInfoResp accountInfo = buildAccountInfo(null, 5000000);

        mockCommonDependencies(accountInfo);

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        // usedAmount = 0 - 5000000 = -5000000, totalAfterLend = -5000000 + 1000000 = -4000000 < 20000000
        Assert.assertEquals(StatusEnum.SUCCESS, result);
    }

    /**
     * 场景10: 联合贷场景，小贷出资金额远小于总借款金额，在贷余额虽然用总金额超限，但小贷出资部分未超限
     * 总借款5W元，小贷出资比例假设为20%=1W元
     * approveAmount=25W元, availAmount=6W元 → 在贷=19W元
     * 小贷出资 1W元, 总计 20W元 = 20W元 → 不超限（> 才拦截）
     * 如果用总借款金额5W，则 19W+5W=24W > 20W 会误拦截
     */
    @Test
    public void testJointLoanXdBalance_xdAmountSmall_shouldNotBlockByTotalAmount() {
        int xdLendAmount = 1000000; // 小贷出资1W元（总借款5W的20%）
        Object[] args = buildAdjustLeadBankLimitArgs(xdLendAmount);
        AccountInfoResp accountInfo = buildAccountInfo(25000000, 6000000); // 在贷=19W元

        mockCommonDependencies(accountInfo);

        StatusEnum result = invokeAdjustLeadBankLimit(
                (LendForm) args[0], (CreditInfo) args[1], (LendProcessParam) args[2]);

        // 在贷19W + 小贷出资1W = 20W = 阈值，不超限
        Assert.assertEquals(StatusEnum.SUCCESS, result);
    }
}
