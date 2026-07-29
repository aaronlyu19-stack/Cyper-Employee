package cn.caijiajia.channelcore.components.service.repay;

import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayStagePlanInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.DeductBillBO;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.constants.enums.DeductWayEnum;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.enums.repay.DeductWay;
import cn.caijiajia.channelcore.enums.repay.PayType;
import cn.caijiajia.channelcore.req.DeductBill;
import cn.caijiajia.channelcore.req.DeductBillInfo;
import cn.caijiajia.channelcore.req.RepayOrderInfo;
import cn.caijiajia.channelcore.req.RepayStagePlanInfo;
import cn.caijiajia.channelcore.req.RepaySubmitRequest;
import cn.caijiajia.channelcore.vo.UserCardInfoVo;
import org.junit.Before;
import org.junit.Test;
import org.mapstruct.factory.Mappers;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/**
 * RepayApplyBoConvert 转换逻辑单元测试
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
public class RepayApplyBoConvertTest {

    private RepayApplyBoConvert converter;

    @Before
    public void setUp() {
        // 使用MapStruct生成的实现类
        converter = Mappers.getMapper(RepayApplyBoConvert.class);
    }

    /**
     * TC01: 测试普通还款请求转换为RepayApplyBo
     */
    @Test
    public void testReq2RepayApplyBo_ShouldConvertSuccessfully() {
        // Arrange
        RepaySubmitRequest request = createRepaySubmitRequest(false);

        // Act
        RepayApplyBo result = converter.req2RepayApplyBo(request);

        // Assert
        assertNotNull(result);
        assertEquals(request.getBizSerial(), result.getBizSerial());
        assertEquals(request.getUid(), result.getUid());
        assertNotNull(result.getRepayOrderInfoBoList());
        assertEquals(2, result.getRepayOrderInfoBoList().size());
        assertNotNull(result.getDeductBillInfoBo());
        assertNotNull(result.getUserCardInfoBo());
    }

    /**
     * TC02: 测试同步还款请求转换为RepaySyncBo，repaySync应该为Y
     */
    @Test
    public void testReq2RepaySyncBo_ShouldSetRepaySyncToY() {
        // Arrange
        RepaySubmitRequest request = createRepaySubmitRequest(true);

        // Act
        RepayApplyBo result = converter.req2RepaySyncBo(request);

        // Assert
        assertNotNull(result);
        assertEquals(Indicator.Y, result.getRepaySync());
        assertEquals(request.getBizSerial(), result.getBizSerial());
        assertNotNull(result.getDeductBillBOList());
        assertEquals(2, result.getDeductBillBOList().size());
    }

    /**
     * TC03: 测试同步还款请求转换，扣款单列表应正确映射
     */
    @Test
    public void testReq2RepaySyncBo_ShouldMapDeductBillList() {
        // Arrange
        RepaySubmitRequest request = createRepaySubmitRequest(true);

        // Act
        RepayApplyBo result = converter.req2RepaySyncBo(request);

        // Assert
        assertNotNull(result.getDeductBillBOList());
        assertEquals(2, result.getDeductBillBOList().size());

        DeductBillBO firstBill = result.getDeductBillBOList().get(0);
        assertEquals(50000, (int) firstBill.getDeductAmount());

        DeductBillBO secondBill = result.getDeductBillBOList().get(1);
        assertEquals(50000, (int)secondBill.getDeductAmount());
    }

    /**
     * TC04: 测试订单信息转换
     */
    @Test
    public void testReq2RepayOrderInfoBo_ShouldConvertSuccessfully() {
        // Arrange
        RepayOrderInfo orderInfo = new RepayOrderInfo();
        orderInfo.setOrderNo("ORDER001");

        RepayStagePlanInfo stage1 = new RepayStagePlanInfo();
        stage1.setStageNo(1);
        stage1.setAmount(50000);

        RepayStagePlanInfo stage2 = new RepayStagePlanInfo();
        stage2.setStageNo(2);
        stage2.setAmount(50000);

        orderInfo.setRepayStagePlanInfoList(Arrays.asList(stage1, stage2));

        // Act
        RepayOrderInfoBo result = converter.req2RepayOrderInfoBo(orderInfo);

        // Assert
        assertNotNull(result);
        assertEquals("ORDER001", result.getOrderNo());
        assertNotNull(result.getRepayStagePlanInfoBoList());
        assertEquals(2, result.getRepayStagePlanInfoBoList().size());
    }

    /**
     * TC05: 测试分期信息转换
     */
    @Test
    public void testReq2RepayStagePlanInfoBo_ShouldConvertSuccessfully() {
        // Arrange
        RepayStagePlanInfo stageInfo = new RepayStagePlanInfo();
        stageInfo.setStageNo(1);
        stageInfo.setAmount(50000);
        stageInfo.setStagePlanNo("PLAN001");

        // Act
        RepayStagePlanInfoBo result = converter.req2RepayStagePlanInfoBo(stageInfo);

        // Assert
        assertNotNull(result);
        assertEquals(1, (int) result.getStageNo());
        assertEquals(50000, (int) result.getAmount());
        assertEquals("PLAN001", result.getStagePlanNo());
    }

    /**
     * TC06: 测试业务对象转换为响应对象
     */
    @Test
    public void testResp2RepayResultResponse_ShouldConvertSuccessfully() {
        // Arrange
        RepayApplyBo bo = new RepayApplyBo();
        bo.setBizSerial("BIZ_SERIAL_001");

        cn.caijiajia.channelcore.components.domain.repay.RepayResultBo resultBo =
                new cn.caijiajia.channelcore.components.domain.repay.RepayResultBo();
        resultBo.setRepayOrderStatusEnum(cn.caijiajia.channelcore.enums.RepayOrderStatusEnum.REPAY_SUCCESS);
        bo.setRepayResultBo(resultBo);

        // Act
        cn.caijiajia.channelcore.resp.RepayResultResponse result = converter.resp2RepayResultResponse(bo);

        // Assert
        assertNotNull(result);
        assertEquals("REPAY_SUCCESS", result.getRepayStatus());
    }

    /**
     * TC07: 测试db2Stages方法，分期号转JSON字符串
     */
    @Test
    public void testDb2Stages_ShouldConvertToJsonString() {
        // Arrange
        RepayStagePlanInfoBo stage1 = new RepayStagePlanInfoBo();
        stage1.setStageNo(1);

        RepayStagePlanInfoBo stage2 = new RepayStagePlanInfoBo();
        stage2.setStageNo(2);

        RepayStagePlanInfoBo stage3 = new RepayStagePlanInfoBo();
        stage3.setStageNo(3);

        List<RepayStagePlanInfoBo> stageList = Arrays.asList(stage1, stage2, stage3);

        // Act
        String result = converter.db2Stages(stageList);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("1"));
        assertTrue(result.contains("2"));
        assertTrue(result.contains("3"));
        assertTrue(result.startsWith("["));
        assertTrue(result.endsWith("]"));
    }

    /**
     * TC08: 测试空列表转换
     */
    @Test
    public void testReq2RepayApplyBoWithNullLists_ShouldHandleGracefully() {
        // Arrange
        RepaySubmitRequest request = new RepaySubmitRequest();
        request.setBizSerial("BIZ_SERIAL");
        request.setRepayOrderInfoList(null);
        request.setDeductBillList(null);

        // Act
        RepayApplyBo result = converter.req2RepayApplyBo(request);

        // Assert
        assertNotNull(result);
        assertEquals("BIZ_SERIAL", result.getBizSerial());
        // MapStruct默认会将null映射为null
        assertNull(result.getRepayOrderInfoBoList());
    }

    /**
     * TC09: 测试同步还款转换时，各字段正确映射
     */
    @Test
    public void testReq2RepaySyncBo_AllFieldsMappedCorrectly() {
        // Arrange
        RepaySubmitRequest request = createRepaySubmitRequest(true);

        // Act
        RepayApplyBo result = converter.req2RepaySyncBo(request);

        // Assert
        assertEquals(Indicator.Y, result.getRepaySync());
        assertEquals(request.getBizSerial(), result.getBizSerial());
        assertEquals(request.getUid(), result.getUid());
        assertEquals(request.getRepayTotalAmount(), result.getRepayTotalAmount());

        // 验证订单列表映射
        assertNotNull(result.getRepayOrderInfoBoList());
        assertEquals(request.getRepayOrderInfoList().size(), result.getRepayOrderInfoBoList().size());

        // 验证扣款单映射
        assertNotNull(result.getDeductBillInfoBo());

        // 验证用户卡信息映射
        assertNotNull(result.getUserCardInfoBo());

        // 验证扣款单列表映射
        assertNotNull(result.getDeductBillBOList());
        assertEquals(request.getDeductBillList().size(), result.getDeductBillBOList().size());
    }

    // ==================== Helper Methods ====================

    /**
     * 创建还款提交请求
     */
    private RepaySubmitRequest createRepaySubmitRequest(boolean includeDeductBillList) {
        RepaySubmitRequest request = new RepaySubmitRequest();
        request.setBizSerial("BIZ_SERIAL_001");
        request.setUid("USER_001");
        request.setRepayTotalAmount(100000);

        // 订单列表
        RepayOrderInfo order1 = new RepayOrderInfo();
        order1.setOrderNo("ORDER001");

        RepayStagePlanInfo stage1 = new RepayStagePlanInfo();
        stage1.setStageNo(1);
        stage1.setAmount(50000);

        order1.setRepayStagePlanInfoList(Arrays.asList(stage1));

        RepayOrderInfo order2 = new RepayOrderInfo();
        order2.setOrderNo("ORDER002");

        RepayStagePlanInfo stage2 = new RepayStagePlanInfo();
        stage2.setStageNo(1);
        stage2.setAmount(50000);

        order2.setRepayStagePlanInfoList(Arrays.asList(stage2));

        request.setRepayOrderInfoList(Arrays.asList(order1, order2));

        // 扣款单信息（旧版）
        DeductBillInfo deductBillInfo = new DeductBillInfo();
        deductBillInfo.setDeductWayEnum(DeductWayEnum.THIRD_PAY_DEDUCT);
        request.setDeductBillInfo(deductBillInfo);

        // 用户卡信息
        UserCardInfoVo userCardInfo = new UserCardInfoVo();
        userCardInfo.setCardNo("6222021234567890");
        request.setUserCardInfoVo(userCardInfo);

        // 扣款单列表（新版，用于同步还款）
        if (includeDeductBillList) {
            DeductBill bill1 = new DeductBill();
            bill1.setDeductAmount(50000);
            bill1.setPayType(PayType.OVER_PAY);
            bill1.setPayInstrumentNo("6222021234567890");
            bill1.setDeductWayEnum(DeductWay.THIRD_PAY_DEDUCT);

            DeductBill bill2 = new DeductBill();
            bill2.setDeductAmount(50000);
            bill2.setPayType(PayType.OVER_PAY);
            bill2.setPayInstrumentNo("6222021234567891");
            bill2.setDeductWayEnum(DeductWay.THIRD_PAY_DEDUCT);

            request.setDeductBillList(Arrays.asList(bill1, bill2));
        }

        return request;
    }
}