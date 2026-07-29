package cn.caijiajia.fundcore.service.bizflow;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessNode;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.bizflow.process.mapper.BfProcessInfoMapper;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.bizFlow.ResetBizFlow;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowEnhanceClient;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Arrays;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class BizFlowServiceTest extends BaseMockTest {

    @InjectMocks
    private BizFlowService service;
    @Mock
    private BizFlowEngineService bizFlowEngineService;
    @Mock
    private BizFlowEnhanceClient bizFlowClient;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private TransactionTemplate transactionTemplate;
    @Mock
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Mock
    private BfProcessInfoMapper bfProcessInfoMapper;
    @Mock
    private BfTaskThreadFactory bfTaskThreadFactory;
    @Captor
    private ArgumentCaptor<TransactionCallback> callbackArgumentCaptor;

    @Before
    public void before() {
        when(bizFlowClient.newBizFlow(any())).thenReturn(null);
    }

    @Test
    public void testCreateBizFlowBySerial() {
        String bizKey = "test";
        String serial = "test";

        when(bizFlowEngineService.findBizFlowTaskByBizSerial(serial)).thenReturn(null);
        try {
            service.createBizFlowBySerial(bizKey,serial);
        }catch (Exception e){
            Assert.assertEquals("serial 不存在bizFlowtest",e.getMessage());
        }

        BfFlowInfo bfFlowInfo = new BfFlowInfo();
        bfFlowInfo.setRequestParam("{\"value\":\"34242\",\"class\":23}");
        when(bizFlowEngineService.findBizFlowTaskByBizSerial(serial)).thenReturn(bfFlowInfo);
        try {
            service.createBizFlowBySerial(bizKey,serial);
        }catch (Exception e){
            Assert.assertEquals("serial 底层数据已经改变请修改代码test",e.getMessage());
        }
    }

    @Test
    public void testCreateBizFlowByOrderNo() {
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNoThrowError(any())).thenReturn(stageOrder);

        BfFlowInfo bfFlowInfo = new BfFlowInfo();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("class", LendForm.class);
        jsonObject.put("value", "{}");
        bfFlowInfo.setRequestParam(jsonObject.toJSONString());
        when(bizFlowEngineService.findBizFlowTaskByBizSerial(any())).thenReturn(bfFlowInfo);
        service.createBizFlowByOrderNo("1235467", "CH111111");
    }

    @Test
    public void testResetBizFlow() {
        ResetBizFlow resetBizFlow = new ResetBizFlow();
        resetBizFlow.setBizSerial("11111");
        when(distributedLock.tryLock(any())).thenReturn(true);
        doNothing().when(distributedLock).unlock(any());
        BfFlowInfo bfFlowInfo = new BfFlowInfo();
        bfFlowInfo.setExecStatus(BizFlowStatus.PAUSED.toString());
        when(bizFlowEngineService.findBizFlowTaskByBizSerial(any())).thenReturn(bfFlowInfo);
        doReturn(null).when(transactionTemplate).execute(callbackArgumentCaptor.capture());
        service.resetBizFlow(resetBizFlow);
        BfProcessInfo bfProcessInfo = new BfProcessInfo();
        ProcessNode value = new ProcessNode();
        bfProcessInfo.setNode("{\"value\":"+JSON.toJSONString(value)+"}");
        bfProcessInfo.setExecStatus(BizFlowStatus.INIT.toString());
        bfProcessInfo.setBizSerial(UUID.randomUUID().toString());
        bfProcessInfo.setOrderNumber(1);
        when(bizFlowEngineService.findBizFlowProcess(any(), any(), any())).thenReturn(bfProcessInfo);

        when(bfFlowInfoMapper.updateByPrimaryKeySelective(any())).thenReturn(1);
        when(bfProcessInfoMapper.updateByPrimaryKeySelective(any())).thenReturn(1);
        when(bfProcessInfoMapper.deleteByExample(any())).thenReturn(1);
        // mock 异步线程池的内部调用
        callbackArgumentCaptor.getValue().doInTransaction(null);
    }

    @Test
    public void testQueryBizInfo() {
        String bizSerial = "1111";
        BfFlowInfo bfFlowInfo = new BfFlowInfo();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("class", LendForm.class);
        jsonObject.put("value", "{}");
        bfFlowInfo.setRequestParam(jsonObject.toJSONString());
        bfFlowInfo.setBizKey("biz_key");
        when(bizFlowEngineService.findBizFlowTaskByBizSerial(any())).thenReturn(bfFlowInfo);
        BfProcessInfo bfProcessInfo = new BfProcessInfo();
        ProcessNode value = new ProcessNode();
        bfProcessInfo.setNode("{\"value\":"+JSON.toJSONString(value)+"}");
        bfProcessInfo.setExecStatus(BizFlowStatus.INIT.toString());
        bfProcessInfo.setBizSerial(UUID.randomUUID().toString());
        bfProcessInfo.setOrderNumber(1);
        when(bizFlowEngineService.findBizFlowProcessList(any(),any())).thenReturn(Arrays.asList(bfProcessInfo));
        service.queryBizInfo(bizSerial);
    }

    @Test
    public void testEndBizFlow() {

        when(bfFlowInfoMapper.updateByExampleSelective(any(), any())).thenReturn(1);
        when(bfProcessInfoMapper.updateByExampleSelective(any(), any())).thenReturn(1);
        service.endBizFlow(Arrays.asList("1111"));
    }

    @Test
    public void testQueryByBizSerial() {
        when(bfFlowInfoMapper.selectByExample(any())).thenReturn(null);
        service.queryByBizSerial("11");
    }
}