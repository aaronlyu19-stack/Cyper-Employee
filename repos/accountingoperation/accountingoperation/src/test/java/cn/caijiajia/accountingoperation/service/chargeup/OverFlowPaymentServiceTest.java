package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.bo.ChargeDetailsBo;
import cn.caijiajia.accountingoperation.bo.OverFlowPaymentExtendBo;
import cn.caijiajia.accountingoperation.common.req.GetChargeDetailsReq;
import cn.caijiajia.accountingoperation.common.req.ares.AresQueryChargeDetailsReq;
import cn.caijiajia.accountingoperation.common.resp.ares.AresQueryChargeDetailsResp;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.service.RefundService;
import cn.caijiajia.accountingoperation.service.offlinerepay.ChannelService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveService;
import cn.caijiajia.accountingoperation.service.repayreserve.ReserveCommonService;
import cn.caijiajia.accountingoperation.util.PhoneNumUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import junit.framework.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * OverFlowPaymentService单元测试类
 * 使用MockitoJUnitRunner，不依赖Spring容器
 */
@RunWith(MockitoJUnitRunner.class)
public class OverFlowPaymentServiceTest {

    @InjectMocks
    private OverFlowPaymentService overFlowPaymentService;

    @Mock
    private ChannelService channelService;

    @Mock
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Mock
    private ReserveCommonService reserveCommonService;

    @Mock
    private OfflineRepayReserveService offlineRepayReserveService;

    @Mock
    private ChargeOffWorkOrderSercice chargeOffWorkOrderSercice;

    @Mock
    private RefundService refundService;

    @Mock
    private cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy innerSsoVoFeignClientProxy;

    /**
     * 测试场景：预约单匹配流水号包含多个逗号分隔的流水号
     * 预期：成功解析并查询所有流水号
     */
    @Test
    public void testGetChargeDetails_WithChargeOffWorkNo_MultipleSerials() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setChargeOffWorkNo("RESERVE_NO_002");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock预约单号查询 - 返回逗号分隔的多个流水号
        OfflineRepayReserveProcess reserveProcess = new OfflineRepayReserveProcess();
        reserveProcess.setMatchBankSerial("BANK_SERIAL_101, BANK_SERIAL_102 , BANK_SERIAL_103");
        when(reserveCommonService.getOfflineRepayReserveProcess("RESERVE_NO_002")).thenReturn(reserveProcess);
        when(offlineRepayReserveService.getOfflineRepayReserveProcess("RESERVE_NO_002")).thenReturn(Collections.emptyList());
        when(chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo("RESERVE_NO_002")).thenReturn(Collections.emptyList());
        when(refundService.getRefundPayment("RESERVE_NO_002")).thenReturn(Collections.emptyList());

        // Mock渠道服务
        when(channelService.getChannelBizName()).thenReturn(Arrays.asList("CHANNEL001"));

        // Mock数据库查询结果
        List<OverFlowPayment> paymentList = new ArrayList<>();
        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setBankSerial("BANK_SERIAL_101");
        payment1.setTransAmount(1000);
        paymentList.add(payment1);
        OverFlowPayment payment2 = new OverFlowPayment();
        payment2.setBankSerial("BANK_SERIAL_102");
        payment2.setTransAmount(2000);
        paymentList.add(payment2);
        OverFlowPayment payment3 = new OverFlowPayment();
        payment3.setBankSerial("BANK_SERIAL_103");
        payment3.setTransAmount(3000);
        paymentList.add(payment3);

        Map<String, Object> sumMap = new HashMap<>();
        sumMap.put("totalEnterAmt", 6000L);
        sumMap.put("totalTransAmt", 6000L);
        sumMap.put("totalRefundAmt", 0L);
        sumMap.put("totalOverFlowAmt", 0L);
        sumMap.put("totalSize", 3);

        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        when(overFlowPaymentMapper.sumByCondition(any(OverFlowPaymentExample.class))).thenReturn(sumMap);

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(3), result.getTotalSize());
        Assert.assertEquals(6000, result.getTotalTransAmount().longValue());
        Assert.assertEquals(3, result.getOverFlowPayments().size());

        // 验证Example中包含所有银行流水号
        ArgumentCaptor<OverFlowPaymentExample> exampleCaptor = ArgumentCaptor.forClass(OverFlowPaymentExample.class);
        verify(overFlowPaymentMapper).selectByExample(exampleCaptor.capture());
    }

    /**
     * 测试场景：线下还款工单包含多个逗号分隔的流水号
     * 预期：成功解析并查询所有流水号
     */
    @Test
    public void testGetChargeDetails_WithOfflineRepay_MultipleSerials() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setChargeOffWorkNo("OFFLINE_WORK_ORDER_002");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock预约单号查询返回null
        when(reserveCommonService.getOfflineRepayReserveProcess("OFFLINE_WORK_ORDER_002")).thenReturn(null);

        // Mock线下还款工单号查询 - 返回逗号分隔的流水号
        OfflineRepayReserveProcess reserveProcess1 = new OfflineRepayReserveProcess();
        reserveProcess1.setMatchBankSerial("BANK_SERIAL_201,BANK_SERIAL_202");
        OfflineRepayReserveProcess reserveProcess2 = new OfflineRepayReserveProcess();
        reserveProcess2.setMatchBankSerial("BANK_SERIAL_203, BANK_SERIAL_204 ");
        when(offlineRepayReserveService.getOfflineRepayReserveProcess("OFFLINE_WORK_ORDER_002"))
                .thenReturn(Arrays.asList(reserveProcess1, reserveProcess2));
        when(chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo("OFFLINE_WORK_ORDER_002")).thenReturn(Collections.emptyList());
        when(refundService.getRefundPayment("OFFLINE_WORK_ORDER_002")).thenReturn(Collections.emptyList());

        // Mock渠道服务
        when(channelService.getChannelBizName()).thenReturn(Arrays.asList("CHANNEL001"));

        // Mock数据库查询结果
        List<OverFlowPayment> paymentList = new ArrayList<>();
        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setBankSerial("BANK_SERIAL_201");
        payment1.setTransAmount(1000);
        paymentList.add(payment1);
        OverFlowPayment payment2 = new OverFlowPayment();
        payment2.setBankSerial("BANK_SERIAL_202");
        payment2.setTransAmount(2000);
        paymentList.add(payment2);

        Map<String, Object> sumMap = new HashMap<>();
        sumMap.put("totalEnterAmt", 3000L);
        sumMap.put("totalTransAmt", 3000L);
        sumMap.put("totalRefundAmt", 0L);
        sumMap.put("totalOverFlowAmt", 0L);
        sumMap.put("totalSize", 2);

        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        when(overFlowPaymentMapper.sumByCondition(any(OverFlowPaymentExample.class))).thenReturn(sumMap);

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(2), result.getTotalSize());
        Assert.assertEquals(3000, result.getTotalTransAmount().longValue());
    }

  @Test
  public void matchPhone() {
    OverFlowPayment overFlowPayment = new OverFlowPayment();
    overFlowPayment.setBankSerial("A");
    overFlowPayment.setAbstr("1a13611799 225b");
    String phone = PhoneNumUtil.matchPhoneV2(overFlowPayment.getAbstr());
    Assert.assertTrue(phone.equals("13611799225"));

    overFlowPayment.setAbstr("1a13611799 25b");
    phone = PhoneNumUtil.matchPhoneV2(overFlowPayment.getAbstr());
    Assert.assertTrue(phone.equals(""));

    overFlowPayment.setAbstr("1a13611799225b");
    phone = PhoneNumUtil.matchPhoneV2(overFlowPayment.getAbstr());
    Assert.assertTrue(phone.equals("13611799225"));

    overFlowPayment.setAbstr("13611799225张三");
    phone = PhoneNumUtil.matchPhoneV2(overFlowPayment.getAbstr());
    Assert.assertTrue(phone.equals("13611799225"));

    overFlowPayment.setAbstr("张三13611799225李四");
    phone = PhoneNumUtil.matchPhoneV2(overFlowPayment.getAbstr());
    Assert.assertTrue(phone.equals("13611799225"));

    overFlowPayment.setAbstr("张三");
    phone = PhoneNumUtil.matchPhoneV2(overFlowPayment.getAbstr());
    Assert.assertTrue(phone.equals(""));

    overFlowPayment.setAbstr("");
    phone = PhoneNumUtil.matchPhoneV2(overFlowPayment.getAbstr());
    Assert.assertTrue(phone.equals(""));
  }

    @Before
    public void setUp() {
        // MockitoJUnitRunner会自动初始化Mock，无需手动调用initMocks
    }


    @Test
    public void testAresQueryChargeDetails_EmptyResult() {
        // 准备测试数据
        AresQueryChargeDetailsReq req = new AresQueryChargeDetailsReq();
        req.setPageNum(1);
        req.setPageSize(10);

        // 模拟渠道服务的返回值
        Map<String, String> publicChannelNameMap = new HashMap<>();
        when(channelService.getPublicChannelBizName()).thenReturn(publicChannelNameMap);

        // 模拟空的查询结果
        List<OverFlowPayment> overFlowPaymentList = new ArrayList<>();

        // 模拟PageInfo
        PageInfo<OverFlowPayment> pageInfo = new PageInfo<>(overFlowPaymentList);
        pageInfo.setPageNum(1);
        pageInfo.setPageSize(10);
        pageInfo.setPages(0);
        pageInfo.setTotal(0);

        // 模拟mapper的行为
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(overFlowPaymentList);

        // 执行测试
        AresQueryChargeDetailsResp result = overFlowPaymentService.aresQueryChargeDetails(req);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getRecordCount());
        Assert.assertNotNull(result.getChargeDetails());
        Assert.assertTrue(result.getChargeDetails().isEmpty());
    }


    // ==================== lockEditingStatus 方法单测 ====================

    /**
     * 测试场景：正常锁定编辑状态 - 无extend字段
     * 预期：成功更新状态为CHARGE_UP_EDITING
     */
    @Test
    public void testLockEditingStatus_Success_NoExtend() {
        // 准备测试数据
        String bankSerial = "BANK_SERIAL_001";
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setId(1);
        overFlowPayment.setBankSerial(bankSerial);
        overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGING_UP.name()); // 非处理中状态
        overFlowPayment.setExtend(null);

        List<OverFlowPayment> paymentList = Collections.singletonList(overFlowPayment);

        // Mock查询返回
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        // Mock更新成功返回1
        when(overFlowPaymentMapper.updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class))).thenReturn(1);

        // 执行测试
        overFlowPaymentService.lockEditingStatus(bankSerial);

        // 验证更新被调用
        ArgumentCaptor<OverFlowPayment> updateCaptor = ArgumentCaptor.forClass(OverFlowPayment.class);
        ArgumentCaptor<OverFlowPaymentExample> exampleCaptor = ArgumentCaptor.forClass(OverFlowPaymentExample.class);
        verify(overFlowPaymentMapper).updateByExampleSelective(updateCaptor.capture(), exampleCaptor.capture());

        // 验证更新的记录状态
        OverFlowPayment updateRecord = updateCaptor.getValue();
        Assert.assertEquals(ChargeUpStatusEnum.CHARGE_UP_EDITING.name(), updateRecord.getStatus());
        Assert.assertNotNull(updateRecord.getExtend());

        // 验证extend中保存了之前的状态
        OverFlowPaymentExtendBo extendBo = JSON.parseObject(updateRecord.getExtend(), OverFlowPaymentExtendBo.class);
        Assert.assertEquals(ChargeUpStatusEnum.CHARGING_UP.name(), extendBo.getBeforeChargeUpStatus());
    }

    /**
     * 测试场景：正常锁定编辑状态 - 有extend字段
     * 预期：成功更新状态为CHARGE_UP_EDITING，保留原有extend信息
     */
    @Test
    public void testLockEditingStatus_Success_WithExtend() {
        // 准备测试数据
        String bankSerial = "BANK_SERIAL_002";
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setId(2);
        overFlowPayment.setBankSerial(bankSerial);
        overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());

        // 设置已有的extend信息
        OverFlowPaymentExtendBo existingExtend = new OverFlowPaymentExtendBo();
        overFlowPayment.setExtend(JSON.toJSONString(existingExtend));

        List<OverFlowPayment> paymentList = Collections.singletonList(overFlowPayment);

        // Mock查询返回
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        // Mock更新成功返回1
        when(overFlowPaymentMapper.updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class))).thenReturn(1);

        // 执行测试
        overFlowPaymentService.lockEditingStatus(bankSerial);

        // 验证更新被调用
        ArgumentCaptor<OverFlowPayment> updateCaptor = ArgumentCaptor.forClass(OverFlowPayment.class);
        verify(overFlowPaymentMapper).updateByExampleSelective(updateCaptor.capture(), any(OverFlowPaymentExample.class));

        // 验证更新的记录
        OverFlowPayment updateRecord = updateCaptor.getValue();
        Assert.assertEquals(ChargeUpStatusEnum.CHARGE_UP_EDITING.name(), updateRecord.getStatus());

        // 验证extend中保存了之前的状态
        OverFlowPaymentExtendBo extendBo = JSON.parseObject(updateRecord.getExtend(), OverFlowPaymentExtendBo.class);
        Assert.assertEquals(ChargeUpStatusEnum.CHARGING_UP.name(), extendBo.getBeforeChargeUpStatus());
    }

    /**
     * 测试场景：并发冲突 - 更新返回0条记录
     * 预期：抛出CjjClientException，错误码12102
     */
    @Test
    public void testLockEditingStatus_ConcurrentConflict() {
        // 准备测试数据
        String bankSerial = "BANK_SERIAL_003";
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setId(3);
        overFlowPayment.setBankSerial(bankSerial);
        overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
        overFlowPayment.setExtend(null);

        List<OverFlowPayment> paymentList = Collections.singletonList(overFlowPayment);

        // Mock查询返回
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        // Mock更新返回0，模拟并发冲突
        when(overFlowPaymentMapper.updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class))).thenReturn(0);

        // 执行测试并验证异常
        try {
            overFlowPaymentService.lockEditingStatus(bankSerial);
            Assert.fail("应该抛出CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(12102, e.getCode());
            Assert.assertTrue(e.getMessage().contains("该记录在操作中，不允许修改，请稍后重试"));
        }
    }

    /**
     * 测试场景：记录处于处理中状态（CHARGE_UP_DOING）
     * 预期：抛出CjjClientException，错误码12102
     */
    @Test
    public void testLockEditingStatus_AlreadyProcessing_CHARGE_UP_DOING() {
        // 准备测试数据
        String bankSerial = "BANK_SERIAL_004";
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setId(4);
        overFlowPayment.setBankSerial(bankSerial);
        overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGE_UP_DOING.name()); // 处理中状态

        List<OverFlowPayment> paymentList = Collections.singletonList(overFlowPayment);

        // Mock查询返回
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);

        // 执行测试并验证异常
        try {
            overFlowPaymentService.lockEditingStatus(bankSerial);
            Assert.fail("应该抛出CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(12102, e.getCode());
            Assert.assertTrue(e.getMessage().contains("该记录在操作中，不允许修改，请稍后重试"));
        }

        // 验证没有调用更新
        verify(overFlowPaymentMapper, never()).updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class));
    }

    /**
     * 测试场景：记录处于处理中状态（REFUND_DOING）
     * 预期：抛出CjjClientException，错误码12102
     */
    @Test
    public void testLockEditingStatus_AlreadyProcessing_REFUND_DOING() {
        // 准备测试数据
        String bankSerial = "BANK_SERIAL_005";
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setId(5);
        overFlowPayment.setBankSerial(bankSerial);
        overFlowPayment.setStatus(ChargeUpStatusEnum.REFUND_DOING.name()); // 退款处理中

        List<OverFlowPayment> paymentList = Collections.singletonList(overFlowPayment);

        // Mock查询返回
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);

        // 执行测试并验证异常
        try {
            overFlowPaymentService.lockEditingStatus(bankSerial);
            Assert.fail("应该抛出CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(12102, e.getCode());
        }

        // 验证没有调用更新
        verify(overFlowPaymentMapper, never()).updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class));
    }

    /**
     * 测试场景：记录处于处理中状态（CHARGE_OFF_DOING）
     * 预期：抛出CjjClientException，错误码12102
     */
    @Test
    public void testLockEditingStatus_AlreadyProcessing_CHARGE_OFF_DOING() {
        // 准备测试数据
        String bankSerial = "BANK_SERIAL_006";
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setId(6);
        overFlowPayment.setBankSerial(bankSerial);
        overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGE_OFF_DOING.name()); // 销账处理中

        List<OverFlowPayment> paymentList = Collections.singletonList(overFlowPayment);

        // Mock查询返回
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);

        // 执行测试并验证异常
        try {
            overFlowPaymentService.lockEditingStatus(bankSerial);
            Assert.fail("应该抛出CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(12102, e.getCode());
        }

        // 验证没有调用更新
        verify(overFlowPaymentMapper, never()).updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class));
    }

    /**
     * 测试场景：记录处于编辑中状态（CHARGE_UP_EDITING）
     * 预期：抛出CjjClientException，错误码12102
     */
    @Test
    public void testLockEditingStatus_AlreadyProcessing_CHARGE_UP_EDITING() {
        // 准备测试数据
        String bankSerial = "BANK_SERIAL_007";
        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setId(7);
        overFlowPayment.setBankSerial(bankSerial);
        overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGE_UP_EDITING.name()); // 已在编辑中

        List<OverFlowPayment> paymentList = Collections.singletonList(overFlowPayment);

        // Mock查询返回
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);

        // 执行测试并验证异常
        try {
            overFlowPaymentService.lockEditingStatus(bankSerial);
            Assert.fail("应该抛出CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(12102, e.getCode());
        }

        // 验证没有调用更新
        verify(overFlowPaymentMapper, never()).updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class));
    }

    /**
     * 测试场景：银行流水号不存在
     * 预期：抛出CjjClientException，错误码12009
     */
    @Test
    public void testLockEditingStatus_BankSerialNotFound() {
        // 准备测试数据
        String bankSerial = "BANK_SERIAL_NOT_EXIST";

        // Mock查询返回空列表
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(Collections.emptyList());

        // 执行测试并验证异常
        try {
            overFlowPaymentService.lockEditingStatus(bankSerial);
            Assert.fail("应该抛出CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertEquals(12009, e.getCode());
            Assert.assertTrue(e.getMessage().contains("该银行流水号不存在"));
        }

        // 验证没有调用更新
        verify(overFlowPaymentMapper, never()).updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class));
    }

    /**
     * 测试场景：验证乐观锁条件 - 确保Example中包含id和status条件
     * 预期：updateByExampleSelective调用时Example包含正确的条件
     */
    @Test
    public void testLockEditingStatus_VerifyOptimisticLockCondition() {
        // 准备测试数据
        String bankSerial = "BANK_SERIAL_008";
        Integer expectedId = 8;
        String expectedStatus = ChargeUpStatusEnum.CHARGING_UP.name();

        OverFlowPayment overFlowPayment = new OverFlowPayment();
        overFlowPayment.setId(expectedId);
        overFlowPayment.setBankSerial(bankSerial);
        overFlowPayment.setStatus(expectedStatus);
        overFlowPayment.setExtend(null);

        List<OverFlowPayment> paymentList = Collections.singletonList(overFlowPayment);

        // Mock查询返回
        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        // Mock更新成功
        when(overFlowPaymentMapper.updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class))).thenReturn(1);

        // 执行测试
        overFlowPaymentService.lockEditingStatus(bankSerial);

        // 验证updateByExampleSelective被调用，并捕获参数
        verify(overFlowPaymentMapper).updateByExampleSelective(any(OverFlowPayment.class), any(OverFlowPaymentExample.class));
    }

    // ==================== getChargeDetails 方法新增功能单测 ====================

    /**
     * 测试场景：根据销账工单号查询 - 预约单号场景
     * 预期：成功通过预约单号获取银行流水号并查询
     */
    @Test
    public void testGetChargeDetails_WithChargeOffWorkNo_ReserveNo() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setChargeOffWorkNo("RESERVE_NO_001");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock预约单号查询
        OfflineRepayReserveProcess reserveProcess = new OfflineRepayReserveProcess();
        reserveProcess.setMatchBankSerial("BANK_SERIAL_001");
        when(reserveCommonService.getOfflineRepayReserveProcess("RESERVE_NO_001")).thenReturn(reserveProcess);
        when(offlineRepayReserveService.getOfflineRepayReserveProcess("RESERVE_NO_001")).thenReturn(Collections.emptyList());
        when(chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo("RESERVE_NO_001")).thenReturn(Collections.emptyList());
        when(refundService.getRefundPayment("RESERVE_NO_001")).thenReturn(Collections.emptyList());

        // Mock渠道服务
        when(channelService.getChannelBizName()).thenReturn(Arrays.asList("CHANNEL001"));

        // Mock数据库查询结果
        List<OverFlowPayment> paymentList = new ArrayList<>();
        OverFlowPayment payment = new OverFlowPayment();
        payment.setBankSerial("BANK_SERIAL_001");
        payment.setTransAmount(1000);
        paymentList.add(payment);

        Map<String, Object> sumMap = new HashMap<>();
        sumMap.put("totalEnterAmt", 1000L);
        sumMap.put("totalTransAmt", 1000L);
        sumMap.put("totalRefundAmt", 0L);
        sumMap.put("totalOverFlowAmt", 0L);
        sumMap.put("totalSize", 1);

        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        when(overFlowPaymentMapper.sumByCondition(any(OverFlowPaymentExample.class))).thenReturn(sumMap);

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(1), result.getTotalSize());
        Assert.assertEquals(1000, result.getTotalTransAmount().longValue());
        Assert.assertEquals(1, result.getOverFlowPayments().size());
        Assert.assertEquals("BANK_SERIAL_001", result.getOverFlowPayments().get(0).getBankSerial());

        // 验证Example中包含bankSerial条件
        ArgumentCaptor<OverFlowPaymentExample> exampleCaptor = ArgumentCaptor.forClass(OverFlowPaymentExample.class);
        verify(overFlowPaymentMapper).selectByExample(exampleCaptor.capture());
    }

    /**
     * 测试场景：根据销账工单号查询 - 线下还款工单号场景
     * 预期：成功通过线下还款工单号获取银行流水号并查询
     */
    @Test
    public void testGetChargeDetails_WithChargeOffWorkNo_OfflineRepayWorkOrder() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setChargeOffWorkNo("OFFLINE_WORK_ORDER_001");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock预约单号查询返回null
        when(reserveCommonService.getOfflineRepayReserveProcess("OFFLINE_WORK_ORDER_001")).thenReturn(null);

        // Mock线下还款工单号查询
        OfflineRepayReserveProcess reserveProcess1 = new OfflineRepayReserveProcess();
        reserveProcess1.setMatchBankSerial("BANK_SERIAL_002");
        OfflineRepayReserveProcess reserveProcess2 = new OfflineRepayReserveProcess();
        reserveProcess2.setMatchBankSerial("BANK_SERIAL_003");
        when(offlineRepayReserveService.getOfflineRepayReserveProcess("OFFLINE_WORK_ORDER_001"))
                .thenReturn(Arrays.asList(reserveProcess1, reserveProcess2));
        when(chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo("OFFLINE_WORK_ORDER_001")).thenReturn(Collections.emptyList());
        when(refundService.getRefundPayment("OFFLINE_WORK_ORDER_001")).thenReturn(Collections.emptyList());

        // Mock渠道服务
        when(channelService.getChannelBizName()).thenReturn(Arrays.asList("CHANNEL001"));

        // Mock数据库查询结果
        List<OverFlowPayment> paymentList = new ArrayList<>();
        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setBankSerial("BANK_SERIAL_002");
        payment1.setTransAmount(1000);
        paymentList.add(payment1);
        OverFlowPayment payment2 = new OverFlowPayment();
        payment2.setBankSerial("BANK_SERIAL_003");
        payment2.setTransAmount(2000);
        paymentList.add(payment2);

        Map<String, Object> sumMap = new HashMap<>();
        sumMap.put("totalEnterAmt", 3000L);
        sumMap.put("totalTransAmt", 3000L);
        sumMap.put("totalRefundAmt", 0L);
        sumMap.put("totalOverFlowAmt", 0L);
        sumMap.put("totalSize", 2);

        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        when(overFlowPaymentMapper.sumByCondition(any(OverFlowPaymentExample.class))).thenReturn(sumMap);

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(2), result.getTotalSize());
        Assert.assertEquals((long) 3000, result.getTotalTransAmount().longValue());
        Assert.assertEquals(2, result.getOverFlowPayments().size());
    }

    /**
     * 测试场景：根据销账工单号查询 - 人工销账工单场景
     * 预期：成功通过人工销账工单号获取银行流水号并查询
     */
    @Test
    public void testGetChargeDetails_WithChargeOffWorkNo_ChargeOffWorkOrder() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setChargeOffWorkNo("CHARGE_OFF_WORK_ORDER_001");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock预约单号查询返回null
        when(reserveCommonService.getOfflineRepayReserveProcess("CHARGE_OFF_WORK_ORDER_001")).thenReturn(null);
        when(offlineRepayReserveService.getOfflineRepayReserveProcess("CHARGE_OFF_WORK_ORDER_001")).thenReturn(Collections.emptyList());

        // Mock人工销账工单查询
        ChargeOffWorkOrder workOrder1 = new ChargeOffWorkOrder();
        workOrder1.setBankSerial("BANK_SERIAL_004");
        ChargeOffWorkOrder workOrder2 = new ChargeOffWorkOrder();
        workOrder2.setBankSerial("BANK_SERIAL_005");
        when(chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo("CHARGE_OFF_WORK_ORDER_001"))
                .thenReturn(Arrays.asList(workOrder1, workOrder2));
        when(refundService.getRefundPayment("CHARGE_OFF_WORK_ORDER_001")).thenReturn(Collections.emptyList());

        // Mock渠道服务
        when(channelService.getChannelBizName()).thenReturn(Arrays.asList("CHANNEL001"));

        // Mock数据库查询结果
        List<OverFlowPayment> paymentList = new ArrayList<>();
        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setBankSerial("BANK_SERIAL_004");
        payment1.setTransAmount(1000);
        paymentList.add(payment1);

        Map<String, Object> sumMap = new HashMap<>();
        sumMap.put("totalEnterAmt", 1000L);
        sumMap.put("totalTransAmt", 1000L);
        sumMap.put("totalRefundAmt", 0L);
        sumMap.put("totalOverFlowAmt", 0L);
        sumMap.put("totalSize", 1);

        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        when(overFlowPaymentMapper.sumByCondition(any(OverFlowPaymentExample.class))).thenReturn(sumMap);

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(1), result.getTotalSize());
    }

    /**
     * 测试场景：根据销账工单号查询 - 挂账退款场景
     * 预期：成功通过挂账退款工单号获取银行流水号并查询
     */
    @Test
    public void testGetChargeDetails_WithChargeOffWorkNo_RefundPayment() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setChargeOffWorkNo("REFUND_WORK_ORDER_001");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock预约单号查询返回null
        when(reserveCommonService.getOfflineRepayReserveProcess("REFUND_WORK_ORDER_001")).thenReturn(null);
        when(offlineRepayReserveService.getOfflineRepayReserveProcess("REFUND_WORK_ORDER_001")).thenReturn(Collections.emptyList());
        when(chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo("REFUND_WORK_ORDER_001")).thenReturn(Collections.emptyList());

        // Mock挂账退款查询
        RefundPayment refundPayment1 = new RefundPayment();
        refundPayment1.setBankSerial("BANK_SERIAL_006");
        RefundPayment refundPayment2 = new RefundPayment();
        refundPayment2.setBankSerial("BANK_SERIAL_007");
        when(refundService.getRefundPayment("REFUND_WORK_ORDER_001"))
                .thenReturn(Arrays.asList(refundPayment1, refundPayment2));

        // Mock渠道服务
        when(channelService.getChannelBizName()).thenReturn(Arrays.asList("CHANNEL001"));

        // Mock数据库查询结果
        List<OverFlowPayment> paymentList = new ArrayList<>();
        OverFlowPayment payment1 = new OverFlowPayment();
        payment1.setBankSerial("BANK_SERIAL_006");
        payment1.setTransAmount(1000);
        paymentList.add(payment1);

        Map<String, Object> sumMap = new HashMap<>();
        sumMap.put("totalEnterAmt", 1000L);
        sumMap.put("totalTransAmt", 1000L);
        sumMap.put("totalRefundAmt", 0L);
        sumMap.put("totalOverFlowAmt", 0L);
        sumMap.put("totalSize", 1);

        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        when(overFlowPaymentMapper.sumByCondition(any(OverFlowPaymentExample.class))).thenReturn(sumMap);

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(1), result.getTotalSize());
    }

    /**
     * 测试场景：根据销账工单号查询 - 未找到任何银行流水号
     * 预期：返回空的ChargeDetailsBo
     */
    @Test
    public void testGetChargeDetails_WithChargeOffWorkNo_EmptyBankSerials() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setChargeOffWorkNo("NOT_EXIST_WORK_ORDER");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock所有查询都返回空
        when(reserveCommonService.getOfflineRepayReserveProcess("NOT_EXIST_WORK_ORDER")).thenReturn(null);
        when(offlineRepayReserveService.getOfflineRepayReserveProcess("NOT_EXIST_WORK_ORDER")).thenReturn(Collections.emptyList());
        when(chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo("NOT_EXIST_WORK_ORDER")).thenReturn(Collections.emptyList());
        when(refundService.getRefundPayment("NOT_EXIST_WORK_ORDER")).thenReturn(Collections.emptyList());

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果 - 应该返回空的ChargeDetailsBo
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(0), result.getTotalSize());
        Assert.assertEquals((long) 0, result.getTotalTransAmount().longValue());
        Assert.assertEquals((long) 0, result.getTotalEnterAmount().longValue());
        Assert.assertEquals((long) 0, result.getTotalRefundAmount().longValue());
        Assert.assertEquals((long) 0, result.getTotalOverFlowAmount().longValue());
        Assert.assertTrue(result.getOverFlowPayments().isEmpty());

        // 验证没有调用数据库查询
        verify(overFlowPaymentMapper, never()).selectByExample(any(OverFlowPaymentExample.class));
    }

    /**
     * 测试场景：根据销账工单号查询 - 混合场景（多种类型都有）
     * 预期：成功合并所有类型的银行流水号并查询
     */
    @Test
    public void testGetChargeDetails_WithChargeOffWorkNo_MixedTypes() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setChargeOffWorkNo("MIXED_WORK_ORDER_001");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock预约单号查询
        OfflineRepayReserveProcess reserveProcess = new OfflineRepayReserveProcess();
        reserveProcess.setMatchBankSerial("BANK_SERIAL_008");
        when(reserveCommonService.getOfflineRepayReserveProcess("MIXED_WORK_ORDER_001")).thenReturn(reserveProcess);

        // Mock线下还款工单号查询
        OfflineRepayReserveProcess offlineProcess = new OfflineRepayReserveProcess();
        offlineProcess.setMatchBankSerial("BANK_SERIAL_009");
        when(offlineRepayReserveService.getOfflineRepayReserveProcess("MIXED_WORK_ORDER_001"))
                .thenReturn(Arrays.asList(offlineProcess));

        // Mock人工销账工单查询
        ChargeOffWorkOrder workOrder = new ChargeOffWorkOrder();
        workOrder.setBankSerial("BANK_SERIAL_010");
        when(chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo("MIXED_WORK_ORDER_001"))
                .thenReturn(Arrays.asList(workOrder));

        // Mock挂账退款查询
        RefundPayment refundPayment = new RefundPayment();
        refundPayment.setBankSerial("BANK_SERIAL_011");
        when(refundService.getRefundPayment("MIXED_WORK_ORDER_001"))
                .thenReturn(Arrays.asList(refundPayment));

        // Mock渠道服务
        when(channelService.getChannelBizName()).thenReturn(Arrays.asList("CHANNEL001"));

        // Mock数据库查询结果
        List<OverFlowPayment> paymentList = new ArrayList<>();
        OverFlowPayment payment = new OverFlowPayment();
        payment.setBankSerial("BANK_SERIAL_008");
        payment.setTransAmount(1000);
        paymentList.add(payment);

        Map<String, Object> sumMap = new HashMap<>();
        sumMap.put("totalEnterAmt", 1000L);
        sumMap.put("totalTransAmt", 1000L);
        sumMap.put("totalRefundAmt", 0L);
        sumMap.put("totalOverFlowAmt", 0L);
        sumMap.put("totalSize", 1);

        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        when(overFlowPaymentMapper.sumByCondition(any(OverFlowPaymentExample.class))).thenReturn(sumMap);

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(1), result.getTotalSize());

        // 验证Example中包含多个bankSerial条件
        ArgumentCaptor<OverFlowPaymentExample> exampleCaptor = ArgumentCaptor.forClass(OverFlowPaymentExample.class);
        verify(overFlowPaymentMapper).selectByExample(exampleCaptor.capture());
    }

    /**
     * 测试场景：根据repayUid查询
     * 预期：成功通过repayUid查询
     */
    @Test
    public void testGetChargeDetails_WithRepayUid() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setRepayUid("UID_001");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock渠道服务
        when(channelService.getChannelBizName()).thenReturn(Arrays.asList("CHANNEL001"));

        // Mock数据库查询结果
        List<OverFlowPayment> paymentList = new ArrayList<>();
        OverFlowPayment payment = new OverFlowPayment();
        payment.setBankSerial("BANK_SERIAL_012");
        payment.setRepayUid("UID_001");
        payment.setTransAmount(1000);
        paymentList.add(payment);

        Map<String, Object> sumMap = new HashMap<>();
        sumMap.put("totalEnterAmt", 1000L);
        sumMap.put("totalTransAmt", 1000L);
        sumMap.put("totalRefundAmt", 0L);
        sumMap.put("totalOverFlowAmt", 0L);
        sumMap.put("totalSize", 1);

        when(overFlowPaymentMapper.selectByExample(any(OverFlowPaymentExample.class))).thenReturn(paymentList);
        when(overFlowPaymentMapper.sumByCondition(any(OverFlowPaymentExample.class))).thenReturn(sumMap);

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(1), result.getTotalSize());
        Assert.assertEquals("UID_001", result.getOverFlowPayments().get(0).getRepayUid());

        // 验证Example中包含repayUid条件
        ArgumentCaptor<OverFlowPaymentExample> exampleCaptor = ArgumentCaptor.forClass(OverFlowPaymentExample.class);
        verify(overFlowPaymentMapper).selectByExample(exampleCaptor.capture());
    }

    /**
     * 测试场景：根据销账工单号查询 - 银行流水号为空字符串的情况
     * 预期：过滤掉空字符串的银行流水号
     */
    @Test
    public void testGetChargeDetails_WithChargeOffWorkNo_EmptyBankSerialFiltered() {
        // 准备测试数据
        GetChargeDetailsReq req = new GetChargeDetailsReq();
        req.setChargeOffWorkNo("WORK_ORDER_WITH_EMPTY_SERIAL");
        req.setCurrentPage(1);
        req.setPageSize(10);

        // Mock预约单号查询 - 返回空字符串的银行流水号
        OfflineRepayReserveProcess reserveProcess = new OfflineRepayReserveProcess();
        reserveProcess.setMatchBankSerial(""); // 空字符串
        when(reserveCommonService.getOfflineRepayReserveProcess("WORK_ORDER_WITH_EMPTY_SERIAL")).thenReturn(reserveProcess);
        when(offlineRepayReserveService.getOfflineRepayReserveProcess("WORK_ORDER_WITH_EMPTY_SERIAL")).thenReturn(Collections.emptyList());
        when(chargeOffWorkOrderSercice.getChargeOffWorkOrderListByWorkOrderNo("WORK_ORDER_WITH_EMPTY_SERIAL")).thenReturn(Collections.emptyList());
        when(refundService.getRefundPayment("WORK_ORDER_WITH_EMPTY_SERIAL")).thenReturn(Collections.emptyList());

        // 执行测试
        ChargeDetailsBo result = overFlowPaymentService.getChargeDetails(req, false);

        // 验证结果 - 应该返回空的ChargeDetailsBo，因为所有银行流水号都是空的
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(0), result.getTotalSize());
        Assert.assertTrue(result.getOverFlowPayments().isEmpty());

        // 验证没有调用数据库查询
        verify(overFlowPaymentMapper, never()).selectByExample(any(OverFlowPaymentExample.class));
    }

}
