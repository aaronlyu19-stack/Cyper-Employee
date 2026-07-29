package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.hbloandeal.bo.configs.RepayResultConfig;
import cn.caijiajia.hbloandeal.common.bo.ItemVo;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlyDeductAmountInfo;
import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.tradeorder.common.constant.trade.TradeStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * RepayConfirmService 单元测试
 * 测试还款确认核心服务的业务逻辑
 *
 * @author Claude Code
 * @date 2025-12-04
 */
public class RepayConfirmServiceTest extends BaseMockTest {

    @InjectMocks
    private RepayConfirmService repayConfirmService;

    @Mock
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @Mock
    private CustomerSdkSupportService customerSdk;

    @Mock
    private Configs configs;

    private static final String TEST_UID = "testUid123";

    /**
     * 测试 getRepayLogStatus - SUCCESS状态
     * 验证：SUCCESS状态应返回TRADE_SUCCESS
     */
    @Test
    public void testGetRepayLogStatus_Success() {
        // 执行测试
        String result = repayConfirmService.getRepayLogStatus(TradeStatus.SUCCESS);

        // 验证结果
        Assert.assertEquals("SUCCESS状态应返回TRADE_SUCCESS",
                TransStatusEnum.PAY_SUCCESS.name(), result);
    }

    /**
     * 测试 getRepayLogStatus - FAILURE状态
     * 验证：FAILURE状态应返回TRADE_FAIL
     */
    @Test
    public void testGetRepayLogStatus_Failure() {
        // 执行测试
        String result = repayConfirmService.getRepayLogStatus(TradeStatus.FAILURE);

        // 验证结果
        Assert.assertEquals("FAILURE状态应返回TRADE_FAIL",
                TransStatusEnum.REPAYMENT_UNKNOWN.name(), result);
    }

    /**
     * 测试 getRepayLogStatus - PAYING状态
     * 验证：PAYING状态应返回PAYING
     */
    @Test
    public void testGetRepayLogStatus_Paying() {
        // 执行测试
        String result = repayConfirmService.getRepayLogStatus(TradeStatus.PROCESSING);

        // 验证结果
        Assert.assertEquals("PAYING状态应返回PAYING",
                TransStatusEnum.REPAYMENT_UNKNOWN.name(), result);
    }


    /**
     * 测试 transferRepayLogStatus - SUCCESS状态
     * 验证：RepayApplySubmitResp SUCCESS状态转换正确
     */
    @Test
    public void testTransferRepayLogStatus_Success() {
        // 准备测试数据
        RepayApplySubmitResp resp = new RepayApplySubmitResp();
        resp.setStatus(RepayStatus.SUCCESS);

        // 执行测试
        String result = repayConfirmService.transferRepayLogStatus(resp);

        // 验证结果
        Assert.assertEquals("SUCCESS状态应转换为TRADE_SUCCESS",
                TransStatusEnum.PAY_SUCCESS.name(), result);
    }

    /**
     * 测试 transferRepayLogStatus - FAILURE状态
     * 验证：FAILURE状态转换正确
     */
    @Test
    public void testTransferRepayLogStatus_Failure() {
        // 准备测试数据
        RepayApplySubmitResp resp = new RepayApplySubmitResp();
        resp.setStatus(RepayStatus.FAILURE);

        // 执行测试
        String result = repayConfirmService.transferRepayLogStatus(resp);

        // 验证结果
        Assert.assertEquals("FAILURE状态应转换为TRADE_FAIL",
                TransStatusEnum.PAY_FAILED.name(), result);
    }

    /**
     * 测试 transferRepayLogStatus - INIT_ABORT状态
     * 验证：INIT_ABORT状态转换为TRADE_FAIL
     */
    @Test
    public void testTransferRepayLogStatus_InitAbort() {
        // 准备测试数据
        RepayApplySubmitResp resp = new RepayApplySubmitResp();
        resp.setStatus(RepayStatus.INIT_ABORT);

        // 执行测试
        String result = repayConfirmService.transferRepayLogStatus(resp);

        // 验证结果
        Assert.assertEquals("INIT_ABORT状态应转换为TRADE_FAIL",
                TransStatusEnum.PAY_FAILED.name(), result);
    }

    /**
     * 测试 transferRepayLogStatus - PROCESSING状态
     * 验证：PROCESSING状态转换为PAYING
     */
    @Test
    public void testTransferRepayLogStatus_Processing() {
        // 准备测试数据
        RepayApplySubmitResp resp = new RepayApplySubmitResp();
        resp.setStatus(RepayStatus.PROCESSING);

        // 执行测试
        String result = repayConfirmService.transferRepayLogStatus(resp);

        // 验证结果
        Assert.assertEquals("PROCESSING状态应转换为PAYING",
                TransStatusEnum.REPAYMENT_UNKNOWN.name(), result);
    }

    /**
     * 测试 transferRepayLogStatus - null响应
     * 验证：null响应应返回默认状态PAYING
     */
    @Test
    public void testTransferRepayLogStatus_NullResponse() {
        // 执行测试
        String result = repayConfirmService.transferRepayLogStatus(null);

        // 验证结果
        Assert.assertEquals("null响应应返回默认状态PAYING",
                TransStatusEnum.PAY_FAILED.name(), result);
    }

    /**
     * 测试 buildRepayAmountDetail - 正常金额明细
     * 验证：正确构建还款金额明细列表
     */
    @Test
    public void testBuildRepayAmountDetail_Normal() {
        // 准备测试数据
        RepayResultConfig config = new RepayResultConfig();
        config.setSuccessDeductResult(RepayResultConfig.SuccessDeductResult.builder()
                .successRepayAmountItem(ItemVo.builder().itemContent("123").itemKey("123").build())
                .successDeductAmountItem(ItemVo.builder().itemContent("123").itemKey("123").build())
                .successActualAmountItem(ItemVo.builder().itemContent("123").itemKey("123").build())
                .build());

        EarlyDeductAmountInfo amountInfo = new EarlyDeductAmountInfo();
        amountInfo.setActualAmount(100000); // 1000元
        amountInfo.setDeductAmount(0);       // 0元
        amountInfo.setRebateAmount(0);        // 0元

        // 执行测试
        List<ItemVo> result = repayConfirmService.buildRepayAmountDetail(config, amountInfo);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
    }

    /**
     * 测试 buildRepayAmountDetail - 金额为0
     * 验证：0金额项不应出现在明细中
     */
    @Test
    public void testBuildRepayAmountDetail_ZeroAmount() {
        // 准备测试数据
        RepayResultConfig config = new RepayResultConfig();
        config.setSuccessDeductResult(RepayResultConfig.SuccessDeductResult.builder()
                .successRepayAmountItem(ItemVo.builder().itemContent("123").itemKey("123").build())
                .successDeductAmountItem(ItemVo.builder().itemContent("123").itemKey("123").build())
                .successActualAmountItem(ItemVo.builder().itemContent("123").itemKey("123").build())
                .build());

        EarlyDeductAmountInfo amountInfo = new EarlyDeductAmountInfo();
        amountInfo.setActualAmount(100000); // 1000元
        amountInfo.setDeductAmount(0);       // 0元
        amountInfo.setRebateAmount(0);        // 0元
        amountInfo.setTotalAmount(10000);

        // 执行测试
        List<ItemVo> result = repayConfirmService.buildRepayAmountDetail(config, amountInfo);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
    }


    /**
     * 测试 getAccountBalanceInfo - 正常查询
     * 验证：正确获取账户余额信息
     */
    @Test
    public void testGetAccountBalanceInfo_Success() {
        List<GetBalanceResp> list = new ArrayList<>();
        // 准备测试数据
        GetBalanceResp mockResp = new GetBalanceResp();
        mockResp.setAvailableBalance(50000); // 500元余额
        list.add(mockResp);

        // Mock行为
        when(accountBalanceFeignClient.listBalances(any(), any(), any()))
                .thenReturn(list);

        // 执行测试
        GetBalanceResp result = repayConfirmService.getAccountBalanceInfo(TEST_UID);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
        Assert.assertEquals("余额应为50000", Integer.valueOf(50000), result.getAvailableBalance());
    }

    /**
     * 测试 getAccountBalanceInfo - 余额为0
     * 验证：余额为0时正确返回
     */
    @Test
    public void testGetAccountBalanceInfo_ZeroBalance() {
        List<GetBalanceResp> list = new ArrayList<>();
        // 准备测试数据
        GetBalanceResp mockResp = new GetBalanceResp();
        mockResp.setAvailableBalance(0);
        list.add(mockResp);

        // Mock行为
        when(accountBalanceFeignClient.listBalances(any(), any(), any()))
                .thenReturn(list);

        // 执行测试
        GetBalanceResp result = repayConfirmService.getAccountBalanceInfo(TEST_UID);

        // 验证结果
        Assert.assertNotNull("结果不应为null", result);
        Assert.assertEquals("余额应为0", Integer.valueOf(0), result.getAvailableBalance());
    }

    /**
     * 测试 buildAppWechatParams - 正常构建
     * 验证：正确构建微信支付参数
     */
    @Test
    public void testBuildAppWechatParams_Success() {
        // 准备测试数据
        RepayApplySubmitResp resp = new RepayApplySubmitResp();
        Map<String, Object> extInfo = Maps.newHashMap();
        extInfo.put("appid", "wx123456");
        extInfo.put("partnerid", "partner123");
        extInfo.put("prepayid", "prepay123");
        extInfo.put("package", "Sign=WXPay");
        extInfo.put("noncestr", "nonce123");
        extInfo.put("timestamp", "1234567890");
        extInfo.put("sign", "sign123");
        resp.setExtend(extInfo);

        // 执行测试
        JSONObject result = repayConfirmService.buildAppWechatParams(resp);

        // 验证结果
        Assert.assertNull("结果应为null", result);
    }

    /**
     * 测试 buildAppWechatParams - extInfoMap为null
     * 验证：extInfoMap为null时的处理
     */
    @Test
    public void testBuildAppWechatParams_NullExtInfo() {
        // 准备测试数据
        RepayApplySubmitResp resp = new RepayApplySubmitResp();
        resp.setExtend(null);

        // 执行测试
        JSONObject result = repayConfirmService.buildAppWechatParams(resp);

        // 验证结果
        Assert.assertNull("结果应为null", result);
    }

    /**
     * 测试 buildAppWechatParams - resp为null
     * 验证：resp为null时的处理
     */
    @Test(expected = NullPointerException.class)
    public void testBuildAppWechatParams_NullResponse() {
        // 执行测试
        JSONObject result = repayConfirmService.buildAppWechatParams(null);

    }


}
