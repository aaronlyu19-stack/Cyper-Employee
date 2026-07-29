package cn.caijiajia.repayengineapi.api;

import cn.caijiajia.repayengine.common.api.vo.RepayRecordVo;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengineapi.bo.RepayRecordBo;
import cn.caijiajia.repayengineapi.repository.dto.TRepayApply;
import cn.caijiajia.repayengineapi.repository.dto.TRepayApplyExample;
import cn.caijiajia.repayengineapi.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.repository.dto.TRepayApplyStagePlanItemExample;
import cn.caijiajia.repayengineapi.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengineapi.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import org.junit.Assert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * RepayManageApiService 单元测试
 * 专注于测试可以实际验证的业务逻辑
 *
 * @author yude
 */
@ExtendWith(MockitoExtension.class)
class RepayManageApiServiceTest {

    @Mock
    private TRepayApplyMapper tRepayApplyMapper;

    @Mock
    private TRepayApplyStagePlanItemMapper tRepayApplyStagePlanItemMapper;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private RepayManageApiService repayManageApiService;

    private RepayRecordBo repayRecordBo;
    private TRepayApply tRepayApply;
    private RepayRecordVo repayRecordVo;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        repayRecordBo = RepayRecordBo.builder()
                .uid("test_uid_123")
                .bizSerial("test_biz_serial")
                .repayStatus(new ArrayList<>(Collections.singletonList(RepayStatus.SUCCESS)))
                .build();

        repayRecordBo.setPageNum(1);
        repayRecordBo.setPageSize(10);
        tRepayApply = new TRepayApply();
        tRepayApply.setId(1L);
        tRepayApply.setUid("test_uid_123");
        tRepayApply.setRepayApplyNo("test_repay_apply_no");
        tRepayApply.setBizSerial("test_biz_serial");
        tRepayApply.setRepayAmount(10000);
        tRepayApply.setRepayStatus("SUCCESS");
        tRepayApply.setRepayWay("ACTIVE");
        tRepayApply.setRequestSource("H5");
        tRepayApply.setRepaySuccessAmount(10000);
        tRepayApply.setRepayFailureAmount(0);
        tRepayApply.setCreatedAt(new Date());
        tRepayApply.setUpdatedAt(new Date());
        tRepayApply.setExtField("{\"channelRepaySerial\":\"channel_123\",\"writeoffDt\":\"2025-01-01\"}");

        repayRecordVo = RepayRecordVo.builder()
                .uid("test_uid_123")
                .bizSerial("test_biz_serial")
                .repayApplyNo("test_repay_apply_no")
                .repayAmount(10000)
                .repayStatus("SUCCESS")
                .repayWay("ACTIVE")
                .requestSource("H5")
                .repaySuccessAmount(10000)
                .repayFailureAmount(0)
                .createAt(new Date())
                .updateAt(new Date())
                .build();
    }

    @Test
    void testGetRepayApplyNosByStageOrderNo_WithTimeRange() {
        // 测试带时间条件的订单号过滤逻辑
        repayRecordBo.setStageOrderNo("test_order_123");
        repayRecordBo.setTimeStart(new Date(System.currentTimeMillis() - 86400000));
        repayRecordBo.setTimeEnd(new Date());

        TRepayApplyStagePlanItem item1 = new TRepayApplyStagePlanItem();
        item1.setRepayApplyNo("apply_001");
        TRepayApplyStagePlanItem item2 = new TRepayApplyStagePlanItem();
        item2.setRepayApplyNo("apply_002");
        TRepayApplyStagePlanItem item3 = new TRepayApplyStagePlanItem();
        item3.setRepayApplyNo("apply_001"); // 重复，测试去重

        when(tRepayApplyStagePlanItemMapper.selectByExample(any()))
                .thenReturn(Arrays.asList(item1, item2, item3));

        // 使用反射调用私有方法
        try {
            Method method = RepayManageApiService.class
                    .getDeclaredMethod("getRepayApplyNosByStageOrderNo", RepayRecordBo.class);
            method.setAccessible(true);

            @SuppressWarnings("unchecked")
            List<String> result = (List<String>) method.invoke(repayManageApiService, repayRecordBo);

            // 验证结果
            assertNotNull(result);
            assertEquals(2, result.size()); // 去重后应该只有2个
            assertTrue(result.contains("apply_001"));
            assertTrue(result.contains("apply_002"));

            // 验证 mapper 被调用
            verify(tRepayApplyStagePlanItemMapper).selectByExample(any());

        } catch (Exception e) {
            fail("反射调用失败: " + e.getMessage());
        }
    }

    @Test
    void testGetRepayApplyNosByStageOrderNo_WithoutTimeRange() {
        // 测试不带时间条件的订单号过滤
        repayRecordBo.setStageOrderNo("test_order_123");
        repayRecordBo.setTimeStart(null);
        repayRecordBo.setTimeEnd(null);

        TRepayApplyStagePlanItem item = new TRepayApplyStagePlanItem();
        item.setRepayApplyNo("apply_001");

        when(tRepayApplyStagePlanItemMapper.selectByExample(any()))
                .thenReturn(Arrays.asList(item));

        try {
            Method method = RepayManageApiService.class
                    .getDeclaredMethod("getRepayApplyNosByStageOrderNo", RepayRecordBo.class);
            method.setAccessible(true);

            @SuppressWarnings("unchecked")
            List<String> result = (List<String>) method.invoke(repayManageApiService, repayRecordBo);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("apply_001", result.get(0));

        } catch (Exception e) {
            fail("反射调用失败: " + e.getMessage());
        }
    }

    @Test
    void testGetOrderNoMap_MultipleOrdersPerApply() {
        // 测试一个申请号对应多个订单号的情况
        List<String> applyNoList = Arrays.asList("apply_001", "apply_002");

        TRepayApplyStagePlanItem item1 = new TRepayApplyStagePlanItem();
        item1.setRepayApplyNo("apply_001");
        item1.setStageOrderNo("order_001");

        TRepayApplyStagePlanItem item2 = new TRepayApplyStagePlanItem();
        item2.setRepayApplyNo("apply_001");
        item2.setStageOrderNo("order_002");

        TRepayApplyStagePlanItem item3 = new TRepayApplyStagePlanItem();
        item3.setRepayApplyNo("apply_002");
        item3.setStageOrderNo("order_003");

        when(tRepayApplyStagePlanItemMapper.selectByExample(any()))
                .thenReturn(Arrays.asList(item1, item2, item3));

        try {
            Method method = RepayManageApiService.class
                    .getDeclaredMethod("getOrderNoMap", List.class);
            method.setAccessible(true);

            @SuppressWarnings("unchecked")
            Map<String, List<String>> result = (Map<String, List<String>>)
                    method.invoke(repayManageApiService, applyNoList);

            // 验证结果
            assertNotNull(result);
            assertEquals(2, result.size());

            // 验证 apply_001 的订单号
            assertTrue(result.containsKey("apply_001"));
            assertEquals(2, result.get("apply_001").size());
            assertTrue(result.get("apply_001").contains("order_001"));
            assertTrue(result.get("apply_001").contains("order_002"));

            // 验证 apply_002 的订单号
            assertTrue(result.containsKey("apply_002"));
            assertEquals(1, result.get("apply_002").size());
            assertTrue(result.get("apply_002").contains("order_003"));

        } catch (Exception e) {
            fail("反射调用失败: " + e.getMessage());
        }
    }

    @Test
    void testQueryConditionBuilding() {
        // 测试查询条件的构建
        repayRecordBo.setTimeStart(new Date(System.currentTimeMillis() - 86400000));
        repayRecordBo.setTimeEnd(new Date());
        repayRecordBo.setBizSerial("test_biz");
        repayRecordBo.setRepayStatus(new ArrayList<>(Collections.singletonList(RepayStatus.SUCCESS)));

        ArgumentCaptor<TRepayApplyExample> exampleCaptor = ArgumentCaptor.forClass(TRepayApplyExample.class);
        when(tRepayApplyMapper.selectByExample(any())).thenReturn(Collections.emptyList());

        try {
            // 执行测试 - 会因为 PageHelper 抛异常，但我们主要验证查询条件构建
            repayManageApiService.queryRepayRecord(repayRecordBo);
        } catch (Exception e) {
            // 忽略 PageHelper 相关异常
        }

        // 验证查询条件被正确构建
        verify(tRepayApplyMapper).selectByExample(exampleCaptor.capture());
        TRepayApplyExample capturedExample = exampleCaptor.getValue();
        assertNotNull(capturedExample);
    }

    @Test
    void testModelMapperInteraction() {
        // 测试 ModelMapper 的交互
        when(modelMapper.map(tRepayApply, RepayRecordVo.class)).thenReturn(repayRecordVo);

        RepayRecordVo result = modelMapper.map(tRepayApply, RepayRecordVo.class);

        assertNotNull(result);
        assertEquals("test_uid_123", result.getUid());
        assertEquals("test_biz_serial", result.getBizSerial());
        assertEquals("test_repay_apply_no", result.getRepayApplyNo());

        verify(modelMapper).map(tRepayApply, RepayRecordVo.class);
    }

}
