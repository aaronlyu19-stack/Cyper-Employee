package cn.caijiajia.customercenter.operation.service.closecheck;

import base.BaseMockTest;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.listhub.common.vo.DataTagBo;
import cn.caijiajia.listhub.common.vo.ListContentBo;
import cn.caijiajia.listhub.common.vo.ListContentPageVo;
import cn.caijiajia.listhub.feignclient.ListhubFeignclient;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * 功能描述：名单平台单元测试
 *
 * @author 刘豪
 * @date 2024/5/30 11:20
 */
public class ListHubServiceTest extends BaseMockTest {
    @InjectMocks
    private ListHubService listService;

    @Mock
    private CustomerCenterOperationConfigs configs;

    @Mock
    private ListhubFeignclient listhubFeignclient;

    @Test
    public void testOrderTransferStatusCheck_whenOrderIsCleared() {
        // Arrange
        Map<String, String> closeAccountCodeMap = toObject("mockData/operation/closeCheck" +
                        "/close_account_config_code_mapping.json",
                Map.class);
        Map<String, Map<String, String>> closeAccountLabelMap = toObject("mockData/operation/closeCheck" +
                        "/close_account_mapping.json",
                Map.class);
        ListContentPageVo mockResponse = toObject("mockData/operation/closeCheck/hublistTag_sold.json",
                ListContentPageVo.class);
        String orderNo = "12345";
        when(configs.getCloseAccountLabelMap()).thenReturn(closeAccountLabelMap);
        when(configs.getCloseAccountCodeMap()).thenReturn(closeAccountCodeMap);
        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), any(), any())).thenReturn(mockResponse);
        // Act
        int result = listService.orderTransferStatusCheck(orderNo);
        // Assert
        assertEquals(1, result);
    }

    @Test
    public void testOrderTransferStatusCheck_whenOrderIsNotCleared() {
        // Arrange
        Map<String, String> closeAccountCodeMap = toObject("mockData/operation/closeCheck" +
                        "/close_account_config_code_mapping.json",
                Map.class);
        Map<String, Map<String, String>> closeAccountLabelMap = toObject("mockData/operation/closeCheck" +
                        "/close_account_mapping.json",
                Map.class);
        ListContentPageVo mockResponse = toObject("mockData/operation/closeCheck/hublistTag_sold.json",
                ListContentPageVo.class);
        DataTagBo dataTagBo = DataTagBo.builder().tagsKey("cleared").tagsName("已结清").build();
        mockResponse.getContentList().get(0).setDataTag(Lists.newArrayList(dataTagBo));
        String orderNo = "12345";
        when(configs.getCloseAccountLabelMap()).thenReturn(closeAccountLabelMap);
        when(configs.getCloseAccountCodeMap()).thenReturn(closeAccountCodeMap);
        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), any(), any())).thenReturn(mockResponse);
        // Act
        int result = listService.orderTransferStatusCheck(orderNo);

        // Assert
        assertEquals(0, result);
        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), any(), any())).thenReturn(null);
        int result1 = listService.orderTransferStatusCheck(orderNo);
        assertEquals(0, result1);

        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), any(), any())).thenThrow(new CjjServerException());
        int result2 = listService.orderTransferStatusCheck(orderNo);
        assertEquals(2, result2);

    }


    @Test
    public void testOrderLawsuitStatusCheck() {

        Map<String, String> closeAccountCodeMap = new HashMap<>();
        closeAccountCodeMap.put("lawsuit", "1");
        when(configs.getCloseAccountCodeMap()).thenReturn(closeAccountCodeMap);
        ListContentPageVo listContentPageVo = null;

        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), any(), any())).thenReturn(listContentPageVo);
        // 场景1
        assertEquals(listService.orderLawsuitStatusCheck(""), 1);


        // 场景2
        listContentPageVo = ListContentPageVo.builder()
                .contentList(Lists.newArrayList(ListContentBo.builder().dataTag(null).build()))
                .build();
        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), anyString(),
                anyString())).thenReturn(listContentPageVo);
        assertEquals(listService.orderLawsuitStatusCheck(""), 1);

        // 场景3
        Map<String, Map<String, String>> labelMap = new HashMap<>();
        Map<String, String> tagMap = new HashMap<>();
        tagMap.put("cleared", "111");
        labelMap.put("1", tagMap);
        when(configs.getCloseAccountLabelMap()).thenReturn(labelMap);
        listContentPageVo = ListContentPageVo.builder()
                .contentList(Lists.newArrayList(ListContentBo.builder()
                        .dataTag(Lists.newArrayList(DataTagBo.builder().tagsName("111").build()))
                        .build()))
                .build();
        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), anyString(),
                anyString())).thenReturn(listContentPageVo);
        assertEquals(listService.orderLawsuitStatusCheck(""), 1);

        // 场景4
        tagMap.remove("cleared");
        tagMap.put("newCleared", "111");
        when(configs.getCloseAccountLabelMap()).thenReturn(labelMap);
        assertEquals(listService.orderLawsuitStatusCheck(""), 1);

        // 场景5
        tagMap.remove("newCleared");
        tagMap.put(ListHubService.PROCEEDING, "111");
        when(configs.getCloseAccountLabelMap()).thenReturn(labelMap);
        assertEquals(listService.orderLawsuitStatusCheck(""), 1);

        // 场景6
        tagMap.remove("proceeding");
        when(configs.getCloseAccountLabelMap()).thenReturn(labelMap);
        assertEquals(listService.orderLawsuitStatusCheck(""), 1);
    }

    @Test
    public void orderTransferStatusCheck() {
        Map<String, String> closeAccountCodeMap = new HashMap<>();
        closeAccountCodeMap.put("transfer", "1");
        when(configs.getCloseAccountCodeMap()).thenReturn(closeAccountCodeMap);
        ListContentPageVo listContentPageVo = null;
        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), anyString(),
                anyString())).thenReturn(listContentPageVo);
        // 场景1
        assertEquals(listService.orderTransferStatusCheck(""), 0);

        // 场景2
        listContentPageVo = ListContentPageVo.builder()
                .contentList(Lists.newArrayList(ListContentBo.builder().dataTag(null).build()))
                .build();
        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), anyString(),
                anyString())).thenReturn(listContentPageVo);
        assertEquals(listService.orderTransferStatusCheck(""), 0);

        // 场景3
        Map<String, Map<String, String>> labelMap = new HashMap<>();
        Map<String, String> tagMap = new HashMap<>();
        tagMap.put("cleared", "111");
        labelMap.put("1", tagMap);
        when(configs.getCloseAccountLabelMap()).thenReturn(labelMap);
        listContentPageVo = ListContentPageVo.builder()
                .contentList(Lists.newArrayList(ListContentBo.builder()
                        .dataTag(Lists.newArrayList(DataTagBo.builder().tagsName("111").build()))
                        .build()))
                .build();
        when(listhubFeignclient.getContentList(anyInt(), anyInt(), anyString(), anyString(), anyString(),
                anyString())).thenReturn(listContentPageVo);
        assertEquals(listService.orderTransferStatusCheck(""), 0);

        // 场景4
        tagMap.remove("cleared");
        when(configs.getCloseAccountLabelMap()).thenReturn(labelMap);
        assertEquals(listService.orderTransferStatusCheck(""), 0);
    }
}