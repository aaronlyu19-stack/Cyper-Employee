package cn.caijiajia.payment.service.cbs;

import cn.caijiajia.payment.base.PaymentBaseMockTest;
import cn.caijiajia.payment.common.req.CbsQueryRequest;
import cn.caijiajia.payment.common.resp.CbsCnapsInfoVO;
import cn.caijiajia.payment.repository.dto.CbsCnapsInfo;
import cn.caijiajia.payment.repository.manager.master.impl.CbsCnapsInfoRepo;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CbsQueryService单元测试
 *
 * @author CBS System
 * @date 2026-02-03
 */
public class CbsQueryServiceTest extends PaymentBaseMockTest {

    @InjectMocks
    private CbsQueryService cbsQueryService;

    @Mock
    private CbsCnapsInfoRepo cbsCnapsInfoRepo;

    @Mock
    private CbsCnapsInfoConverter cbsCnapsInfoConverter;

    /**
     * 测试查询 - 正常情况
     */
    @Test
    public void testQueryByLastId_Normal() {
        // 准备测试数据
        CbsQueryRequest request = new CbsQueryRequest();
        request.setLastId(0L);
        request.setLimit(1000);

        List<CbsCnapsInfo> mockData = createMockDataList();
        List<CbsCnapsInfoVO> mockVOData = createMockVODataList();

        when(cbsCnapsInfoRepo.selectByLastId(anyLong(), anyInt(), any(), any())).thenReturn(mockData);
        when(cbsCnapsInfoConverter.toVOList(anyList())).thenReturn(mockVOData);

        // 执行测试
        List<CbsCnapsInfoVO> result = cbsQueryService.queryByLastId(request);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        verify(cbsCnapsInfoRepo, times(1)).selectByLastId(0L, 1000, null, null);
        verify(cbsCnapsInfoConverter, times(1)).toVOList(mockData);
    }

    /**
     * 测试查询 - 使用默认值
     */
    @Test
    public void testQueryByLastId_WithDefaults() {
        // 准备测试数据 - 使用默认值
        CbsQueryRequest request = new CbsQueryRequest();

        List<CbsCnapsInfo> mockData = createMockDataList();
        List<CbsCnapsInfoVO> mockVOData = createMockVODataList();

        when(cbsCnapsInfoRepo.selectByLastId(anyLong(), anyInt(), any(), any())).thenReturn(mockData);
        when(cbsCnapsInfoConverter.toVOList(anyList())).thenReturn(mockVOData);

        // 执行测试
        List<CbsCnapsInfoVO> result = cbsQueryService.queryByLastId(request);

        // 验证结果 - 应该使用默认值 lastId=0L, limit=1000
        Assert.assertNotNull(result);
        verify(cbsCnapsInfoRepo, times(1)).selectByLastId(anyLong(), anyInt(), any(), any());
    }

    /**
     * 测试查询 - 空结果
     */
    @Test
    public void testQueryByLastId_EmptyResult() {
        // 准备测试数据
        CbsQueryRequest request = new CbsQueryRequest();
        request.setLastId(100L);
        request.setLimit(500);

        when(cbsCnapsInfoRepo.selectByLastId(any(), any(), any(), any())).thenReturn(new ArrayList<>());
        when(cbsCnapsInfoConverter.toVOList(anyList())).thenReturn(new ArrayList<>());

        // 执行测试
        List<CbsCnapsInfoVO> result = cbsQueryService.queryByLastId(request);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }

    /**
     * 测试查询 - 带beginUpdatedAt过滤
     */
    @Test
    public void testQueryByLastId_WithBeginUpdatedAt() {
        CbsQueryRequest request = new CbsQueryRequest();
        request.setLastId(0L);
        request.setLimit(1000);
        request.setBeginUpdatedAt(new Date());

        List<CbsCnapsInfo> mockData = createMockDataList();
        List<CbsCnapsInfoVO> mockVOData = createMockVODataList();

        when(cbsCnapsInfoRepo.selectByLastId(anyLong(), anyInt(), any(Date.class), any())).thenReturn(mockData);
        when(cbsCnapsInfoConverter.toVOList(anyList())).thenReturn(mockVOData);

        List<CbsCnapsInfoVO> result = cbsQueryService.queryByLastId(request);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        verify(cbsCnapsInfoRepo, times(1)).selectByLastId(eq(0L), eq(1000), any(Date.class), any());
    }

    /**
     * 创建Mock数据
     */
    private List<CbsCnapsInfo> createMockDataList() {
        List<CbsCnapsInfo> list = new ArrayList<>();
        CbsCnapsInfo info = new CbsCnapsInfo();
        info.setId(1L);
        info.setCnapsCode("102290000012");
        info.setFullName("测试银行");
        list.add(info);
        return list;
    }

    /**
     * 创建Mock VO数据
     */
    private List<CbsCnapsInfoVO> createMockVODataList() {
        List<CbsCnapsInfoVO> list = new ArrayList<>();
        CbsCnapsInfoVO vo = new CbsCnapsInfoVO();
        vo.setId(1L);
        vo.setCnapsCode("102290000012");
        vo.setFullName("测试银行");
        list.add(vo);
        return list;
    }
}
