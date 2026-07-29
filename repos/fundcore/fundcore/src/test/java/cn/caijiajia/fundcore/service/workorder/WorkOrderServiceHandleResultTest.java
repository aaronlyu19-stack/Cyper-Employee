package cn.caijiajia.fundcore.service.workorder;

import cn.caijiajia.customerportal.feignclient.WorkOrderCapitalFeignClient;
import cn.caijiajia.fundcore.bo.workorder.HandleResultGwResp;
import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import cn.caijiajia.fundcore.bo.workorder.WorkOrderBaseResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.WorkOrderInfo;
import cn.caijiajia.fundcore.domain.WorkOrderInfoExample;
import cn.caijiajia.fundcore.enums.SettlementResultEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.mapper.WorkOrderInfoMapper;
import cn.caijiajia.fundcore.mapper.WorkOrderOperateLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * WorkOrderService.handleResult 单元测试
 * 重点验证 handleMethod 到 settlementResult 的映射及完结/进行中状态的透传逻辑
 *
 * @Author fuxiaofei
 * @Date 2026-05-20
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class WorkOrderServiceHandleResultTest {

    @InjectMocks
    private WorkOrderService workOrderService;

    @Mock
    private WorkOrderInfoMapper workOrderInfoMapper;

    @Mock
    private WorkOrderOperateLogMapper workOrderOperateLogMapper;

    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Mock
    private WorkOrderCapitalFeignClient workOrderCapitalFeignClient;

    @Mock
    private Configs configs;

    @Mock
    private List<IWorkOrderUploadFileService> uploadFileServices;

    @Mock
    private List<IWorkOrderDownloadFileService> downloadFileServices;

    @Before
    public void setUp() {
        DbKeyThreadlocalStore.setBankThreadLocal("ZYXJ");
        mockWorkOrderConfig();
    }

    /**
     * 测试 handleMethod 映射为 settlementResult
     * 验证：常规业务办理 -> 1(和解)
     */
    @Test
    public void testMapSettlementResult_normalBusiness() {
        SettlementResultEnum result = workOrderService.mapSettlementResult("ZYXJ", "常规业务办理（如：注销、征信复议等）");
        assertEquals(SettlementResultEnum.SETTLEMENT, result);
        assertEquals("1", result.getCode());
    }

    /**
     * 测试 handleMethod 映射为 settlementResult
     * 验证：用户失联 -> 4(失联)
     */
    @Test
    public void testMapSettlementResult_lostContact() {
        SettlementResultEnum result = workOrderService.mapSettlementResult("ZYXJ", "用户失联");
        assertEquals(SettlementResultEnum.LOST_CONTACT, result);
        assertEquals("4", result.getCode());
    }

    /**
     * 测试 handleMethod 为空时默认映射为 UNKNOWN
     */
    @Test
    public void testMapSettlementResult_blankHandleMethod() {
        SettlementResultEnum result = workOrderService.mapSettlementResult("ZYXJ", null);
        assertEquals(SettlementResultEnum.UNKNOWN, result);
    }

    /**
     * 测试 handleMethod 映射缺失时使用默认值
     */
    @Test
    public void testMapSettlementResult_unknownHandleMethod() {
        SettlementResultEnum result = workOrderService.mapSettlementResult("ZYXJ", "一个未知的处理方式");
        assertEquals(SettlementResultEnum.UNKNOWN, result);
        assertEquals("3", result.getCode());
    }

    /**
     * 测试 handleResult 完结状态下回调请求的状态与 settlementResult 映射
     */
    @Test
    public void testHandleResult_completedStatus() {
        // 准备工单数据
        WorkOrderInfo workOrderInfo = buildWorkOrderInfo("INIT");
        when(workOrderInfoMapper.selectByExampleWithBLOBs(any(WorkOrderInfoExample.class)))
                .thenReturn(Collections.singletonList(workOrderInfo));
        when(workOrderInfoMapper.updateByExampleSelective(any(), any())).thenReturn(1);

        // 准备网关返回成功
        HandleResultGwResp gwResp = new HandleResultGwResp();
        gwResp.setStatus(StatusEnum.SUCCESS);
        ArgumentCaptor<String> jsonCaptor = ArgumentCaptor.forClass(String.class);
        when(fundGatewayAdaptor.sendMsg(eq("ZYXJ"), eq(TransCodeEnum.WORK_ORDER_HANDLE_RESULT), jsonCaptor.capture(), eq(HandleResultGwResp.class)))
                .thenReturn(gwResp);

        HandleResultReq req = HandleResultReq.builder()
                .channel("ZYXJ")
                .workOrderNo("WO-001")
                .channelWorkOrderNo("SERNO-001")
                .handleStatus("completed")
                .handleContent("已处理完毕")
                .handleMethod("常规业务办理（如：注销、征信复议等）")
                .handleTime(new Date())
                .build();

        WorkOrderBaseResp resp = workOrderService.handleResult(req);

        // 验证返回成功
        assertNotNull(resp);

        // fundcore 仅下发内部语义字段：handleStatus 透传客服处理状态，settlementResult 输出枚举名；
        // sts/serno/settlementResult 码值等资方字段映射由 fundgw 脚本层完成，故此处不应出现 sts
        String callbackJson = jsonCaptor.getValue();
        JSONObject callbackObj = JSONObject.parseObject(callbackJson);
        assertNull(callbackObj.getString("sts"));
        assertEquals("completed", callbackObj.getString("handleStatus"));
        assertEquals(SettlementResultEnum.SETTLEMENT.name(), callbackObj.getString("settlementResult"));
    }

    /**
     * 测试 handleResult 进行中状态下回调请求的状态映射
     */
    @Test
    public void testHandleResult_processingStatus() {
        WorkOrderInfo workOrderInfo = buildWorkOrderInfo("INIT");
        when(workOrderInfoMapper.selectByExampleWithBLOBs(any(WorkOrderInfoExample.class)))
                .thenReturn(Collections.singletonList(workOrderInfo));
        when(workOrderInfoMapper.updateByExampleSelective(any(), any())).thenReturn(1);

        HandleResultGwResp gwResp = new HandleResultGwResp();
        gwResp.setStatus(StatusEnum.SUCCESS);
        ArgumentCaptor<String> jsonCaptor = ArgumentCaptor.forClass(String.class);
        when(fundGatewayAdaptor.sendMsg(eq("ZYXJ"), eq(TransCodeEnum.WORK_ORDER_HANDLE_RESULT), jsonCaptor.capture(), eq(HandleResultGwResp.class)))
                .thenReturn(gwResp);

        HandleResultReq req = HandleResultReq.builder()
                .channel("ZYXJ")
                .workOrderNo("WO-001")
                .channelWorkOrderNo("SERNO-001")
                .handleStatus("processing")
                .handleContent("正在处理中")
                .handleTime(new Date())
                .build();

        workOrderService.handleResult(req);

        String callbackJson = jsonCaptor.getValue();
        JSONObject callbackObj = JSONObject.parseObject(callbackJson);
        // 内部态透传，资方 sts 由 fundgw 脚本层映射，fundcore 侧只下发 handleStatus
        assertNull(callbackObj.getString("sts"));
        assertEquals("processing", callbackObj.getString("handleStatus"));
        // 非完结状态不应有 settlementResult
        assertNull(callbackObj.getString("settlementResult"));
    }

    private WorkOrderInfo buildWorkOrderInfo(String handleStatus) {
        WorkOrderInfo info = new WorkOrderInfo();
        info.setChannelWorkOrderNo("SERNO-001");
        info.setWorkOrderNo("WO-001");
        info.setChannel("ZYXJ");
        info.setHandleStatus(handleStatus);
        info.setRequestInfo("{\"extendParams\":{}}");
        info.setCreatedAt(new Date());
        info.setUpdatedAt(new Date());
        return info;
    }

    @SuppressWarnings("unchecked")
    private void mockWorkOrderConfig() {
        Map<String, Map<String, Map<String, Object>>> workOrderConfig = new HashMap<>();
        // 二级固定 key 为 "mapping"（与 WorkOrderService.CONFIG_KEY_MAPPING 一致，所有资方共用）；
        // value 为 SettlementResultEnum 枚举名，资方码值(1/2/3/4)由 fundgw 脚本层转换
        Map<String, Map<String, Object>> mappingConfig = new HashMap<>();
        Map<String, Object> methodMapping = new HashMap<>();
        methodMapping.put("常规业务办理（如：注销、征信复议等）", SettlementResultEnum.SETTLEMENT.name());
        methodMapping.put("息费减免或退反", SettlementResultEnum.SETTLEMENT.name());
        methodMapping.put("用户失联", SettlementResultEnum.LOST_CONTACT.name());
        methodMapping.put("用户失联未知具体诉求", SettlementResultEnum.LOST_CONTACT.name());
        methodMapping.put("历史已结清订单未给予服务体验金", SettlementResultEnum.NO_SETTLEMENT.name());
        mappingConfig.put("mapping", methodMapping);
        workOrderConfig.put("handle_method_settlement_mapping", mappingConfig);

        // 渠道映射
        Map<String, Map<String, Object>> customerToFundcore = new HashMap<>();
        Map<String, Object> zyxjChannel = new HashMap<>();
        zyxjChannel.put("channel", "ZYXJ");
        customerToFundcore.put("ZYXJ", zyxjChannel);
        workOrderConfig.put("customer_to_fundcore", customerToFundcore);

        Map<String, Map<String, Object>> fundcoreToCustomer = new HashMap<>();
        Map<String, Object> zyxjFundcore = new HashMap<>();
        zyxjFundcore.put("channel", "中原消金");
        fundcoreToCustomer.put("ZYXJ", zyxjFundcore);
        workOrderConfig.put("fundcore_to_customer", fundcoreToCustomer);

        when(configs.getWorkOrderConfig()).thenReturn(workOrderConfig);
    }
}
