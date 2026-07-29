package cn.caijiajia.payment.service.cbs;

import cn.caijiajia.payment.base.PaymentBaseMockTest;
import cn.caijiajia.payment.bo.cbs.CbsSyncJobParams;
import cn.caijiajia.payment.common.enums.CbsModifyTypeEnum;
import cn.caijiajia.payment.common.enums.CbsStatusEnum;
import cn.caijiajia.payment.vo.cbs.CbsChannelQueryRequest;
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
 * CbsSyncService单元测试
 *
 * @author CBS System
 * @date 2026-02-03
 */
public class CbsSyncServiceTest extends PaymentBaseMockTest {

    @InjectMocks
    private CbsSyncService cbsSyncService;

    @Mock
    private CbsBankDataChannel cbsBankDataChannel;

    @Mock
    private CbsDataService cbsDataService;

    /**
     * 测试同步 - 成功场景
     */
    @Test
    public void testExecuteSync_Success() {
        // 准备测试数据
        CbsSyncJobParams params = new CbsSyncJobParams();
        params.setChannelType("CBSPAY");
        params.setPageSize(1000);
        params.setMaxLoop(100);

        // Mock第一次查询返回数据
        CbsSyncResponse response1 = createSuccessResponse(1L, 2);
        when(cbsBankDataChannel.queryData(any(CbsChannelQueryRequest.class)))
                .thenReturn(response1);

        when(cbsDataService.batchSaveOrUpdate(anyList(), anyString())).thenReturn(2);

        // 执行测试
        int result = cbsSyncService.executeSync(params);

        // 验证结果
        Assert.assertEquals(2, result);
        verify(cbsBankDataChannel, times(1)).queryData(any(CbsChannelQueryRequest.class));
        verify(cbsDataService, times(1)).batchSaveOrUpdate(anyList(), eq("CBSPAY"));
    }

    /**
     * 测试同步 - 查询失败
     */
    @Test
    public void testExecuteSync_QueryFailure() {
        // 准备测试数据
        CbsSyncJobParams params = new CbsSyncJobParams();
        params.setChannelType("CBSPAY");
        params.setPageSize(1000);
        params.setMaxLoop(100);

        // Mock查询返回失败
        CbsSyncResponse failureResponse = new CbsSyncResponse();
        failureResponse.setResult(false);
        failureResponse.setMessage("查询失败");

        when(cbsBankDataChannel.queryData(any(CbsChannelQueryRequest.class))).thenReturn(failureResponse);

        // 执行测试并验证异常
        try {
            cbsSyncService.executeSync(params);
            Assert.fail("应该抛出异常");
        } catch (RuntimeException e) {
            Assert.assertTrue(e.getMessage().contains("CBS同步查询失败"));
        }

        verify(cbsBankDataChannel, times(1)).queryData(any(CbsChannelQueryRequest.class));
        verify(cbsDataService, never()).batchSaveOrUpdate(anyList(), anyString());
    }

    /**
     * 测试同步 - 返回为空
     */
    @Test
    public void testExecuteSync_NullResponse() {
        // 准备测试数据
        CbsSyncJobParams params = new CbsSyncJobParams();
        params.setChannelType("CBSPAY");
        params.setPageSize(1000);
        params.setMaxLoop(100);

        try {
            cbsSyncService.executeSync(params);
            Assert.fail("应该抛出异常");
        } catch (RuntimeException e) {
            Assert.assertTrue(e.getMessage().contains("CBS同步查询失败"));
        }
    }

    /**
     * 测试同步 - 达到最大循环次数
     */
    @Test
    public void testExecuteSync_MaxLoopReached() {
        // 准备测试数据
        CbsSyncJobParams params = new CbsSyncJobParams();
        params.setChannelType("CBSPAY");
        params.setPageSize(1000);
        params.setMaxLoop(2); // 设置较小的最大循环次数

        // Mock每次查询都返回满页数据
        CbsSyncResponse response = createSuccessResponse(1L, 1000);
        when(cbsBankDataChannel.queryData(any(CbsChannelQueryRequest.class))).thenReturn(response);
        when(cbsDataService.batchSaveOrUpdate(anyList(), anyString())).thenReturn(1000);

        // 执行测试
        int result = cbsSyncService.executeSync(params);

        // 验证结果 - 应该执行2次（maxLoop=2）
        Assert.assertEquals(2000, result);
        verify(cbsBankDataChannel, times(2)).queryData(any(CbsChannelQueryRequest.class));
    }

    /**
     * 测试同步 - 最后一批数据少于pageSize
     */
    @Test
    public void testExecuteSync_LastBatchLessThanPageSize() {
        // 准备测试数据
        CbsSyncJobParams params = new CbsSyncJobParams();
        params.setChannelType("CBSPAY");
        params.setPageSize(1000);
        params.setMaxLoop(100);

        // Mock查询返回少于pageSize的数据
        CbsSyncResponse response = createSuccessResponse(1L, 500);
        when(cbsBankDataChannel.queryData(any(CbsChannelQueryRequest.class))).thenReturn(response);
        when(cbsDataService.batchSaveOrUpdate(anyList(), anyString())).thenReturn(500);

        // 执行测试
        int result = cbsSyncService.executeSync(params);

        // 验证结果 - 应该只执行1次就结束
        Assert.assertEquals(500, result);
        verify(cbsBankDataChannel, times(1)).queryData(any(CbsChannelQueryRequest.class));
    }

    /**
     * 创建成功响应
     */
    private CbsSyncResponse createSuccessResponse(Long startId, int count) {
        CbsSyncResponse response = new CbsSyncResponse();
        response.setResult(true);
        response.setMessage("查询成功");

        List<CbsSyncResponse.CbsSyncDataItem> dataList = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            CbsSyncResponse.CbsSyncDataItem item = new CbsSyncResponse.CbsSyncDataItem();
            item.setId(startId + i);
            item.setCnapsCode("10229000001" + i);
            item.setFullName("测试银行" + i);
            item.setModifyType(CbsModifyTypeEnum.I);
            item.setStatus(CbsStatusEnum.A);
            dataList.add(item);
        }

        response.setData(dataList);
        return response;
    }

    /**
     * 创建空响应
     */
    private CbsSyncResponse createEmptyResponse() {
        CbsSyncResponse response = new CbsSyncResponse();
        response.setResult(true);
        response.setMessage("查询成功");
        response.setData(new ArrayList<>());
        return response;
    }
}
