package cn.caijiajia.payment.service.cbs;

import cn.caijiajia.payment.base.PaymentBaseMockTest;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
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
 * CbsBankDataChannel单元测试
 *
 * @author CBS System
 * @date 2026-02-03
 */
public class CbsBankDataChannelTest extends PaymentBaseMockTest {

    @InjectMocks
    private CbsBankDataChannel cbsBankDataChannel;

    @Mock
    private PayGatewayAdaptor payGatewayAdaptor;

    /**
     * 测试查询数据 - 成功
     */
    @Test
    public void testQueryData_Success() {
        // 准备测试数据
        CbsChannelQueryRequest request = CbsChannelQueryRequest.build(
                ThirdPartyChannel.CBSPAY.name(), 0L, 1000);
        CbsSyncResponse mockResponse = createSuccessResponse();

        when(payGatewayAdaptor.sendMsg(anyString(), any(BizTypeEnumV2.class), anyString(), eq(CbsSyncResponse.class)))
                .thenReturn(mockResponse);

        // 执行测试
        CbsSyncResponse result = cbsBankDataChannel.queryData(request);

        // 验证��果
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isResult());
        Assert.assertEquals(1, result.getData().size());
        verify(payGatewayAdaptor, times(1)).sendMsg(
                eq(ThirdPartyChannel.CBSPAY.name()),
                eq(BizTypeEnumV2.CBS_SYNC),
                anyString(),
                eq(CbsSyncResponse.class)
        );
    }

    /**
     * 测试查询数据 - 返回为空
     */
    @Test
    public void testQueryData_NullResponse() {
        // 准备测试数据
        CbsChannelQueryRequest request = CbsChannelQueryRequest.build(
                ThirdPartyChannel.CBSPAY.name(), 0L, 1000);

        when(payGatewayAdaptor.sendMsg(anyString(), any(BizTypeEnumV2.class), anyString(), eq(CbsSyncResponse.class)))
                .thenReturn(null);

        // 执行测试
        CbsSyncResponse result = cbsBankDataChannel.queryData(request);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isResult());
        Assert.assertEquals("调用外部接口失败", result.getMessage());
    }

    /**
     * 测试查询数据 - 返回失败
     */
    @Test
    public void testQueryData_FailureResponse() {
        // 准备测试数据
        CbsChannelQueryRequest request = CbsChannelQueryRequest.build(
                ThirdPartyChannel.CBSPAY.name(), 0L, 1000);
        CbsSyncResponse mockResponse = createFailureResponse();

        when(payGatewayAdaptor.sendMsg(anyString(), any(BizTypeEnumV2.class), anyString(), eq(CbsSyncResponse.class)))
                .thenReturn(mockResponse);

        // 执行测试
        CbsSyncResponse result = cbsBankDataChannel.queryData(request);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isResult());
        Assert.assertEquals("查询失败", result.getMessage());
    }

    /**
     * 测试查询数据 - 异常情况
     */
    @Test
    public void testQueryData_Exception() {
        // 准备测试数据
        CbsChannelQueryRequest request = CbsChannelQueryRequest.build(
                ThirdPartyChannel.CBSPAY.name(), 0L, 1000);

        when(payGatewayAdaptor.sendMsg(anyString(), any(BizTypeEnumV2.class), anyString(), eq(CbsSyncResponse.class)))
                .thenThrow(new RuntimeException("网络异常"));

        // 执行测试
        CbsSyncResponse result = cbsBankDataChannel.queryData(request);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isResult());
        Assert.assertTrue(result.getMessage().contains("查询异常"));
    }

    /**
     * 创建成功响应
     */
    private CbsSyncResponse createSuccessResponse() {
        CbsSyncResponse response = new CbsSyncResponse();
        response.setResult(true);
        response.setMessage("查询成功");

        List<CbsSyncResponse.CbsSyncDataItem> dataList = new ArrayList<>();
        CbsSyncResponse.CbsSyncDataItem item = new CbsSyncResponse.CbsSyncDataItem();
        item.setId(1L);
        item.setCnapsCode("102290000012");
        item.setFullName("测试银行");
        item.setModifyType(CbsModifyTypeEnum.I);
        item.setStatus(CbsStatusEnum.A);
        dataList.add(item);

        response.setData(dataList);
        return response;
    }

    /**
     * 创建失败响应
     */
    private CbsSyncResponse createFailureResponse() {
        CbsSyncResponse response = new CbsSyncResponse();
        response.setResult(false);
        response.setMessage("查询失败");
        return response;
    }
}
