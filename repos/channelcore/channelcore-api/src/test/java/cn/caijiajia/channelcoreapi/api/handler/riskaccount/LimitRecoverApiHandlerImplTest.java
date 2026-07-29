package cn.caijiajia.channelcoreapi.api.handler.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.LimitRecoverReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.LimitRecoverResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.LimitChangeType;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.riskaccount.LimitRecoverBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.util.RespUtil;

import com.google.common.collect.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * LimitRecoverApiHandlerImpl 的单元测试类
 */
@ExtendWith(MockitoExtension.class)
public class LimitRecoverApiHandlerImplTest {

    @InjectMocks
    private GuaranteeLimitRecoverApiHandlerImpl limitRecoverApiHandler;

    @Mock
    private RiskAccountOperationService riskAccountOperationService;

    // 测试数据
    private LimitRecoverReq limitRecoverReq;
    private List<LimitRecoverReq.LimitRecoverDetail> detailList;
    private LimitRecoverBO successBO;
    private LimitRecoverBO failureBO;

    @BeforeEach
    public void setUp() {
        // 初始化测试数据
        limitRecoverReq = new LimitRecoverReq();
        limitRecoverReq.setBizSerial("bizSerial123");
        limitRecoverReq.setChannel("channel123");
        limitRecoverReq.setMethod("method123");
        limitRecoverReq.setTransType("REPAY");

        detailList = new ArrayList<>();
        LimitRecoverReq.LimitRecoverDetail detail1 = new LimitRecoverReq.LimitRecoverDetail();
        detail1.setAmount(1000);
        detail1.setTransSerial("transSerial1");
        detailList.add(detail1);

        LimitRecoverReq.LimitRecoverDetail detail2 = new LimitRecoverReq.LimitRecoverDetail();
        detail2.setAmount(2000);
        detail2.setTransSerial("transSerial2");
        detailList.add(detail2);

        limitRecoverReq.setLimitRecoverDetailList(detailList);

        // 初始化成功的BO对象
        successBO = new LimitRecoverBO();
        successBO.setCode(ResponseEnum.SUCCESS);

        // 初始化失败的BO对象
        failureBO = new LimitRecoverBO();
        failureBO.setCode(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED);
        failureBO.setMsg("账户额度恢复失败");
    }

    /**
     * 测试用例1：所有额度恢复操作都成功
     * 预期结果：返回成功响应
     */
    @Test
    public void testHandle_AllRecoverSuccess_ReturnSuccessResp() {
        // 准备具体的mock数据
        LimitRecoverBO mockBO = new LimitRecoverBO();
        mockBO.setCode(ResponseEnum.SUCCESS);

        // Mock riskAccountOperationService.limitRecover 方法
        when(riskAccountOperationService.limitRecover(any(LimitRecoverBO.class))).thenReturn(mockBO);

        // 调用被测方法
        LimitRecoverResp resp = limitRecoverApiHandler.handle(limitRecoverReq);

        // 验证结果
        assertNotNull(resp);
        assertEquals(Integer.valueOf(200), resp.getCode());
        assertEquals("成功", resp.getMsg());

        // 验证方法调用次数
        verify(riskAccountOperationService, times(detailList.size())).limitRecover(any(LimitRecoverBO.class));
    }


    /**
     * 测试用例2：存在额度恢复操作失败
     * 预期结果：返回第一个失败的响应结果
     */
    /**
     * 测试用例2：存在额度恢复操作失败
     * 预期结果：返回第一个失败的响应结果
     */
    @Test
    public void testHandle_ExistRecoverFailure_ReturnFirstFailureResp() {
        // 准备具体的mock数据
        LimitRecoverBO successBO = new LimitRecoverBO();
        successBO.setCode(ResponseEnum.SUCCESS);

        LimitRecoverBO failureBO = new LimitRecoverBO();
        failureBO.setEventType(LimitChangeType.REPAY);
        failureBO.setCode(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED);
        failureBO.setMsg("账户额度恢复失败");

        // Mock riskAccountOperationService.limitRecover 方法，让第一个成功，第二个失败
        when(riskAccountOperationService.limitRecover(any(LimitRecoverBO.class)))
                .thenReturn(successBO)  // 第一次调用返回成功
                .thenReturn(failureBO); // 第二次调用返回失败

        // 调用被测方法
        LimitRecoverResp resp = limitRecoverApiHandler.handle(limitRecoverReq);

        // 验证结果
        assertNotNull(resp);
        assertEquals(failureBO.getCode().getCode(), resp.getCode());
        assertEquals(failureBO.getMsg(), resp.getMsg());

        // 验证方法调用次数
        verify(riskAccountOperationService, times(detailList.size())).limitRecover(any(LimitRecoverBO.class));
    }


    /**
     * 测试用例3：空明细列表
     * 预期结果：返回成功响应
     */
    @Test
    public void testHandle_EmptyDetailList_ReturnSuccessResp() {
        try (MockedStatic<RiskAccountMapping> mockedMapping = Mockito.mockStatic(RiskAccountMapping.class);
             MockedStatic<RespUtil> mockedRespUtil = Mockito.mockStatic(RespUtil.class)) {

            // 设置空明细列表
            limitRecoverReq.setLimitRecoverDetailList(Lists.newArrayList(new LimitRecoverReq.LimitRecoverDetail()));

            // Mock RespUtil.createSuccessResp 方法
            LimitRecoverResp expectedResp = new LimitRecoverResp();
            expectedResp.setCode(200);
            expectedResp.setMsg("成功");
            mockedRespUtil.when(() -> RespUtil.createSuccessResp(any(LimitRecoverResp.class))).thenReturn(expectedResp);

            // 调用被测方法
            LimitRecoverResp resp = limitRecoverApiHandler.handle(limitRecoverReq);

            // 验证结果
            assertNotNull(resp);
            assertEquals(Integer.valueOf(200), resp.getCode());
            assertEquals("成功", resp.getMsg());

            // 验证方法没有被调用
            verify(riskAccountOperationService, never()).limitRecover(any(LimitRecoverBO.class));
        }
    }
}
