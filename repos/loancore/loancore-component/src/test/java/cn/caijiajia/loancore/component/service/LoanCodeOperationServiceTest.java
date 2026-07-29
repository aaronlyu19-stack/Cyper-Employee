package cn.caijiajia.loancore.component.service;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.BuybackStatus;
import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 账务码操作服务测试类
 *
 * @author 1+7
 * @date 2024/8/27 7:53 PM
 */
public class LoanCodeOperationServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private LoanCodeOperationService operationService;

    @Mock
    private Configs configs;

    @Override
    public void initData() {
        // 初始化反射工具
        LoanAmtReflectionUtil.initMap(TermDO.class);
        LoanAmtReflectionUtil.initMap(TermExtDO.class);

        // Mock配置
        Map<String, List<String>> termExtComponentAmountTypes = new HashMap<String, List<String>>() {{
            put("ORIG", com.google.common.collect.Lists.newArrayList("UN_ACCTING","ACCTING"));
            put("SCHD", com.google.common.collect.Lists.newArrayList("UN_ACCTING"));
            put("ADJUST", com.google.common.collect.Lists.newArrayList("UN_ACCTING","ACCTING"));
            put("ORIG_REBATE", com.google.common.collect.Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE"));
            put("SCHD_REBATE", com.google.common.collect.Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE"));
            put("REBATED", com.google.common.collect.Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE"));
        }};
        Mockito.when(configs.getTermExtComponentAmountTypes())
                .thenReturn(termExtComponentAmountTypes);
    }

    /**
     * 测试场景：基本放款入账功能
     */
    @Test
    public void testUpdateLoanByLoanCode_BasicLending() {
        String billNo = "CH20240824001715";
        List<LoanCodeDO> codeBOS = mockLoanCodeBOS();
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证第一期数据
        Assert.assertEquals(Integer.valueOf(10000), termDOList.get(0).getOrigSchdPrin());
        Assert.assertEquals(Integer.valueOf(10000), termDOList.get(0).getSchdTotalPrin());
        Assert.assertEquals(Integer.valueOf(10000), termDOList.get(0).getUnpaidPrin());
        Assert.assertEquals(Integer.valueOf(3333), termDOList.get(0).getOrigSchdInt());
        Assert.assertEquals(Integer.valueOf(3333), termDOList.get(0).getSchdTotalInt());
        Assert.assertEquals(Integer.valueOf(3333), termDOList.get(0).getUnpaidInt());

        // 验证第二期数据
        Assert.assertEquals(Integer.valueOf(11000), termDOList.get(1).getOrigSchdPrin());
        Assert.assertEquals(Integer.valueOf(11000), termDOList.get(1).getSchdTotalPrin());
        Assert.assertEquals(Integer.valueOf(11000), termDOList.get(1).getUnpaidPrin());
        Assert.assertEquals(Integer.valueOf(2333), termDOList.get(1).getOrigSchdInt());
        Assert.assertEquals(Integer.valueOf(2333), termDOList.get(1).getSchdTotalInt());
        Assert.assertEquals(Integer.valueOf(2333), termDOList.get(1).getUnpaidInt());
    }

    /**
     * 测试场景：扩展表为空的向后兼容性
     */
    @Test
    public void testUpdateLoanByLoanCode_WithoutTermExt_ShouldNotThrowException() {
        String billNo = "CH20241223001002";
        List<LoanCodeDO> codeBOS = mockLoanCodeBOS(); // 不包含扩展表字段的账务码
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .clsTermExtMap(null) // 扩展表为 null
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        // 应该正常执行，不抛出异常
        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证主表字段正常更新
        Assert.assertEquals(Integer.valueOf(10000), termDOList.get(0).getOrigSchdPrin());
    }

    /**
     * 测试场景：提供扩展表但账务码不需要扩展表字段
     * 预期：正常执行，扩展表字段保持初始值
     */
    @Test
    public void testUpdateLoanByLoanCode_WithTermExtNotUsed() {
        String billNo = "CH20241223001003";
        List<LoanCodeDO> codeBOS = mockLoanCodeBOS(); // 使用基础账务码（不需要扩展表）
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);
        Map<String, TermExtDO> termExtMap = mockTermExtMap(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .clsTermExtMap(termExtMap)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证主表字段正常更新
        Assert.assertEquals(Integer.valueOf(10000), termDOList.get(0).getOrigSchdPrin());

        // 验证扩展表字段保持初始值（未被更新）
        TermExtDO termExt1 = termExtMap.get("CH202408240017151200");
        Assert.assertNotNull(termExt1);
        Assert.assertEquals(Integer.valueOf(0), termExt1.getOriginRebatePrin());
    }

    /**
     * 测试场景：混合更新（使用同一个billNo的多个分期）
     */
    @Test
    public void testUpdateLoanByLoanCode_MultipleTerms() {
        String billNo = "CH20241223001004";
        List<LoanCodeDO> codeBOS = mockMixedLoanCode();
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证主表字段
        Assert.assertEquals(Integer.valueOf(5000), termDOList.get(0).getOrigSchdPrin());
    }

    /**
     * 测试场景：空账务码列表
     * 预期：正常执行，不抛出异常，业务对象不被修改
     */
    @Test
    public void testUpdateLoanByLoanCode_EmptyLoanCodeList() {
        String billNo = "CH20241223001005";
        List<LoanCodeDO> codeBOS = Lists.newArrayList(); // 空列表
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        // 应该正常执行，不抛出异常
        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证数据未被修改
        Assert.assertNull(termDOList.get(0).getOrigSchdPrin());
        Assert.assertNull(termDOList.get(0).getUnpaidPrin());
    }

    /**
     * 测试场景：虚拟账务码(VIRTUAL)过滤
     * 预期：虚拟账务码应被过滤，不影响业务对象
     */
    @Test
    public void testUpdateLoanByLoanCode_FilterVirtualCodes() {
        String billNo = "CH20241223001006";
        List<LoanCodeDO> codeBOS = mockVirtualLoanCodes();
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证虚拟账务码未更新业务对象
        Assert.assertNull(termDOList.get(0).getOrigSchdPrin());
        Assert.assertNull(termDOList.get(0).getUnpaidPrin());
    }

    /**
     * 测试场景：借据维度(BILL dimension)更新
     * 预期：借据级别的账务码应正常处理（当前实现暂无借据级别字段更新）
     */
    @Test
    public void testUpdateLoanByLoanCode_BillDimension() {
        String billNo = "CH20241223001007";
        List<LoanCodeDO> codeBOS = mockBillDimensionLoanCodes(billNo);
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        // 应该正常执行，不抛出异常
        operationService.updateLoanByLoanCode(loanWithCode);

        // 注意：当前实现中 updateLoanByTC 方法为空（// TODO 暂无场景）
        // 因此借据级别的账务码不会实际更新借据字段
    }

    /**
     * 测试场景：状态字段更新
     * 预期：分期的状态字段（代偿、回购、出账、债权所属）应被正确更新
     */
    @Test
    public void testUpdateLoanByLoanCode_StatusUpdate() {
        String billNo = "CH20241223001008";
        List<LoanCodeDO> codeBOS = mockStatusUpdateLoanCodes();
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证第一期的状态字段已更新
        TermDO term1 = termDOList.get(0);
        Assert.assertEquals(CompensateStatus.Y, term1.getCompensated());
        Assert.assertEquals(BuybackStatus.N, term1.getBuyback());
        Assert.assertEquals(Indicator.Y, term1.getOutAccount());
        Assert.assertEquals("PARTNER_A", term1.getOwnedOrg());
    }

    /**
     * 测试场景：MINUS方向的金额调整（还款、调减等场景）
     * 预期：金额应按MINUS方向正确扣减
     */
    @Test
    public void testUpdateLoanByLoanCode_MinusDirection() {
        String billNo = "CH20241223001009";
        List<LoanCodeDO> codeBOS = mockRepaymentLoanCodes();
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);
        // 设置初始值
        termDOList.get(0).setOrigSchdPrin(10000);
        termDOList.get(0).setUnpaidPrin(10000);
        termDOList.get(0).setPaidPrin(0);
        termDOList.get(0).setOrigSchdInt(3000);
        termDOList.get(0).setUnpaidInt(3000);
        termDOList.get(0).setPaidInt(0);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证还款后金额正确扣减
        TermDO term1 = termDOList.get(0);
        Assert.assertEquals(Integer.valueOf(5000), term1.getUnpaidPrin()); // 10000 - 5000
        Assert.assertEquals(Integer.valueOf(5000), term1.getPaidPrin());   // 0 + 5000
        Assert.assertEquals(Integer.valueOf(1000), term1.getUnpaidInt());  // 3000 - 2000
        Assert.assertEquals(Integer.valueOf(2000), term1.getPaidInt());    // 0 + 2000
    }

    /**
     * 测试场景：调减息费（MINUS方向的ADJUST）
     * 预期：应收金额减少，调整金额增加
     */
    @Test
    public void testUpdateLoanByLoanCode_AdjustMinus() {
        String billNo = "CH20241223001010";
        List<LoanCodeDO> codeBOS = mockAdjustMinusLoanCodes();
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);
        // 设置初始值
        termDOList.get(0).setOrigSchdPrin(10000);
        termDOList.get(0).setSchdTotalPrin(10000);
        termDOList.get(0).setUnpaidPrin(10000);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证调减后金额正确变化
        TermDO term1 = termDOList.get(0);
        Assert.assertEquals(Integer.valueOf(9000), term1.getSchdTotalPrin());  // 10000 - 1000
        Assert.assertEquals(Integer.valueOf(9000), term1.getUnpaidPrin());     // 10000 - 1000
    }

    /**
     * 测试场景：分期不匹配的账务码（termId不存在）
     * 预期：不影响现有分期，正常执行
     */
    @Test
    public void testUpdateLoanByLoanCode_UnmatchedTermId() {
        String billNo = "CH20241223001011";
        List<LoanCodeDO> codeBOS = mockLoanCodeWithUnmatchedTermId();
        LoanDO loanDO = mockLoanDO(billNo);
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        // 应该正常执行，不抛出异常
        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证现有分期未被修改
        Assert.assertNull(termDOList.get(0).getOrigSchdPrin());
    }

    /**
     * 测试场景：借据维度 - 应退款金额更新（9100 结清回馈）
     * 预期：应退款金额(schRefundAmt)字段应被正确更新
     */
    @Test
    public void testUpdateLoanByLoanCode_BillRefund_SchRefundAmt() {
        String billNo = "CH20241223001012";
        List<LoanCodeDO> codeBOS = mockRefundSchAmtLoanCodes(billNo);
        LoanDO loanDO = mockLoanDO(billNo);
        loanDO.setSchRefundAmt(0); // 初始应退款金额为0
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证应退款金额已更新
        Assert.assertEquals(Integer.valueOf(5000), loanDO.getSchRefundAmt());
    }

    /**
     * 测试场景：借据维度 - 实退款金额更新（9101 退款成功）
     * 预期：实退款金额(totRefundAmt)字段应被正确更新
     */
    @Test
    public void testUpdateLoanByLoanCode_BillRefund_TotRefundAmt() {
        String billNo = "CH20241223001013";
        List<LoanCodeDO> codeBOS = mockRefundTotAmtLoanCodes(billNo);
        LoanDO loanDO = mockLoanDO(billNo);
        loanDO.setSchRefundAmt(5000); // 应退款5000
        loanDO.setTotRefundAmt(0);    // 初始实退款为0
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证实退款金额已更新
        Assert.assertEquals(Integer.valueOf(5000), loanDO.getTotRefundAmt());
    }

    /**
     * 测试场景：借据维度 - 退款全流程（应退款→实退款）
     * 预期：先记录应退款，再记录实退款，金额正确累加
     */
    @Test
    public void testUpdateLoanByLoanCode_BillRefund_FullProcess() {
        String billNo = "CH20241223001015";
        List<LoanCodeDO> codeBOS = mockRefundFullProcessLoanCodes(billNo);
        LoanDO loanDO = mockLoanDO(billNo);
        loanDO.setSchRefundAmt(0);
        loanDO.setTotRefundAmt(0);
        List<TermDO> termDOList = mockTermDOS(billNo);

        LoanWithCode loanWithCode = LoanWithCode.builder()
                .loanCodeDOS(codeBOS)
                .clsLoan(loanDO)
                .clsTermList(termDOList)
                .loanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .build();

        operationService.updateLoanByLoanCode(loanWithCode);

        // 验证应退款和实退款都已更新
        Assert.assertEquals(Integer.valueOf(8000), loanDO.getSchRefundAmt());
        Assert.assertEquals(Integer.valueOf(8000), loanDO.getTotRefundAmt());
    }

    // ==================== Mock数据辅助方法 ====================

    private static List<TermDO> mockTermDOS(String billNo) {
        List<TermDO> termDOList = Lists.newArrayList();

        TermDO termDO1 = new TermDO();
        termDO1.setBillNo(billNo);
        termDO1.setTermId("CH202408240017151200");
        termDO1.setTermNo(1);

        TermDO termDO2 = new TermDO();
        termDO2.setBillNo(billNo);
        termDO2.setTermId("CH202408240017151201");
        termDO2.setTermNo(2);

        TermDO termDO3 = new TermDO();
        termDO3.setBillNo(billNo);
        termDO3.setTermId("CH202408240017151202");
        termDO3.setTermNo(3);

        termDOList.add(termDO1);
        termDOList.add(termDO2);
        termDOList.add(termDO3);
        return termDOList;
    }

    private static LoanDO mockLoanDO(String billNo) {
        LoanDO loanDO = new LoanDO();
        loanDO.setBillNo(billNo);
        return loanDO;
    }

    /**
     * Mock基础账务码数据（放款入账）
     */
    private static List<LoanCodeDO> mockLoanCodeBOS() {
        return JSONObject.parseArray("[\n" +
                "    {\n" +
                "        \"loanCode\": \"1000\",\n" +
                "        \"loanCodeName\": \"请款\",\n" +
                "        \"loanCodeConfigId\": 1,\n" +
                "        \"amount\": 21000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20240824001715\",\n" +
                "        \"bizSerial\": \"bizSerial\",\n" +
                "        \"event\": \"CREATION\",\n" +
                "        \"incomeDate\": \"2024-08-23T15:26:49.636\",\n" +
                "        \"acId\": \"dca83d7dcc8e4b0fa47b52e11cc2ba94\",\n" +
                "        \"termNo\": 0,\n" +
                "        \"tradeDate\": \"2024-08-23T15:26:49.635\",\n" +
                "        \"uid\": \"uid\"\n" +
                "    },\n" +
                "    {\n" +
                "        \"loanCode\": \"1100\",\n" +
                "        \"loanCodeName\": \"汇款\",\n" +
                "        \"loanCodeConfigId\": 2,\n" +
                "        \"amount\": 21000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20240824001715\",\n" +
                "        \"bizSerial\": \"bizSerial\",\n" +
                "        \"event\": \"CREATION\",\n" +
                "        \"incomeDate\": \"2024-08-23T15:26:49.636\",\n" +
                "        \"acId\": \"8e5ad07478664c57ac3984a5b3270c5e\",\n" +
                "        \"termNo\": 0,\n" +
                "        \"tradeDate\": \"2024-08-23T15:26:49.635\",\n" +
                "        \"uid\": \"uid\"\n" +
                "    },\n" +
                "    {\n" +
                "        \"loanCode\": \"1200\",\n" +
                "        \"loanCodeName\": \"放款入账\",\n" +
                "        \"loanCodeConfigId\": 3,\n" +
                "        \"amount\": 10000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20240824001715\",\n" +
                "        \"bizSerial\": \"bizSerial\",\n" +
                "        \"event\": \"CREATION\",\n" +
                "        \"incomeDate\": \"2024-08-23T15:26:49.636\",\n" +
                "        \"acId\": \"dc3528bd8aad439a9875c31222e46518\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1,\n" +
                "        \"tradeDate\": \"2024-08-23T15:26:49.635\",\n" +
                "        \"uid\": \"uid\"\n" +
                "    },\n" +
                "    {\n" +
                "        \"loanCode\": \"1200\",\n" +
                "        \"loanCodeName\": \"放款入账\",\n" +
                "        \"loanCodeConfigId\": 3,\n" +
                "        \"amount\": 11000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20240824001715\",\n" +
                "        \"bizSerial\": \"bizSerial\",\n" +
                "        \"event\": \"CREATION\",\n" +
                "        \"incomeDate\": \"2024-08-23T15:26:49.636\",\n" +
                "        \"acId\": \"3b12da1fbb34494e88dea9bd0f9bf26b\",\n" +
                "        \"termId\": \"CH202408240017151201\",\n" +
                "        \"termNo\": 2,\n" +
                "        \"tradeDate\": \"2024-08-23T15:26:49.635\",\n" +
                "        \"uid\": \"uid\"\n" +
                "    },\n" +
                "    {\n" +
                "        \"loanCode\": \"1200\",\n" +
                "        \"loanCodeName\": \"放款入账\",\n" +
                "        \"loanCodeConfigId\": 3,\n" +
                "        \"amount\": 3333,\n" +
                "        \"balanceComponent\": \"LEGAL_INTEREST\",\n" +
                "        \"billNo\": \"CH20240824001715\",\n" +
                "        \"bizSerial\": \"bizSerial\",\n" +
                "        \"event\": \"CREATION\",\n" +
                "        \"incomeDate\": \"2024-08-23T15:26:49.636\",\n" +
                "        \"acId\": \"ee22a2fc37f04ebba12285e6423c36d6\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1,\n" +
                "        \"tradeDate\": \"2024-08-23T15:26:49.635\",\n" +
                "        \"uid\": \"uid\"\n" +
                "    },\n" +
                "    {\n" +
                "        \"loanCode\": \"1200\",\n" +
                "        \"loanCodeName\": \"放款入账\",\n" +
                "        \"loanCodeConfigId\": 3,\n" +
                "        \"amount\": 2333,\n" +
                "        \"balanceComponent\": \"LEGAL_INTEREST\",\n" +
                "        \"billNo\": \"CH20240824001715\",\n" +
                "        \"bizSerial\": \"bizSerial\",\n" +
                "        \"event\": \"CREATION\",\n" +
                "        \"incomeDate\": \"2024-08-23T15:26:49.636\",\n" +
                "        \"acId\": \"36bb17980eb64a01bb5aafcd8a1100f9\",\n" +
                "        \"termId\": \"CH202408240017151201\",\n" +
                "        \"termNo\": 2,\n" +
                "        \"tradeDate\": \"2024-08-23T15:26:49.635\",\n" +
                "        \"uid\": \"uid\"\n" +
                "    }\n" +
                "]", LoanCodeDO.class);
    }

    /**
     * Mock包含扩展表字段的账务码数据
     */
    private static List<LoanCodeDO> mockLoanCodeWithExtFields() {
        return JSONObject.parseArray("[\n" +
                "    {\n" +
                "        \"loanCode\": \"2001\",\n" +
                "        \"loanCodeName\": \"返现本金\",\n" +
                "        \"loanCodeConfigId\": 10,\n" +
                "        \"amount\": 1000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20241223001001\",\n" +
                "        \"bizSerial\": \"bizSerial001\",\n" +
                "        \"event\": \"REBATE\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1,\n" +
                "        \"uid\": \"uid001\"\n" +
                "    },\n" +
                "    {\n" +
                "        \"loanCode\": \"2002\",\n" +
                "        \"loanCodeName\": \"已计提利息\",\n" +
                "        \"loanCodeConfigId\": 11,\n" +
                "        \"amount\": 500,\n" +
                "        \"balanceComponent\": \"LEGAL_INTEREST\",\n" +
                "        \"billNo\": \"CH20241223001001\",\n" +
                "        \"bizSerial\": \"bizSerial002\",\n" +
                "        \"event\": \"ACCTING\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1,\n" +
                "        \"uid\": \"uid002\"\n" +
                "    },\n" +
                "    {\n" +
                "        \"loanCode\": \"2003\",\n" +
                "        \"loanCodeName\": \"未计提利息\",\n" +
                "        \"loanCodeConfigId\": 12,\n" +
                "        \"amount\": 300,\n" +
                "        \"balanceComponent\": \"LEGAL_INTEREST\",\n" +
                "        \"billNo\": \"CH20241223001001\",\n" +
                "        \"bizSerial\": \"bizSerial003\",\n" +
                "        \"event\": \"UN_ACCTING\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1,\n" +
                "        \"uid\": \"uid003\"\n" +
                "    }\n" +
                "]", LoanCodeDO.class);
    }

    /**
     * Mock混合字段的账务码（包含多个分期的数据）
     */
    private static List<LoanCodeDO> mockMixedLoanCode() {
        return JSONObject.parseArray("[\n" +
                "    {\n" +
                "        \"loanCode\": \"1200\",\n" +
                "        \"loanCodeName\": \"放款入账\",\n" +
                "        \"loanCodeConfigId\": 3,\n" +
                "        \"amount\": 5000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20241223001004\",\n" +
                "        \"bizSerial\": \"bizSerial004\",\n" +
                "        \"event\": \"CREATION\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1,\n" +
                "        \"uid\": \"uid004\"\n" +
                "    }\n" +
                "]", LoanCodeDO.class);
    }

    /**
     * Mock分期扩展表数据
     */
    private static Map<String, TermExtDO> mockTermExtMap(String billNo) {
        Map<String, TermExtDO> map = Maps.newHashMap();

        TermExtDO termExt1 = new TermExtDO();
        termExt1.setBillNo(billNo);
        termExt1.setTermId("CH202408240017151200");
        termExt1.setOriginRebatePrin(0);
        termExt1.setOriginRebateInt(0);
        termExt1.setOriAcctingInt(0);
        termExt1.setOriUnAcctingInt(0);
        termExt1.setAdjAcctingInt(0);
        termExt1.setAdjUnAcctingInt(0);
        termExt1.setUnAcctingInt(0);
        map.put("CH202408240017151200", termExt1);

        TermExtDO termExt2 = new TermExtDO();
        termExt2.setBillNo(billNo);
        termExt2.setTermId("CH202408240017151201");
        termExt2.setOriginRebatePrin(0);
        termExt2.setOriginRebateInt(0);
        termExt2.setOriAcctingInt(0);
        termExt2.setOriUnAcctingInt(0);
        termExt2.setAdjAcctingInt(0);
        termExt2.setAdjUnAcctingInt(0);
        termExt2.setUnAcctingInt(0);
        map.put("CH202408240017151201", termExt2);

        TermExtDO termExt3 = new TermExtDO();
        termExt3.setBillNo(billNo);
        termExt3.setTermId("CH202408240017151202");
        termExt3.setOriginRebatePrin(0);
        termExt3.setOriginRebateInt(0);
        termExt3.setOriAcctingInt(0);
        termExt3.setOriUnAcctingInt(0);
        termExt3.setAdjAcctingInt(0);
        termExt3.setAdjUnAcctingInt(0);
        termExt3.setUnAcctingInt(0);
        map.put("CH202408240017151202", termExt3);

        return map;
    }

    /**
     * Mock虚拟账务码（transAttribute为VIRTUAL）
     */
    private static List<LoanCodeDO> mockVirtualLoanCodes() {
        return JSONObject.parseArray("[\n" +
                "    {\n" +
                "        \"loanCode\": \"1000\",\n" +
                "        \"loanCodeName\": \"请款\",\n" +
                "        \"loanCodeConfigId\": 1,\n" +
                "        \"amount\": 50000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20241223001006\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1\n" +
                "    },\n" +
                "    {\n" +
                "        \"loanCode\": \"1100\",\n" +
                "        \"loanCodeName\": \"汇款\",\n" +
                "        \"loanCodeConfigId\": 2,\n" +
                "        \"amount\": 50000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20241223001006\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1\n" +
                "    }\n" +
                "]", LoanCodeDO.class);
    }

    /**
     * Mock借据维度(BILL)账务码数据
     */
    private static List<LoanCodeDO> mockBillDimensionLoanCodes(String billNo) {
        List<LoanCodeDO> list = Lists.newArrayList();

        LoanCodeDO code1 = new LoanCodeDO();
        code1.setLoanCode("1200");
        code1.setLoanCodeName("放款入账");
        code1.setLoanCodeConfigId(3L);
        code1.setAmount(50000);
        code1.setBalanceComponent("PRINCIPAL");
        code1.setBillNo(billNo);
        code1.setTermId("CH202408240017151200");
        code1.setTermNo(1);

        list.add(code1);
        return list;
    }

    /**
     * Mock状态更新的账务码数据
     */
    private static List<LoanCodeDO> mockStatusUpdateLoanCodes() {
        List<LoanCodeDO> list = Lists.newArrayList();

        LoanCodeDO code = new LoanCodeDO();
        code.setLoanCode("9040");
        code.setLoanCodeName("代偿入账");
        code.setLoanCodeConfigId(20L);
        code.setAmount(5000);
        code.setBalanceComponent("PRINCIPAL");
        code.setBillNo("CH20241223001008");
        code.setTermId("CH202408240017151200");
        code.setTermNo(1);
        code.setCompensatedStatus(CompensateStatus.Y);
        code.setBuyback(BuybackStatus.N);
        code.setOutAccountStatus(Indicator.Y);
        code.setLabelOwned("PARTNER_A");

        list.add(code);
        return list;
    }

    /**
     * Mock还款入账的账务码数据（MINUS方向）
     */
    private static List<LoanCodeDO> mockRepaymentLoanCodes() {
        return JSONObject.parseArray("[\n" +
                "    {\n" +
                "        \"loanCode\": \"9010\",\n" +
                "        \"loanCodeName\": \"还款入账\",\n" +
                "        \"loanCodeConfigId\": 5,\n" +
                "        \"amount\": 5000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20241223001009\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1\n" +
                "    },\n" +
                "    {\n" +
                "        \"loanCode\": \"9010\",\n" +
                "        \"loanCodeName\": \"还款入账\",\n" +
                "        \"loanCodeConfigId\": 5,\n" +
                "        \"amount\": 2000,\n" +
                "        \"balanceComponent\": \"LEGAL_INTEREST\",\n" +
                "        \"billNo\": \"CH20241223001009\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1\n" +
                "    }\n" +
                "]", LoanCodeDO.class);
    }

    /**
     * Mock调减息费的账务码数据
     */
    private static List<LoanCodeDO> mockAdjustMinusLoanCodes() {
        return JSONObject.parseArray("[\n" +
                "    {\n" +
                "        \"loanCode\": \"3010\",\n" +
                "        \"loanCodeName\": \"调减息费\",\n" +
                "        \"loanCodeConfigId\": 17,\n" +
                "        \"amount\": 1000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20241223001010\",\n" +
                "        \"termId\": \"CH202408240017151200\",\n" +
                "        \"termNo\": 1\n" +
                "    }\n" +
                "]", LoanCodeDO.class);
    }

    /**
     * Mock termId不匹配的账务码数据
     */
    private static List<LoanCodeDO> mockLoanCodeWithUnmatchedTermId() {
        return JSONObject.parseArray("[\n" +
                "    {\n" +
                "        \"loanCode\": \"1200\",\n" +
                "        \"loanCodeName\": \"放款入账\",\n" +
                "        \"loanCodeConfigId\": 3,\n" +
                "        \"amount\": 10000,\n" +
                "        \"balanceComponent\": \"PRINCIPAL\",\n" +
                "        \"billNo\": \"CH20241223001011\",\n" +
                "        \"termId\": \"NONEXISTENT_TERM_ID\",\n" +
                "        \"termNo\": 99\n" +
                "    }\n" +
                "]", LoanCodeDO.class);
    }

    /**
     * Mock应退款账务码数据（9100 结清回馈）
     */
    private static List<LoanCodeDO> mockRefundSchAmtLoanCodes(String billNo) {
        List<LoanCodeDO> list = Lists.newArrayList();

        LoanCodeDO code = new LoanCodeDO();
        code.setLoanCode("9100");
        code.setLoanCodeName("结清回馈");
        code.setLoanCodeConfigId(36L);
        code.setAmount(5000);
        code.setBalanceComponent("REFUND");
        code.setBillNo(billNo);

        list.add(code);
        return list;
    }

    /**
     * Mock实退款账务码数据（9101 退款成功）
     */
    private static List<LoanCodeDO> mockRefundTotAmtLoanCodes(String billNo) {
        List<LoanCodeDO> list = Lists.newArrayList();

        LoanCodeDO code = new LoanCodeDO();
        code.setLoanCode("9101");
        code.setLoanCodeName("退款成功");
        code.setLoanCodeConfigId(38L);
        code.setAmount(5000);
        code.setBalanceComponent("REFUNDED");
        code.setBillNo(billNo);

        list.add(code);
        return list;
    }

    /**
     * Mock退款全流程账务码数据（应退款+实退款）
     */
    private static List<LoanCodeDO> mockRefundFullProcessLoanCodes(String billNo) {
        List<LoanCodeDO> list = Lists.newArrayList();

        // 应退款
        LoanCodeDO code1 = new LoanCodeDO();
        code1.setLoanCode("9100");
        code1.setLoanCodeName("结清回馈");
        code1.setLoanCodeConfigId(36L);
        code1.setAmount(8000);
        code1.setBalanceComponent("REFUND");
        code1.setBillNo(billNo);

        // 实退款
        LoanCodeDO code2 = new LoanCodeDO();
        code2.setLoanCode("9101");
        code2.setLoanCodeName("退款成功");
        code2.setLoanCodeConfigId(38L);
        code2.setAmount(8000);
        code2.setBalanceComponent("REFUNDED");
        code2.setBillNo(billNo);

        list.add(code1);
        list.add(code2);
        return list;
    }
}