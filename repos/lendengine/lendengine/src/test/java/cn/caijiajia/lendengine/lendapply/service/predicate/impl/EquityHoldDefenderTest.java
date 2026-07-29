package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.domain.TExtension;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import cn.caijiajia.vipship.common.constant.VipProductClassEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/**
 * EquityHoldDefender 单元测试类
 *
 * @author AI Assistant
 * @date 2025/12/15
 */
public class EquityHoldDefenderTest extends BaseMockTest {

    @InjectMocks
    private EquityHoldDefender equityHoldDefender;

    @Mock
    private ILendApplyService lendApplyService;

    @Mock
    private IExtendService extendService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试 API来源不拦截权益hold订单
     */
    @Test
    void testVerify_ApiSource_ShouldPass() {
        // Given
        SimpleLendApplyPredicateInput input = new SimpleLendApplyPredicateInput();
        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();
        commonInput.setLendSource("API_SOURCE");
        input.setCommonInput(commonInput);

        // Mock静态方法
        try (MockedStatic<LendSourceService> mockedStatic = mockStatic(LendSourceService.class)) {
            mockedStatic.when(() -> LendSourceService.isApi("API_SOURCE")).thenReturn(true);

            // When
            SimpleLendApplyPredicateOutput output = equityHoldDefender.verify(input);

            // Then
            assertNotNull(output);
            verify(lendApplyService, never()).queryLendApply(anyString(), anyString(), any(), any(), any());
        }
    }

    /**
     * 测试 没有权益hold单时通过校验
     */
    @Test
    void testVerify_NoEquityHoldOrders_ShouldPass() {
        // Given
        SimpleLendApplyPredicateInput input = new SimpleLendApplyPredicateInput();
        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();
        commonInput.setLendSource("NORMAL_SOURCE");
        commonInput.setUid("testUid");
        input.setCommonInput(commonInput);

        // Mock
        try (MockedStatic<LendSourceService> mockedStatic = mockStatic(LendSourceService.class)) {
            mockedStatic.when(() -> LendSourceService.isApi("NORMAL_SOURCE")).thenReturn(false);
            when(lendApplyService.queryLendApply("testUid", LendApplyStatus.equityHold.name(), null, null, null))
                    .thenReturn(Collections.emptyList());

            // When
            SimpleLendApplyPredicateOutput output = equityHoldDefender.verify(input);

            // Then
            assertNotNull(output);
            verify(lendApplyService).queryLendApply("testUid", LendApplyStatus.equityHold.name(), null, null, null);
            verify(extendService, never()).getTextension(anyList());
        }
    }

    /**
     * 测试 存在费用包权益的hold单时抛出异常
     */
    @Test
    void testVerify_HasFeePackageEquity_ShouldThrowException() {
        // Given
        SimpleLendApplyPredicateInput input = new SimpleLendApplyPredicateInput();
        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();
        commonInput.setLendSource("NORMAL_SOURCE");
        commonInput.setUid("testUid");
        input.setCommonInput(commonInput);

        TLendApply tLendApply = new TLendApply();
        tLendApply.setExtNo("extNo1");
        List<TLendApply> tLendApplies = Arrays.asList(tLendApply);

        TExtension extension = new TExtension();
        extension.setExtNo("extNo1");
        extension.setContent("{\"" + LendExtFieldEnum.EXPOSE_EQUITY_PRODUCT_CLASS.getKey() + "\":\"" + VipProductClassEnum.FEE_PACKAGE.name() + "\"}");
        List<TExtension> extensions = Arrays.asList(extension);

        // Mock
        try (MockedStatic<LendSourceService> mockedStatic = mockStatic(LendSourceService.class);
             MockedStatic<MonitorV2ExceptionUtils> exceptionMockedStatic = mockStatic(MonitorV2ExceptionUtils.class)) {

            mockedStatic.when(() -> LendSourceService.isApi("NORMAL_SOURCE")).thenReturn(false);
            when(lendApplyService.queryLendApply("testUid", LendApplyStatus.equityHold.name(), null, null, null))
                    .thenReturn(tLendApplies);
            when(extendService.getTextension(anyList())).thenReturn(extensions);

            // When & Then
            equityHoldDefender.verify(input);

            // 验证抛出异常的方法被调用
            exceptionMockedStatic.verify(() ->
                    MonitorV2ExceptionUtils.throwException(ErrorRspCode.EQUITY_HOLD_HAVE_ERROR)
            );
        }
    }

    /**
     * 测试 存在非费用包权益的hold单时通过校验
     */
    @Test
    void testVerify_HasNonFeePackageEquity_ShouldPass() {
        // Given
        SimpleLendApplyPredicateInput input = new SimpleLendApplyPredicateInput();
        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();
        commonInput.setLendSource("NORMAL_SOURCE");
        commonInput.setUid("testUid");
        input.setCommonInput(commonInput);

        TLendApply tLendApply = new TLendApply();
        tLendApply.setExtNo("extNo1");
        List<TLendApply> tLendApplies = Arrays.asList(tLendApply);

        TExtension extension = new TExtension();
        extension.setExtNo("extNo1");
        // 使用非FEEPACKAGE类型的权益
        extension.setContent("{\"" + LendExtFieldEnum.EXPOSE_EQUITY_PRODUCT_CLASS.getKey() + "\":\"COUPON\"}");
        List<TExtension> extensions = Arrays.asList(extension);

        // Mock
        try (MockedStatic<LendSourceService> mockedStatic = mockStatic(LendSourceService.class)) {
            mockedStatic.when(() -> LendSourceService.isApi("NORMAL_SOURCE")).thenReturn(false);
            when(lendApplyService.queryLendApply("testUid", LendApplyStatus.equityHold.name(), null, null, null))
                    .thenReturn(tLendApplies);
            when(extendService.getTextension(anyList())).thenReturn(extensions);

            // When
            SimpleLendApplyPredicateOutput output = equityHoldDefender.verify(input);

            // Then
            assertNotNull(output);
            verify(lendApplyService).queryLendApply("testUid", LendApplyStatus.equityHold.name(), null, null, null);
            verify(extendService).getTextension(anyList());
        }
    }

    /**
     * 测试 扩展信息为空JSON时通过校验
     */
    @Test
    void testVerify_NullExtensionJson_ShouldPass() {
        // Given
        SimpleLendApplyPredicateInput input = new SimpleLendApplyPredicateInput();
        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();
        commonInput.setLendSource("NORMAL_SOURCE");
        commonInput.setUid("testUid");
        input.setCommonInput(commonInput);

        TLendApply tLendApply = new TLendApply();
        tLendApply.setExtNo("extNo1");
        List<TLendApply> tLendApplies = Arrays.asList(tLendApply);

        TExtension extension = new TExtension();
        extension.setExtNo("extNo1");
        extension.setContent(null); // 空内容
        List<TExtension> extensions = Arrays.asList(extension);

        // Mock
        try (MockedStatic<LendSourceService> mockedStatic = mockStatic(LendSourceService.class)) {
            mockedStatic.when(() -> LendSourceService.isApi("NORMAL_SOURCE")).thenReturn(false);
            when(lendApplyService.queryLendApply("testUid", LendApplyStatus.equityHold.name(), null, null, null))
                    .thenReturn(tLendApplies);
            when(extendService.getTextension(anyList())).thenReturn(extensions);

            // When
            SimpleLendApplyPredicateOutput output = equityHoldDefender.verify(input);

            // Then
            assertNotNull(output);
        }
    }

    /**
     * 测试 多个hold单只要有一个是费用包权益就抛出异常
     */
    @Test
    void testVerify_MultipleOrders_OneFeePackage_ShouldThrowException() {
        // Given
        SimpleLendApplyPredicateInput input = new SimpleLendApplyPredicateInput();
        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();
        commonInput.setLendSource("NORMAL_SOURCE");
        commonInput.setUid("testUid");
        input.setCommonInput(commonInput);

        TLendApply tLendApply1 = new TLendApply();
        tLendApply1.setExtNo("extNo1");
        TLendApply tLendApply2 = new TLendApply();
        tLendApply2.setExtNo("extNo2");
        List<TLendApply> tLendApplies = Arrays.asList(tLendApply1, tLendApply2);

        TExtension extension1 = new TExtension();
        extension1.setExtNo("extNo1");
        extension1.setContent("{\"" + LendExtFieldEnum.EXPOSE_EQUITY_PRODUCT_CLASS.getKey() + "\":\"COUPON\"}");

        TExtension extension2 = new TExtension();
        extension2.setExtNo("extNo2");
        extension2.setContent("{\"" + LendExtFieldEnum.EXPOSE_EQUITY_PRODUCT_CLASS.getKey() + "\":\"" + VipProductClassEnum.FEE_PACKAGE.name() + "\"}");

        List<TExtension> extensions = Arrays.asList(extension1, extension2);

        // Mock
        try (MockedStatic<LendSourceService> mockedStatic = mockStatic(LendSourceService.class);
             MockedStatic<MonitorV2ExceptionUtils> exceptionMockedStatic = mockStatic(MonitorV2ExceptionUtils.class)) {

            mockedStatic.when(() -> LendSourceService.isApi("NORMAL_SOURCE")).thenReturn(false);
            when(lendApplyService.queryLendApply("testUid", LendApplyStatus.equityHold.name(), null, null, null))
                    .thenReturn(tLendApplies);
            when(extendService.getTextension(anyList())).thenReturn(extensions);

            // When
            equityHoldDefender.verify(input);

            // Then - 验证抛出异常的方法被调用
            exceptionMockedStatic.verify(() ->
                    MonitorV2ExceptionUtils.throwException(ErrorRspCode.EQUITY_HOLD_HAVE_ERROR)
            );
        }
    }
}
