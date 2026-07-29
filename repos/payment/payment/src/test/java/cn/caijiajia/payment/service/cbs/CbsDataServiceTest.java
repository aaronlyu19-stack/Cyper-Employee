package cn.caijiajia.payment.service.cbs;

import cn.caijiajia.payment.base.PaymentBaseMockTest;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.CbsModifyTypeEnum;
import cn.caijiajia.payment.common.enums.CbsStatusEnum;
import cn.caijiajia.payment.repository.master.CbsCnapsInfoMapper;
import cn.caijiajia.payment.repository.manager.master.impl.CbsCnapsInfoRepo;
import cn.caijiajia.payment.vo.cbs.CbsSyncResponse;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CbsDataService单元测试
 *
 * @author CBS System
 * @date 2026-02-03
 */
public class CbsDataServiceTest extends PaymentBaseMockTest {

    @InjectMocks
    private CbsDataService cbsDataService;

    @Mock
    private CbsCnapsInfoMapper cbsCnapsInfoMapper;

    @Mock
    private CbsCnapsInfoRepo cbsCnapsInfoRepo;

    /**
     * 测试批量保存 - 数据为空
     */
    @Test
    public void testBatchSaveOrUpdate_EmptyList() {
        // 准备测试数据
        List<CbsSyncResponse.CbsSyncDataItem> dataList = new ArrayList<>();

        // 执行测试
        int result = cbsDataService.batchSaveOrUpdate(dataList, ThirdPartyChannel.CBSPAY.name());

        // 验证结果
        Assert.assertEquals(0, result);
        verify(cbsCnapsInfoRepo, never()).selectByCnapsCode(anyString());
    }

    /**
     * 测试批量保存 - 插入新记录
     */
    @Test
    public void testBatchSaveOrUpdate_Insert() {
        // 准备测试数据
        List<CbsSyncResponse.CbsSyncDataItem> dataList = createTestDataList();

        // Mock行为：记录不存在
        when(cbsCnapsInfoRepo.selectByCnapsCode(anyString())).thenReturn(null);
        when(cbsCnapsInfoMapper.save(any())).thenReturn(1);

        // 执行测试
        int result = cbsDataService.batchSaveOrUpdate(dataList, ThirdPartyChannel.CBSPAY.name());

        // 验证结果
        Assert.assertEquals(1, result);
        verify(cbsCnapsInfoRepo, times(1)).selectByCnapsCode(anyString());
        verify(cbsCnapsInfoMapper, times(1)).save(any());
    }

    /**
     * 创建测试数据
     */
    private List<CbsSyncResponse.CbsSyncDataItem> createTestDataList() {
        List<CbsSyncResponse.CbsSyncDataItem> list = new ArrayList<>();
        CbsSyncResponse.CbsSyncDataItem item = new CbsSyncResponse.CbsSyncDataItem();
        item.setId(1L);
        item.setBankCode("102");
        item.setCityCode("310000");
        item.setCnapsCode("102290000012");
        item.setType("001");
        item.setFullName("测试银行");
        item.setModifyType(CbsModifyTypeEnum.I);
        item.setStatus(CbsStatusEnum.A);
        list.add(item);
        return list;
    }
}
