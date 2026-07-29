package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.bo.QueryOneServiceConfig;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.proxy.dto.InvoiceAsyncQueryResult;
import cn.caijiajia.accountingoperation.proxy.dto.OneServiceAsyncResult;
import cn.caijiajia.oneservice.common.enums.QueryStatusEnum;
import cn.caijiajia.oneservice.common.resp.CommonResp;
import cn.caijiajia.oneservice.common.resp.api.query.ApiQueryAsyncDataResp;
import cn.caijiajia.oneservice.feignclient.OneServiceApiFeignClient;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * OneServiceProxy 单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class OneServiceProxyTest {

    @Mock
    private OneServiceApiFeignClient oneServiceApiFeignClient;
    @Mock
    private Configs configs;

    @InjectMocks
    private OneServiceProxy oneServiceProxy;

    private QueryOneServiceConfig queryOneServiceConfig;

    @Before
    public void setUp() {
        queryOneServiceConfig = new QueryOneServiceConfig();
        queryOneServiceConfig.setJointApiId(100L);
        queryOneServiceConfig.setNonJointApiId(200L);
        when(configs.getQueryOneServiceConfig()).thenReturn(queryOneServiceConfig);
    }

    private CommonResp<ApiQueryAsyncDataResp> buildAsyncResp(String queryId, QueryStatusEnum status) {
        ApiQueryAsyncDataResp data = new ApiQueryAsyncDataResp();
        data.setQueryId(queryId);
        data.setQueryStatus(status);
        return CommonResp.ofSuccess(data);
    }

    // =================== asyncQueryInvoice() ===================

    @Test
    public void asyncQueryInvoice_bothLists_submitsBothWithDs() {
        when(oneServiceApiFeignClient.async(eq(100L), any())).thenReturn(buildAsyncResp("QID_JOINT", QueryStatusEnum.WAIT));
        when(oneServiceApiFeignClient.async(eq(200L), any())).thenReturn(buildAsyncResp("QID_NON_JOINT", QueryStatusEnum.WAIT));

        List<String> joint = Lists.newArrayList("ORDER_J1");
        List<String> nonJoint = Lists.newArrayList("ORDER_NJ1");
        InvoiceAsyncQueryResult result = oneServiceProxy.asyncQueryInvoice(joint, nonJoint);

        assertEquals("QID_JOINT", result.getJointQueryId());
        assertEquals("QID_NON_JOINT", result.getNonJointQueryId());

        // 验证两组都被调用
        verify(oneServiceApiFeignClient).async(eq(100L), argThat(req -> {
            Map<String, Object> params = req.getParams();
            String ds = (String) params.get("ds");
            String expectedDs = LocalDate.now().minusDays(1).format(DateTimeFormatter.BASIC_ISO_DATE);
            return expectedDs.equals(ds) && params.containsKey("orderNo");
        }));
        verify(oneServiceApiFeignClient).async(eq(200L), any());
    }

    @Test
    public void asyncQueryInvoice_onlyJoint_submitsJointOnly() {
        when(oneServiceApiFeignClient.async(eq(100L), any())).thenReturn(buildAsyncResp("QID_JOINT", QueryStatusEnum.WAIT));

        List<String> joint = Lists.newArrayList("ORDER_J1");
        InvoiceAsyncQueryResult result = oneServiceProxy.asyncQueryInvoice(joint, Collections.emptyList());

        assertEquals("QID_JOINT", result.getJointQueryId());
        assertNull(result.getNonJointQueryId());
        verify(oneServiceApiFeignClient, times(1)).async(anyLong(), any());
    }

    @Test
    public void asyncQueryInvoice_emptyLists_noSubmission() {
        InvoiceAsyncQueryResult result = oneServiceProxy.asyncQueryInvoice(
                Collections.emptyList(), Collections.emptyList());

        assertNull(result.getJointQueryId());
        assertNull(result.getNonJointQueryId());
        verify(oneServiceApiFeignClient, never()).async(anyLong(), any());
    }

    @Test
    public void asyncQueryInvoice_nullApiId_returnsFail() {
        queryOneServiceConfig.setJointApiId(null);

        List<String> joint = Lists.newArrayList("ORDER_J1");
        InvoiceAsyncQueryResult result = oneServiceProxy.asyncQueryInvoice(joint, Collections.emptyList());

        assertEquals(QueryStatusEnum.FAIL, result.getJointQueryStatus());
        assertNull(result.getJointQueryId());
    }

    // =================== fetchData() ===================

    @Test
    public void fetchData_success_returnsData() {
        List<Map<String, Object>> jsonData = Lists.newArrayList(new HashMap<>());
        ApiQueryAsyncDataResp data = new ApiQueryAsyncDataResp();
        data.setQueryId("QID001");
        data.setQueryStatus(QueryStatusEnum.SUCCESS);
        data.setJsonData(jsonData);
        CommonResp<ApiQueryAsyncDataResp> resp = CommonResp.ofSuccess(data);
        when(oneServiceApiFeignClient.fetchData("QID001")).thenReturn(resp);

        OneServiceAsyncResult result = oneServiceProxy.fetchData("QID001");

        assertEquals("QID001", result.getQueryId());
        assertEquals(QueryStatusEnum.SUCCESS, result.getQueryStatus());
        assertNotNull(result.getJsonData());
    }

    @Test
    public void fetchData_failCode_returnsFail() {
        CommonResp<ApiQueryAsyncDataResp> resp = CommonResp.failed(-1, "query failed");
        when(oneServiceApiFeignClient.fetchData("QID002")).thenReturn(resp);

        OneServiceAsyncResult result = oneServiceProxy.fetchData("QID002");

        assertEquals(QueryStatusEnum.FAIL, result.getQueryStatus());
    }
}
