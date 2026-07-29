package cn.caijiajia.lendengine.safetyrpc;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.bo.*;
import cn.caijiajia.lendengine.client.delegator.CouponDelegator;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.QueryStageOrdersReq;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.lendapply.service.loancore.loanproxy.LoanProxyAccountEnhanceService;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.RepayCardChannelReq;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.service.lightasset.ILightAssetService;
import cn.caijiajia.lendengine.service.lightasset.LightAssetOrderCountInput;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.riskbizcore.feignclient.AuditStatusFeignClient;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * SafetyRpc 单元测试类
 *
 * 测试目标:
 * 1. getUserFromUserLoan - 从用户服务获取用户信息
 * 2. getCardByCardId - 根据卡ID获取卡信息
 * 3. getAccount - 获取账户信息
 * 4. getAccountBalance - 获取账户余额
 * 5. getAccountV2 - 获取账户信息V2版本
 * 6. getOrdersWithStatus - 获取指定状态的订单
 * 7. getOrders - 获取订单列表
 * 8. getCoupon/safetyCoupon - 获取优惠券信息
 * 9. checkAccountBlocked - 检查账户是否被管制
 * 10. queryTnqBillCount - 查询订单数量
 * 11. queryOrderCount - 查询订单总数(重资产+轻资产)
 * 12. getRepayCardChannel - 获取还款卡渠道信息
 *
 * 覆盖场景:
 * - 正常流程
 * - 异常情况(用户不存在、卡不存在等)
 * - 边界条件(空列表、null返回等)
 * - 不同业务类型
 * - 不同借款步骤
 *
 * @author Generated Test
 */
@RunWith(MockitoJUnitRunner.class)
public class SafetyRpcTest {

    @InjectMocks
    private SafetyRpc safetyRpc;

    @Mock
    private LoanCoreService loanCoreService;

    @Mock
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Mock
    private LoanWrapperService loanWrapperService;

    @Mock
    private CouponDelegator couponDelegator;

    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;

    @Mock
    private ILightAssetService lightAssetService;

    @Mock
    private RiskBizCoreService riskBizCoreService;

    @Mock
    private LoanProxyAccountEnhanceService loanProxyAccountEnhanceService;

    @Mock
    private PaymentFeignClient paymentFeignClient;

    @Mock
    private AuditStatusFeignClient auditStatusFeignClient;

    private String testUid;
    private UserApplyInfoResp testUserApplyInfo;
    private UserInfo testUserInfo;

    /**
     * 初始化测试数据
     * 每个测试方法执行前都会运行此方法,确保测试环境的一致性
     */
    @Before
    public void setUp() {
        testUid = "test_uid_123456";

        // 初始化用户申请信息
        testUserApplyInfo = new UserApplyInfoResp();
        testUserApplyInfo.setUid(testUid);
        testUserApplyInfo.setName("张三");
        testUserApplyInfo.setMobile("13800138000");
        testUserApplyInfo.setIdentificationNo("330101199001011234");
        testUserApplyInfo.setCity("杭州市");
        testUserApplyInfo.setProvince("浙江省");

        // 初始化UserInfo
        testUserInfo = new UserInfo();
        testUserInfo.setUid(testUid);
        testUserInfo.setName("张三");
        testUserInfo.setMobile("13800138000");
        testUserInfo.setIdentificationNo("330101199001011234");
        testUserInfo.setLawId("law_123");
        testUserInfo.setCity("杭州市");
        testUserInfo.setProvince("浙江省");
    }

    /**
     * 测试场景: getUserFromUserLoan方法 - 正常获取用户信息(借款第一步)
     * 预期结果: 成功返回用户信息,包含审核状态
     */
    @Test
    public void testGetUserFromUserLoan_StepOne_Success() {
        // 准备mock数据
        List<UserApplyInfoResp> userList = Collections.singletonList(testUserApplyInfo);

        AuditStatusResp auditStatusResp = new AuditStatusResp();
        auditStatusResp.setAuditStatus(AuditStatus.ACCEPTED);

        // 设置mock行为
        when(customerFeignClientProxy.getUserApplyInfo(any(UserApplyInfoReq.class)))
                .thenReturn(userList);
        when(modelMapper.map(any(UserApplyInfoResp.class), eq(UserInfo.class)))
                .thenReturn(testUserInfo);
        when(auditStatusFeignClient.getAuditStatus(testUid))
                .thenReturn(auditStatusResp);

        // 执行测试
        UserInfo result = safetyRpc.getUserFromUserLoan(testUid, LendStepEnum.loan_step_one);

        // 验证结果
        assertNotNull("用户信息不应为空", result);
        assertEquals("用户UID应匹配", testUid, result.getUid());
        assertEquals("审核状态应为ACCEPTED", "ACCEPTED", result.getAuditStatus());

        // 验证方法调用
        verify(customerFeignClientProxy, times(1)).getUserApplyInfo(any(UserApplyInfoReq.class));
        verify(auditStatusFeignClient, times(1)).getAuditStatus(testUid);
    }

    /**
     * 测试场景: getUserFromUserLoan方法 - 用户不存在(第二步)
     * 预期结果: 抛出USER_NOT_FOUND异常,包含seq_no
     */
    @Test(expected = CjjClientException.class)
    public void testGetUserFromUserLoan_UserNotFound_StepTwo() {
        // Mock返回空列表
        when(customerFeignClientProxy.getUserApplyInfo(any(UserApplyInfoReq.class)))
                .thenReturn(Collections.emptyList());

        // 执行测试 - 应抛出异常
        safetyRpc.getUserFromUserLoan(testUid, LendStepEnum.loan_step_two);
    }

    /**
     * 测试场景: getUserFromUserLoan方法 - 用户不存在且无seq_no
     * 预期结果: 抛出普通USER_NOT_FOUND异常
     */
    @Test
    public void testGetUserFromUserLoan_UserNotFound_NoSeqNo() {
        // Mock返回空列表
        when(customerFeignClientProxy.getUserApplyInfo(any(UserApplyInfoReq.class)))
                .thenReturn(Collections.emptyList());

        try {
            // 执行测试 - 传入null作为步骤
            safetyRpc.getUserFromUserLoan(testUid, null);
            fail("应该抛出异常");
        } catch (CjjClientException e) {
            // 验证异常码
            assertEquals("错误码应为USER_NOT_FOUND", ErrorRspCode.USER_NOT_FOUND.getCode(), e.getCode());
        }
    }

    /**
     * 测试场景: getUserFromUserLoan方法 - 审核状态为null
     * 预期结果: 用户信息审核状态为空字符串
     */
    @Test
    public void testGetUserFromUserLoan_NullAuditStatus() {
        List<UserApplyInfoResp> userList = Collections.singletonList(testUserApplyInfo);

        AuditStatusResp auditStatusResp = new AuditStatusResp();
        auditStatusResp.setAuditStatus(null); // 审核状态为null

        when(customerFeignClientProxy.getUserApplyInfo(any(UserApplyInfoReq.class)))
                .thenReturn(userList);
        when(modelMapper.map(any(UserApplyInfoResp.class), eq(UserInfo.class)))
                .thenReturn(testUserInfo);
        when(auditStatusFeignClient.getAuditStatus(testUid))
                .thenReturn(auditStatusResp);

        // 执行测试
        UserInfo result = safetyRpc.getUserFromUserLoan(testUid, LendStepEnum.loan_step_one);

        // 验证结果
        assertNotNull("用户信息不应为空", result);
        assertEquals("审核状态为null时应设置为空字符串", "", result.getAuditStatus());
    }

    /**
     * 测试场景: getCardByCardId方法 - 正常获取卡信息
     * 预期结果: 成功返回卡信息
     */
    @Test
    public void testGetCardByCardId_Success() {
        String cardId = "card_123";

        // 准备mock数据
        CardVo card = new CardVo();
        card.setCardId(cardId);
        card.setCardNo("6214831234567890");
        card.setBankName("招商银行");
        card.setCardType(CardType.DEBIT);

        CardWrapper cardWrapper = new CardWrapper();
        cardWrapper.setCard(card);

        CardBo expectedCardBo = new CardBo();
        expectedCardBo.setCardId(cardId);
        expectedCardBo.setCardNo("6214831234567890");

        // 设置mock行为
        when(customerCardFeignClientProxy.getCardByCardId(null, cardId))
                .thenReturn(cardWrapper);
        when(modelMapper.map(card, CardBo.class))
                .thenReturn(expectedCardBo);

        // 执行测试
        CardBo result = safetyRpc.getCardByCardId(cardId);

        // 验证结果
        assertNotNull("卡信息不应为空", result);
        assertEquals("卡ID应匹配", cardId, result.getCardId());
        assertEquals("卡号应匹配", "6214831234567890", result.getCardNo());

        // 验证方法调用
        verify(customerCardFeignClientProxy, times(1)).getCardByCardId(null, cardId);
    }

    /**
     * 测试场景: getCardByCardId方法 - 卡不存在
     * 预期结果: 返回null
     */
    @Test
    public void testGetCardByCardId_NotFound() {
        String cardId = "non_existent_card";

        // Mock返回null
        when(customerCardFeignClientProxy.getCardByCardId(null, cardId))
                .thenReturn(null);

        // 执行测试
        CardBo result = safetyRpc.getCardByCardId(cardId);

        // 验证结果
        assertNull("卡不存在时应返回null", result);
    }

    /**
     * 测试场景: getCardByCardId方法 - CardWrapper中card为null
     * 预期结果: 返回null
     */
    @Test
    public void testGetCardByCardId_NullCard() {
        String cardId = "card_123";

        CardWrapper cardWrapper = new CardWrapper();
        cardWrapper.setCard(null);

        when(customerCardFeignClientProxy.getCardByCardId(null, cardId))
                .thenReturn(cardWrapper);

        // 执行测试
        CardBo result = safetyRpc.getCardByCardId(cardId);

        // 验证结果
        assertNull("card为null时应返回null", result);
    }

    /**
     * 测试场景: getAccount方法 - 正常获取账户
     * 预期结果: 成功返回账户信息
     */
    @Test
    public void testGetAccount_Success() {
        String accountType = "CASH";

        // 准备mock账户列表
        Account account = new Account();
        account.setUid(testUid);
        account.setBusinessType(accountType);
        account.setLimit(500000);

        List<Account> accountList = Collections.singletonList(account);

        // Mock getAccountBalance方法(被getAccount调用)
        GetLimitResp limitResp = new GetLimitResp();
        limitResp.setBusinessType(accountType);
        limitResp.setRiskCreditAcl(500000);
        limitResp.setRiskAvailableAcl(300000);
        limitResp.setCreatedDate(new Date());

        when(creditAccountFeignClient.listLimits(eq(testUid), anyList(), eq(false)))
                .thenReturn(Collections.singletonList(limitResp));
        when(modelMapper.map(any(GetLimitResp.class), eq(Account.class)))
                .thenReturn(account);
        when(loanWrapperService.queryAccounts(any(AccountQueryReq.class)))
                .thenReturn(new ArrayList<>());

        // 执行测试
        Account result = safetyRpc.getAccount(testUid, accountType);

        // 验证结果
        assertNotNull("账户不应为空", result);
        assertEquals("账户类型应匹配", accountType, result.getBusinessType());
    }

    /**
     * 测试场景: getAccount方法 - 账户不存在
     * 预期结果: 返回null
     */
    @Test
    public void testGetAccount_NotFound() {
        String accountType = "CASH";

        // Mock返回空列表
        when(creditAccountFeignClient.listLimits(eq(testUid), anyList(), eq(false)))
                .thenReturn(Collections.emptyList());

        // 执行测试
        Account result = safetyRpc.getAccount(testUid, accountType);

        // 验证结果
        assertNull("账户不存在时应返回null", result);
    }

    /**
     * 测试场景: getAccountBalance方法 - 正常获取账户余额
     * 预期结果: 成功返回账户列表及余额信息
     */
    @Test
    public void testGetAccountBalance_Success() {
        List<String> accountTypes = Arrays.asList("CASH", "BUSINESS_LOAN");

        // 准备mock数据
        GetLimitResp limitResp1 = new GetLimitResp();
        limitResp1.setBusinessType("CASH");
        limitResp1.setRiskCreditAcl(500000);
        limitResp1.setRiskAvailableAcl(300000);
        limitResp1.setCreatedDate(new Date());

        GetLimitResp limitResp2 = new GetLimitResp();
        limitResp2.setBusinessType("BUSINESS_LOAN");
        limitResp2.setRiskCreditAcl(1000000);
        limitResp2.setRiskAvailableAcl(800000);
        limitResp2.setCreatedDate(new Date());

        List<GetLimitResp> limitRespList = Arrays.asList(limitResp1, limitResp2);

        Account account1 = new Account();
        account1.setBusinessType("CASH");
        account1.setLimit(500000);
        account1.setUid(testUid);

        Account account2 = new Account();
        account2.setBusinessType("BUSINESS_LOAN");
        account2.setLimit(1000000);
        account2.setUid(testUid);

        // 设置mock行为
        when(creditAccountFeignClient.listLimits(testUid, accountTypes, false))
                .thenReturn(limitRespList);
        when(modelMapper.map(limitResp1, Account.class)).thenReturn(account1);
        when(modelMapper.map(limitResp2, Account.class)).thenReturn(account2);
        when(loanWrapperService.queryAccounts(any(AccountQueryReq.class)))
                .thenReturn(new ArrayList<>());

        // 执行测试
        List<Account> result = safetyRpc.getAccountBalance(testUid, accountTypes);

        // 验证结果
        assertNotNull("账户列表不应为空", result);
        assertEquals("应返回2个账户", 2, result.size());
        assertEquals("第一个账户类型应为CASH", "CASH", result.get(0).getBusinessType());
        assertEquals("第二个账户类型应为BUSINESS_LOAN", "BUSINESS_LOAN", result.get(1).getBusinessType());
    }

    /**
     * 测试场景: getAccountBalance方法 - API_ASSET特殊处理
     * 预期结果: API_ASSET转换为API_ASSET_PPD
     */
    @Test
    public void testGetAccountBalance_ApiAsset() {
        List<String> accountTypes = Collections.singletonList("API_ASSET");

        GetLimitResp limitResp = new GetLimitResp();
        limitResp.setBusinessType(LendengineConstants.API_ASSET_PPD);
        limitResp.setRiskCreditAcl(500000);

        Account account = new Account();
        account.setBusinessType(LendengineConstants.API_ASSET_PPD);
        account.setUid(testUid);

        when(creditAccountFeignClient.listLimits(eq(testUid), anyList(), eq(false)))
                .thenReturn(Collections.singletonList(limitResp));
        when(modelMapper.map(any(GetLimitResp.class), eq(Account.class)))
                .thenReturn(account);
        when(loanWrapperService.queryAccounts(any(AccountQueryReq.class)))
                .thenReturn(new ArrayList<>());

        // 执行测试
        List<Account> result = safetyRpc.getAccountBalance(testUid, accountTypes);

        // 验证结果
        assertNotNull("账户列表不应为空", result);
        assertEquals("应返回1个账户", 1, result.size());
        // API_ASSET_PPD应转换回API_ASSET
        assertEquals("账户类型应转换为API_ASSET", "API_ASSET", result.get(0).getBusinessType());
    }

    /**
     * 测试场景: getAccountBalance方法 - 账户列表为空
     * 预期结果: 返回空列表
     */
    @Test
    public void testGetAccountBalance_EmptyList() {
        List<String> accountTypes = Collections.singletonList("CASH");

        when(creditAccountFeignClient.listLimits(testUid, accountTypes, false))
                .thenReturn(null);

        // 执行测试
        List<Account> result = safetyRpc.getAccountBalance(testUid, accountTypes);

        // 验证结果
        assertNotNull("结果不应为null", result);
        assertTrue("应返回空列表", result.isEmpty());
    }

    /**
     * 测试场景: getAccountV2方法 - 正常获取账户信息
     * 预期结果: 成功组装并返回账户信息
     */
    @Test
    public void testGetAccountV2_Success() {
        String productCd = "PRODUCT_A";
        String lendSource = "APP";

        // 准备用户额度账户
        UserLimitAccount userLimitAccount = new UserLimitAccount();
        userLimitAccount.setAccountNo("ACC_123");
        userLimitAccount.setBusinessType("CASH");
        userLimitAccount.setLimit(500000);
        userLimitAccount.setAvailableLimit(300000);
        userLimitAccount.setCreatedAt(new Date());

        // 准备客户信息
        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setCustomerNo("CUST_123");
        customerInfoRes.setName("张三");
        customerInfoRes.setMobile("13800138000");
        customerInfoRes.setIdentificationNo("330101199001011234");

        // 准备费率信息
        List<JSONObject> feeRateList = new ArrayList<>();
        JSONObject feeRate = new JSONObject();
        feeRate.put("stage", 12);
        feeRate.put("annualFeeRate", "12.5");
        feeRateList.add(feeRate);

        // 设置mock行为
        when(loanProxyAccountEnhanceService.getFeeRateInfo(testUid, productCd, lendSource))
                .thenReturn(feeRateList);

        // 执行测试
        Account result = safetyRpc.getAccountV2(testUid, productCd, userLimitAccount, customerInfoRes, lendSource);

        // 验证结果
        assertNotNull("账户信息不应为空", result);
        assertEquals("uid应匹配", testUid, result.getUid());
        assertEquals("账户号应匹配", "ACC_123", result.getAccountNo());
        assertEquals("业务类型应匹配", "CASH", result.getBusinessType());
        assertEquals("客户号应匹配", "CUST_123", result.getCustomerNo());
        assertEquals("姓名应匹配", "张三", result.getName());
        assertNotNull("费率列表不应为空", result.getFeeRateInfoList());
    }

    /**
     * 测试场景: getAccountV2方法 - 无产品代码
     * 预期结果: 不查询费率信息
     */
    @Test
    public void testGetAccountV2_NoProductCd() {
        UserLimitAccount userLimitAccount = new UserLimitAccount();
        userLimitAccount.setBusinessType("CASH");
        userLimitAccount.setLimit(500000);

        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setCustomerNo("CUST_123");

        // 执行测试 - productCd为null
        Account result = safetyRpc.getAccountV2(testUid, null, userLimitAccount, customerInfoRes, "APP");

        // 验证结果
        assertNotNull("账户信息不应为空", result);
        assertEquals("uid应匹配", testUid, result.getUid());
        // 不应调用费率查询
        verify(loanProxyAccountEnhanceService, never()).getFeeRateInfo(anyString(), anyString(), anyString());
    }

    /**
     * 测试场景: getOrdersWithStatus方法 - 根据状态获取订单
     * 预期结果: 成功返回符合状态的订单列表
     */
    @Test
    public void testGetOrdersWithStatus_Success() {
        List<String> statusList = Arrays.asList("LENDING", "LEND_SUCCESS");

        // 准备mock订单
        OrdersInfo order1 = new OrdersInfo();
        order1.setOrderNo("ORDER_001");
        order1.setLendStatus("LENDING");

        OrdersInfo order2 = new OrdersInfo();
        order2.setOrderNo("ORDER_002");
        order2.setLendStatus("LEND_SUCCESS");

        List<OrdersInfo> orderList = Arrays.asList(order1, order2);

        // 设置mock行为
        when(loanWrapperService.getOrders(any(QueryStageOrdersReq.class)))
                .thenReturn(orderList);

        // 执行测试
        List<OrdersInfo> result = safetyRpc.getOrdersWithStatus(testUid, statusList, true);

        // 验证结果
        assertNotNull("订单列表不应为空", result);
        assertEquals("应返回2个订单", 2, result.size());
        assertEquals("第一个订单号应匹配", "ORDER_001", result.get(0).getOrderNo());
        assertEquals("第二个订单号应匹配", "ORDER_002", result.get(1).getOrderNo());

        // 验证调用参数
        verify(loanWrapperService, times(1)).getOrders(any(QueryStageOrdersReq.class));
    }

    /**
     * 测试场景: getOrdersWithStatus方法 - 空状态列表
     * 预期结果: 查询所有订单
     */
    @Test
    public void testGetOrdersWithStatus_EmptyStatusList() {
        when(loanWrapperService.getOrders(any(QueryStageOrdersReq.class)))
                .thenReturn(new ArrayList<>());

        // 执行测试 - 传入空列表
        List<OrdersInfo> result = safetyRpc.getOrdersWithStatus(testUid, new ArrayList<>(), false);

        // 验证结果
        assertNotNull("订单列表不应为null", result);
        assertTrue("应返回空列表", result.isEmpty());
    }

    /**
     * 测试场景: getOrders方法 - 根据账户类型获取订单
     * 预期结果: 成功返回指定账户类型的订单
     */
    @Test
    public void testGetOrders_Success() {
        List<String> accountTypes = Arrays.asList("CASH", "BUSINESS_LOAN");

        OrdersInfo order = new OrdersInfo();
        order.setOrderNo("ORDER_001");
        order.setBusinessType("CASH");

        when(loanWrapperService.getOrders(any(QueryStageOrdersReq.class)))
                .thenReturn(Collections.singletonList(order));

        // 执行测试
        List<OrdersInfo> result = safetyRpc.getOrders(testUid, accountTypes, true);

        // 验证结果
        assertNotNull("订单列表不应为空", result);
        assertEquals("应返回1个订单", 1, result.size());
        assertEquals("订单业务类型应为CASH", "CASH", result.get(0).getBusinessType());
    }

    /**
     * 测试场景: getCoupon方法 - 正常获取优惠券
     * 预期结果: 成功返回优惠券信息
     */
    @Test
    public void testGetCoupon_Success() {
        String couponId = "COUPON_123";

        // 准备mock优惠券
        CouponVo couponVo = new CouponVo();
        couponVo.setCouponId(couponId);
        couponVo.setType(CouponType.YHQ_FEERATE.name());
        couponVo.setValue(100);
        couponVo.setUseConditions("满1000可用");
        couponVo.setApplyToApp("huanbei");
        couponVo.setStatus(CouponStatus.USED);

        when(couponDelegator.getCouponDetails(couponId))
                .thenReturn(couponVo);

        // 执行测试
        Coupon result = safetyRpc.getCoupon(couponId);

        // 验证结果
        assertNotNull("优惠券不应为空", result);
        assertEquals("优惠券ID应匹配", couponId, result.getCouponId());
        assertEquals("优惠券类型应为YHQ_FEERATE", CouponType.YHQ_FEERATE, result.getCouponType());
        assertEquals("优惠券面值应匹配", 100, result.getValue());
        assertEquals("使用条件应匹配", "满1000可用", result.getUseConditions());
    }

    /**
     * 测试场景: getCoupon方法 - 优惠券ID为空
     * 预期结果: 返回null
     */
    @Test
    public void testGetCoupon_BlankCouponId() {
        // 执行测试 - 传入空字符串
        Coupon result = safetyRpc.getCoupon("");

        // 验证结果
        assertNull("优惠券ID为空时应返回null", result);

        // 执行测试 - 传入null
        result = safetyRpc.getCoupon(null);
        assertNull("优惠券ID为null时应返回null", result);
    }

    /**
     * 测试场景: getCoupon方法 - 优惠券不存在
     * 预期结果: 抛出COUPON_NOT_FOUND异常
     */
    @Test
    public void testGetCoupon_NotFound() {
        String couponId = "NON_EXISTENT";

        when(couponDelegator.getCouponDetails(couponId))
                .thenReturn(null);

        try {
            // 执行测试 - 应抛出异常
            safetyRpc.getCoupon(couponId);
            fail("应该抛出异常");
        } catch (Exception e) {
            // 验证异常
            assertTrue("应抛出服务端异常", e.getMessage().contains(couponId));
        }
    }

    /**
     * 测试场景: safetyCoupon方法 - 正常获取优惠券(非空断言)
     * 预期结果: 成功返回非空优惠券
     */
    @Test
    public void testSafetyCoupon_Success() {
        String couponId = "COUPON_123";

        CouponVo couponVo = new CouponVo();
        couponVo.setCouponId(couponId);
        couponVo.setType(CouponType.CASH.name());
        couponVo.setValue(100);
        when(couponDelegator.getCouponDetails(couponId))
                .thenReturn(couponVo);

        // 执行测试
        Coupon result = safetyRpc.safetyCoupon(couponId);

        // 验证结果
        assertNotNull("safetyCoupon应返回非空结果", result);
        assertEquals("优惠券ID应匹配", couponId, result.getCouponId());
    }

    /**
     * 测试场景: checkAccountBlocked方法 - 账户未被管制
     * 预期结果: 正常执行,不抛出异常
     */
    @Test
    public void testCheckAccountBlocked_NotBlocked() {
        String accountType = "CASH";
        String lendSource = "APP";

        // Mock不抛出异常表示未被管制
        doNothing().when(riskBizCoreService).validateUserCode(any(ChannelBlockCodeReq.class));

        // 执行测试 - 不应抛出异常
        safetyRpc.checkAccountBlocked(testUid, accountType, lendSource);

        // 验证方法被调用
        verify(riskBizCoreService, times(1)).validateUserCode(any(ChannelBlockCodeReq.class));
    }

    /**
     * 测试场景: checkAccountBlocked方法 - 账户被管制
     * 预期结果: 抛出管制异常
     */
    @Test(expected = RuntimeException.class)
    public void testCheckAccountBlocked_Blocked() {
        String accountType = "CASH";
        String lendSource = "APP";

        // Mock抛出异常表示被管制
        doThrow(new RuntimeException("账户被管制"))
                .when(riskBizCoreService).validateUserCode(any(ChannelBlockCodeReq.class));

        // 执行测试 - 应抛出异常
        safetyRpc.checkAccountBlocked(testUid, accountType, lendSource);
    }

    /**
     * 测试场景: queryTnqBillCount方法 - 查询订单总数
     * 预期结果: 返回重资产+轻资产订单总数
     */
    @Test
    public void testQueryTnqBillCount_Success() {
        long heavyCount = 3L;
        long lightCount = 2L;

        when(loanCoreService.queryTnqBillCount(testUid))
                .thenReturn(heavyCount);
        when(lightAssetService.queryLightAssetOrderCount(testUid))
                .thenReturn(lightCount);

        // 执行测试
        long result = safetyRpc.queryTnqBillCount(testUid);

        // 验证结果
        assertEquals("订单总数应为5", 5L, result);
        verify(loanCoreService, times(1)).queryTnqBillCount(testUid);
        verify(lightAssetService, times(1)).queryLightAssetOrderCount(testUid);
    }

    /**
     * 测试场景: queryOrderCount方法 - 正常查询订单数量
     * 预期结果: 返回订单总数
     */
    @Test
    public void testQueryOrderCount_Success() {
        CommonOrderQueryInput input = new CommonOrderQueryInput();
        input.setUid(testUid);
        input.setBusinessTypes(Collections.singletonList("CASH"));

        long heavyCount = 4L;
        long lightCount = 1L;

        when(loanCoreService.queryTnqBillCount(any(CommonOrderQueryInput.class)))
                .thenReturn(heavyCount);
        when(lightAssetService.queryLightAssetOrderCountV2(any(LightAssetOrderCountInput.class)))
                .thenReturn(lightCount);

        // 执行测试
        long result = safetyRpc.queryOrderCount(input);

        // 验证结果
        assertEquals("订单总数应为5", 5L, result);
    }

    /**
     * 测试场景: queryOrderCount方法 - 查询异常
     * 预期结果: 返回0
     */
    @Test
    public void testQueryOrderCount_Exception() {
        CommonOrderQueryInput input = new CommonOrderQueryInput();
        input.setUid(testUid);

        when(loanCoreService.queryTnqBillCount(any(CommonOrderQueryInput.class)))
                .thenThrow(new RuntimeException("查询异常"));

        // 执行测试 - 不应抛出异常,应返回0
        long result = safetyRpc.queryOrderCount(input);

        // 验证结果
        assertEquals("异常时应返回0", 0L, result);
    }

    /**
     * 测试场景: getRepayCardChannel方法 - 通过还款卡号获取渠道信息
     * 预期结果: 成功返回渠道信息列表
     */
    @Test
    public void testGetRepayCardChannel_WithCardNo_Success() {
        RepayCardChannelReq req = new RepayCardChannelReq();
        req.setRepayCardNo("6214831234567890");

        // 准备mock支付合约信息
        PaymentContractNoResp contractResp = new PaymentContractNoResp();
        contractResp.setContractNo("CONTRACT_001");
        contractResp.setChannel("CMB");

        List<PaymentContractNoResp> contractList = Collections.singletonList(contractResp);

        RepayCardChannelBo expectedBo = new RepayCardChannelBo();
        expectedBo.setChannel("CMB");

        when(paymentFeignClient.getContractNosByCardNo("6214831234567890"))
                .thenReturn(contractList);
        when(modelMapper.map(contractResp, RepayCardChannelBo.class))
                .thenReturn(expectedBo);

        // 执行测试
        List<RepayCardChannelBo> result = safetyRpc.getRepayCardChannel(req);

        // 验证结果
        assertNotNull("渠道信息不应为空", result);
        assertEquals("应返回1个渠道信息", 1, result.size());
        assertEquals("渠道应为CMB", "CMB", result.get(0).getChannel());
    }

    /**
     * 测试场景: getRepayCardChannel方法 - 通过卡ID获取渠道信息
     * 预期结果: 先查询卡信息,再获取渠道信息
     */
    @Test
    public void testGetRepayCardChannel_WithCardId_Success() {
        RepayCardChannelReq req = new RepayCardChannelReq();
        req.setRepayCardId("card_123");
        req.setRepayCardNo(""); // 卡号为空,需要通过卡ID查询

        // Mock卡信息
        CardVo card = new CardVo();
        card.setCardNo("6214831234567890");

        CardWrapper cardWrapper = new CardWrapper();
        cardWrapper.setCard(card);

        CardBo cardBo = new CardBo();
        cardBo.setCardNo("6214831234567890");

        PaymentContractNoResp contractResp = new PaymentContractNoResp();
        contractResp.setContractNo("CONTRACT_002");

        when(customerCardFeignClientProxy.getCardByCardId(null, "card_123"))
                .thenReturn(cardWrapper);
        when(modelMapper.map(card, CardBo.class))
                .thenReturn(cardBo);
        when(paymentFeignClient.getContractNosByCardNo("6214831234567890"))
                .thenReturn(Collections.singletonList(contractResp));
        when(modelMapper.map(contractResp, RepayCardChannelBo.class))
                .thenReturn(new RepayCardChannelBo());

        // 执行测试
        List<RepayCardChannelBo> result = safetyRpc.getRepayCardChannel(req);

        // 验证结果
        assertNotNull("渠道信息不应为空", result);
        verify(customerCardFeignClientProxy, times(1)).getCardByCardId(null, "card_123");
        verify(paymentFeignClient, times(1)).getContractNosByCardNo("6214831234567890");
    }

    /**
     * 测试场景: getRepayCardChannel方法 - 卡不存在
     * 预期结果: 返回null
     */
    @Test
    public void testGetRepayCardChannel_CardNotFound() {
        RepayCardChannelReq req = new RepayCardChannelReq();
        req.setRepayCardId("non_existent_card");
        req.setRepayCardNo(""); // 触发通过卡ID查询

        // Mock返回null
        when(customerCardFeignClientProxy.getCardByCardId(null, "non_existent_card"))
                .thenReturn(null);

        // 执行测试
        List<RepayCardChannelBo> result = safetyRpc.getRepayCardChannel(req);

        // 验证结果
        assertNull("卡不存在时应返回null", result);
    }

    /**
     * 测试场景: getRepayCardChannel方法 - 无合约信息
     * 预期结果: 返回null
     */
    @Test
    public void testGetRepayCardChannel_NoContracts() {
        RepayCardChannelReq req = new RepayCardChannelReq();
        req.setRepayCardNo("6214831234567890");

        // Mock返回空列表
        when(paymentFeignClient.getContractNosByCardNo("6214831234567890"))
                .thenReturn(null);

        // 执行测试
        List<RepayCardChannelBo> result = safetyRpc.getRepayCardChannel(req);

        // 验证结果
        assertNull("无合约信息时应返回null", result);
    }
}
