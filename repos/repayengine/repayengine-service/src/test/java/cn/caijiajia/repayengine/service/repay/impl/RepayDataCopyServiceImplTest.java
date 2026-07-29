package cn.caijiajia.repayengine.service.repay.impl;

import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyExample;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItemExample;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengine.repository.master.dto.TRepayApplyStagePlanItemMaster;
import cn.caijiajia.repayengine.repository.master.dto.TRepayApplyStagePlanItemMasterExample;
import cn.caijiajia.repayengine.repository.master.mapper.TRepayApplyStagePlanItemMasterMapper;
import cn.caijiajia.repayengine.service.util.RepayStructMapping;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * RepayDataCopyServiceImpl单元测试
 *
 * @author: wuqingwu
 * @create: 2025/12/12
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayDataCopyServiceImplTest {

    @InjectMocks
    private RepayDataCopyServiceImpl repayDataCopyService;

    @Mock
    private TRepayApplyMapper repayApplyMapper;

    @Mock
    private TRepayApplyStagePlanItemMasterMapper repayApplyStagePlanItemMasterMapper;

    @Mock
    private TRepayApplyStagePlanItemMapper repayApplyStagePlanItemMapper;

    /**
     * 测试还款申请已存在的场景
     * 预期：不执行插入操作，直接返回
     */
    @Test
    public void testDealRepayApply_WhenRepayApplyExists() {
        // 准备测试数据
        String repayApplyNo = "REPAY_20251212_001";
        TRepayApply repayApply = buildTRepayApply(repayApplyNo);

        // Mock还款申请已存在
        when(repayApplyMapper.selectByExample(any(TRepayApplyExample.class)))
                .thenReturn(Lists.newArrayList(repayApply));

        // 执行测试
        repayDataCopyService.dealRepayApply(repayApply);

        // 验证：不应该执行插入操作
        verify(repayApplyMapper, times(1)).selectByExample(any(TRepayApplyExample.class));
        verify(repayApplyMapper, never()).insertSelective(any(TRepayApply.class));
        verify(repayApplyStagePlanItemMapper, never()).selectByExample(any(TRepayApplyStagePlanItemExample.class));
    }

    /**
     * 测试还款申请不存在且分期计划明细已存在的场景
     * 预期：插入还款申请，但不复制分期计划明细
     */
    @Test
    public void testDealRepayApply_WhenRepayApplyNotExistsAndStagePlanExists() {
        // 准备测试数据
        String repayApplyNo = "REPAY_20251212_002";
        TRepayApply repayApply = buildTRepayApply(repayApplyNo);

        // Mock还款申请不存在
        when(repayApplyMapper.selectByExample(any(TRepayApplyExample.class)))
                .thenReturn(Lists.newArrayList());

        // Mock分期计划明细已存在
        TRepayApplyStagePlanItem stagePlanItem = buildStagePlanItem(repayApplyNo, 1);
        when(repayApplyStagePlanItemMapper.selectByExample(any(TRepayApplyStagePlanItemExample.class)))
                .thenReturn(Lists.newArrayList(stagePlanItem));

        // 执行测试
        repayDataCopyService.dealRepayApply(repayApply);

        // 验证：应该插入还款申请，但不复制分期计划明细
        verify(repayApplyMapper, times(1)).selectByExample(any(TRepayApplyExample.class));
        verify(repayApplyMapper, times(1)).insertSelective(repayApply);
        verify(repayApplyStagePlanItemMapper, times(1)).selectByExample(any(TRepayApplyStagePlanItemExample.class));
        verify(repayApplyStagePlanItemMasterMapper, never()).selectByExample(any(TRepayApplyStagePlanItemMasterExample.class));
        verify(repayApplyStagePlanItemMapper, never()).insertBatch(any());
    }

    /**
     * 测试还款申请不存在且分期计划明细不存在，主库也没有数据的场景
     * 预期：插入还款申请，但不复制分期计划明细
     */
    @Test
    public void testDealRepayApply_WhenRepayApplyNotExistsAndStagePlanNotExistsInMaster() {
        // 准备测试数据
        String repayApplyNo = "REPAY_20251212_003";
        TRepayApply repayApply = buildTRepayApply(repayApplyNo);

        // Mock还款申请不存在
        when(repayApplyMapper.selectByExample(any(TRepayApplyExample.class)))
                .thenReturn(Lists.newArrayList());

        // Mock当前库分期计划明细不存在
        when(repayApplyStagePlanItemMapper.selectByExample(any(TRepayApplyStagePlanItemExample.class)))
                .thenReturn(Lists.newArrayList());

        // Mock主库分期计划明细也不存在
        when(repayApplyStagePlanItemMasterMapper.selectByExample(any(TRepayApplyStagePlanItemMasterExample.class)))
                .thenReturn(Lists.newArrayList());

        // 执行测试
        repayDataCopyService.dealRepayApply(repayApply);

        // 验证：应该插入还款申请，但不复制分期计划明细
        verify(repayApplyMapper, times(1)).selectByExample(any(TRepayApplyExample.class));
        verify(repayApplyMapper, times(1)).insertSelective(repayApply);
        verify(repayApplyStagePlanItemMapper, times(1)).selectByExample(any(TRepayApplyStagePlanItemExample.class));
        verify(repayApplyStagePlanItemMasterMapper, times(1)).selectByExample(any(TRepayApplyStagePlanItemMasterExample.class));
        verify(repayApplyStagePlanItemMapper, never()).insertBatch(any());
    }

    /**
     * 测试还款申请不存在且需要从主库复制分期计划明细的场景
     * 预期：插入还款申请，并从主库复制分期计划明细
     */
    @Test
    public void testDealRepayApply_WhenRepayApplyNotExistsAndCopyStagePlanFromMaster() {
        // 准备测试数据
        String repayApplyNo = "REPAY_20251212_004";
        TRepayApply repayApply = buildTRepayApply(repayApplyNo);

        // Mock还款申请不存在
        when(repayApplyMapper.selectByExample(any(TRepayApplyExample.class)))
                .thenReturn(Lists.newArrayList());

        // Mock当前库分期计划明细不存在
        when(repayApplyStagePlanItemMapper.selectByExample(any(TRepayApplyStagePlanItemExample.class)))
                .thenReturn(Lists.newArrayList());

        // Mock主库有分期计划明细
        TRepayApplyStagePlanItemMaster masterItem1 = buildStagePlanItemMaster(repayApplyNo, 1);
        TRepayApplyStagePlanItemMaster masterItem2 = buildStagePlanItemMaster(repayApplyNo, 2);
        List<TRepayApplyStagePlanItemMaster> masterItems = Lists.newArrayList(masterItem1, masterItem2);
        when(repayApplyStagePlanItemMasterMapper.selectByExample(any(TRepayApplyStagePlanItemMasterExample.class)))
                .thenReturn(masterItems);

        // Mock转换后的数据
        TRepayApplyStagePlanItem item1 = buildStagePlanItem(repayApplyNo, 1);
        TRepayApplyStagePlanItem item2 = buildStagePlanItem(repayApplyNo, 2);
        List<TRepayApplyStagePlanItem> convertedItems = Lists.newArrayList(item1, item2);

        // 使用MockedStatic来mock静态方法
        try (MockedStatic<RepayStructMapping> mockedStatic = Mockito.mockStatic(RepayStructMapping.class)) {
            RepayStructMapping mockInstance = mock(RepayStructMapping.class);
            mockedStatic.when(() -> RepayStructMapping.INSTANCE.convertStagePlanItems(any())).thenReturn(mockInstance);
            when(mockInstance.convertStagePlanItems(masterItems)).thenReturn(convertedItems);

            // 执行测试
            repayDataCopyService.dealRepayApply(repayApply);

            // 验证：应该插入还款申请，并复制分期计划明细
            verify(repayApplyMapper, times(1)).selectByExample(any(TRepayApplyExample.class));
            verify(repayApplyMapper, times(1)).insertSelective(repayApply);
            verify(repayApplyStagePlanItemMapper, times(1)).selectByExample(any(TRepayApplyStagePlanItemExample.class));
            verify(repayApplyStagePlanItemMasterMapper, times(1)).selectByExample(any(TRepayApplyStagePlanItemMasterExample.class));

            // 验证批量插入的数据
            ArgumentCaptor<List<TRepayApplyStagePlanItem>> captor = ArgumentCaptor.forClass(List.class);
            verify(repayApplyStagePlanItemMapper, times(1)).insertBatch(captor.capture());
            List<TRepayApplyStagePlanItem> insertedItems = captor.getValue();
            assertEquals(2, insertedItems.size());
            assertEquals(repayApplyNo, insertedItems.get(0).getRepayApplyNo());
            assertEquals(repayApplyNo, insertedItems.get(1).getRepayApplyNo());
        }
    }

    /**
     * 构建测试用的还款申请对象
     */
    private TRepayApply buildTRepayApply(String repayApplyNo) {
        TRepayApply repayApply = new TRepayApply();
        repayApply.setRepayApplyNo(repayApplyNo);
        repayApply.setUid("TEST_UID_001");
        repayApply.setRepayAmount(10000);
        repayApply.setRepayStatus("INIT");
        return repayApply;
    }

    /**
     * 构建测试用的分期计划明细对象
     */
    private TRepayApplyStagePlanItem buildStagePlanItem(String repayApplyNo, int stageNo) {
        TRepayApplyStagePlanItem item = new TRepayApplyStagePlanItem();
        item.setRepayApplyNo(repayApplyNo);
        item.setStagePlanNo("PLAN_" + repayApplyNo + "_" + stageNo);
        item.setStageNo((short) stageNo);
        item.setAmount(5000);
        return item;
    }

    /**
     * 构建测试用的主库分期计划明细对象
     */
    private TRepayApplyStagePlanItemMaster buildStagePlanItemMaster(String repayApplyNo, int stageNo) {
        TRepayApplyStagePlanItemMaster item = new TRepayApplyStagePlanItemMaster();
        item.setRepayApplyNo(repayApplyNo);
        item.setStagePlanNo("PLAN_" + repayApplyNo + "_" + stageNo);
        item.setStageNo((short) stageNo);
        item.setAmount(5000);
        return item;
    }
}