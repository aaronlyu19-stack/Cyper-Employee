package cn.caijiajia.channelcore.difference.yqg.service.repay;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * YqgRepayTrialConvertServiceImpl 单元测试类
 * 测试方法：convertorToRequest
 *
 * @author sampan
 * @date 2025-10-30
 */
public class YqgRepayTrialConvertServiceImplTest {

    @InjectMocks
    private YqgRepayTrialConvertServiceImpl yqgRepayTrialConvertService;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private ICardBasicService cardBasicService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 初始化HttpReqContextLocal
        HttpReqContextLocal.creation();
    }

    /**
     * 测试用例 TC001: 正常流程 - 订单存在且绑卡信息存在
     */
    @Test
    public void testConvertorToRequest_WhenOrderAndCardExist_ThenReturnSuccess() {
        // Given
        RepayTrialRequest repayTrialRequest = createMockRepayTrialRequest();
        LendOrder lendOrder = createMockLendOrder();
        BindCard bindCard = createMockBindCard();

        when(lendBasicService.queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.YQG_ROUTENAME))
                .thenReturn(lendOrder);
        when(cardBasicService.queryByCuidAndChannelAndAssetBankAndSignStatus(
                repayTrialRequest.getUserId(),
                lendOrder.getChannel(),
                "PAYMENT",
                CardSignStatusEnum.Y.name()))
                .thenReturn(bindCard);

        // When
        Request result = yqgRepayTrialConvertService.convertorToRequest(null, repayTrialRequest);

        // Then
        assertNotNull(result);
        assertTrue(result instanceof RepayTrialRequest);
        RepayTrialRequest resultRequest = (RepayTrialRequest) result;

        // 验证repayTrialRequest的字段被正确设置
        assertEquals(lendOrder.getCuid(), resultRequest.getUserId());
        assertEquals(lendOrder.getBankCardNo(), resultRequest.getBankCardNo());

        // 验证HttpReqContextLocal中存储了bindCard
        Object storedBindCard = HttpReqContextLocal.getArgs().get("assetBindCard");
        assertNotNull(storedBindCard);
        assertEquals(bindCard, storedBindCard);

        // 验证方法调用
        verify(lendBasicService, times(1)).queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.YQG_ROUTENAME);
        verify(cardBasicService, times(1)).queryByCuidAndChannelAndAssetBankAndSignStatus("USER-001",
                "YQG",
                "PAYMENT",
                "Y");
    }

    /**
     * 测试用例 TC002: 订单不存在 - 应该抛出 ORDER_NOT_EXIST 异常
     */
    @Test
    public void testConvertorToRequest_WhenOrderNotExist_ThenThrowOrderNotExistException() {
        // Given
        RepayTrialRequest repayTrialRequest = createMockRepayTrialRequest();

        when(lendBasicService.queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.YQG_ROUTENAME))
                .thenReturn(null);

        // When & Then
        try {
            yqgRepayTrialConvertService.convertorToRequest(null, repayTrialRequest);
            fail("应该抛出 ServiceException");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(), e.getErrorCode());
            assertEquals(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg(), e.getMessage());
        }

        // 验证方法调用
        verify(lendBasicService, times(1)).queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.YQG_ROUTENAME);
        verify(cardBasicService, never()).queryByCuidAndChannelAndAssetBankAndSignStatus(anyString(), anyString(), anyString(), anyString());
    }

    /**
     * 测试用例 TC003: 绑卡信息不存在 - 应该抛出 CARD_NOT_BIND 异常
     */
    @Test
    public void testConvertorToRequest_WhenCardNotBind_ThenThrowCardNotBindException() {
        // Given
        RepayTrialRequest repayTrialRequest = createMockRepayTrialRequest();
        LendOrder lendOrder = createMockLendOrder();

        when(lendBasicService.queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.YQG_ROUTENAME))
                .thenReturn(lendOrder);
        when(cardBasicService.queryByCuidAndChannelAndAssetBankAndSignStatus(
                repayTrialRequest.getUserId(),
                lendOrder.getChannel(),
                "PAYMENT",
                CardSignStatusEnum.Y.name()))
                .thenReturn(null);

        // When & Then
        try {
            yqgRepayTrialConvertService.convertorToRequest(null, repayTrialRequest);
            fail("应该抛出 ServiceException");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), e.getErrorCode());
            assertEquals(ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg(), e.getMessage());
        }

        // 验证方法调用
        verify(lendBasicService, times(1)).queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.YQG_ROUTENAME);
        verify(cardBasicService, times(1)).queryByCuidAndChannelAndAssetBankAndSignStatus(
                repayTrialRequest.getUserId(),
                lendOrder.getChannel(),
                "PAYMENT",
                CardSignStatusEnum.Y.name());
    }

    /**
     * 测试用例 TC004: 验证使用正确的渠道常量查询订单
     */
    @Test
    public void testConvertorToRequest_VerifyCorrectChannelConstantUsed() {
        // Given
        RepayTrialRequest repayTrialRequest = createMockRepayTrialRequest();
        LendOrder lendOrder = createMockLendOrder();
        BindCard bindCard = createMockBindCard();

        when(lendBasicService.queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.YQG_ROUTENAME))
                .thenReturn(lendOrder);
        when(cardBasicService.queryByCuidAndChannelAndAssetBankAndSignStatus(
                repayTrialRequest.getUserId(),
                lendOrder.getChannel(),
                "PAYMENT",
                CardSignStatusEnum.Y.name()))
                .thenReturn(bindCard);

        // When
        yqgRepayTrialConvertService.convertorToRequest(null, repayTrialRequest);

        // Then - 验证使用了正确的渠道常量
        verify(lendBasicService).queryBySerialAndChannel(
                repayTrialRequest.getThirdOrderNo(),
                SystemConstant.YQG_ROUTENAME);
    }

    /**
     * 测试用例 TC005: 验证使用正确的资产银行类型和签约状态查询绑卡
     */
    @Test
    public void testConvertorToRequest_VerifyCorrectAssetBankAndSignStatusUsed() {
        // Given
        RepayTrialRequest repayTrialRequest = createMockRepayTrialRequest();
        LendOrder lendOrder = createMockLendOrder();
        BindCard bindCard = createMockBindCard();

        when(lendBasicService.queryBySerialAndChannel(repayTrialRequest.getThirdOrderNo(), SystemConstant.YQG_ROUTENAME))
                .thenReturn(lendOrder);
        when(cardBasicService.queryByCuidAndChannelAndAssetBankAndSignStatus(
                repayTrialRequest.getUserId(),
                lendOrder.getChannel(),
                "PAYMENT",
                CardSignStatusEnum.Y.name()))
                .thenReturn(bindCard);

        // When
        yqgRepayTrialConvertService.convertorToRequest(null, repayTrialRequest);

        // Then - 验证使用了正确的参数
        verify(cardBasicService).queryByCuidAndChannelAndAssetBankAndSignStatus(
                "USER-001",
                "YQG",
                "PAYMENT",
                "Y");
    }

    /**
     * 测试用例 TC006: 验证userId和bankCardNo从lendOrder正确赋值
     */
    @Test
    public void testConvertorToRequest_VerifyFieldsSetFromLendOrder() {
        // Given
        RepayTrialRequest repayTrialRequest = createMockRepayTrialRequest();
        LendOrder lendOrder = createMockLendOrder();
        lendOrder.setCuid("CUID-12345");
        lendOrder.setBankCardNo("6222021234567890123");
        BindCard bindCard = createMockBindCard();

        when(lendBasicService.queryBySerialAndChannel(anyString(), anyString()))
                .thenReturn(lendOrder);
        when(cardBasicService.queryByCuidAndChannelAndAssetBankAndSignStatus(
                anyString(), anyString(), anyString(), anyString()))
                .thenReturn(bindCard);

        // When
        Request result = yqgRepayTrialConvertService.convertorToRequest(null, repayTrialRequest);

        // Then
        RepayTrialRequest resultRequest = (RepayTrialRequest) result;
        assertEquals("CUID-12345", resultRequest.getUserId());
        assertEquals("6222021234567890123", resultRequest.getBankCardNo());
    }

    /**
     * 测试用例 TC007: 验证绑卡信息存储到HttpReqContextLocal的键值
     */
    @Test
    public void testConvertorToRequest_VerifyBindCardStoredInContext() {
        // Given
        RepayTrialRequest repayTrialRequest = createMockRepayTrialRequest();
        LendOrder lendOrder = createMockLendOrder();
        BindCard bindCard = createMockBindCard();
        bindCard.setBankName("中国银行");
        bindCard.setBankCardNo("6222021234567890123");

        when(lendBasicService.queryBySerialAndChannel(anyString(), anyString()))
                .thenReturn(lendOrder);
        when(cardBasicService.queryByCuidAndChannelAndAssetBankAndSignStatus(
                anyString(), anyString(), anyString(), anyString()))
                .thenReturn(bindCard);

        // When
        yqgRepayTrialConvertService.convertorToRequest(null, repayTrialRequest);

        // Then - 验证存储的绑卡信息
        BindCard storedBindCard = (BindCard) HttpReqContextLocal.getArgs().get("assetBindCard");
        assertNotNull(storedBindCard);
        assertEquals("中国银行", storedBindCard.getBankName());
        assertEquals("6222021234567890123", storedBindCard.getBankCardNo());
    }

    /**
     * 测试用例 TC008: 测试返回对象与输入对象为同一实例
     */
    @Test
    public void testConvertorToRequest_ReturnsSameInstance() {
        // Given
        RepayTrialRequest repayTrialRequest = createMockRepayTrialRequest();
        LendOrder lendOrder = createMockLendOrder();
        BindCard bindCard = createMockBindCard();

        when(lendBasicService.queryBySerialAndChannel(anyString(), anyString()))
                .thenReturn(lendOrder);
        when(cardBasicService.queryByCuidAndChannelAndAssetBankAndSignStatus(
                anyString(), anyString(), anyString(), anyString()))
                .thenReturn(bindCard);

        // When
        Request result = yqgRepayTrialConvertService.convertorToRequest(null, repayTrialRequest);

        // Then - 验证返回的是同一个实例
        assertSame(repayTrialRequest, result);
    }

    /**
     * 辅助方法：创建 Mock 的 RepayTrialRequest
     */
    private RepayTrialRequest createMockRepayTrialRequest() {
        RepayTrialRequest request = new RepayTrialRequest();
        request.setThirdOrderNo("ORDER-20251030001");
        request.setUserId("USER-001");
        return request;
    }

    /**
     * 辅助方法：创建 Mock 的 LendOrder
     */
    private LendOrder createMockLendOrder() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setCuid("CUID-001");
        lendOrder.setChannel("YQG");
        lendOrder.setBankCardNo("6222021234567890");
        return lendOrder;
    }

    /**
     * 辅助方法：创建 Mock 的 BindCard
     */
    private BindCard createMockBindCard() {
        BindCard bindCard = new BindCard();
        bindCard.setBankName("中国建设银行");
        bindCard.setBankCardNo("6222021234567890");
        bindCard.setSignStatus("Y");
        return bindCard;
    }
}