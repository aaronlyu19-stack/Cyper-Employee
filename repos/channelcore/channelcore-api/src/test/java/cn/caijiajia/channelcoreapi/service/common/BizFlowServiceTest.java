package cn.caijiajia.channelcoreapi.service.common;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfExecution;
import cn.caijiajia.bizflow.process.domain.BfExecutionExample;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfExecutionMapper;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

public class BizFlowServiceTest {

    @InjectMocks
    private BizFlowService bizFlowService;

    @Mock
    private BizFlowClient bizFlowClient;

    @Mock
    private BfFlowInfoMapper bfFlowInfoMapper;

    @Mock
    private BfExecutionMapper bfExecutionMapper;

    @Mock
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        // 设置注入字段
        ReflectionTestUtils.setField(bizFlowService, "bizFlowClient", bizFlowClient);
        ReflectionTestUtils.setField(bizFlowService, "bfFlowInfoMapper", bfFlowInfoMapper);
        ReflectionTestUtils.setField(bizFlowService, "bfExecutionMapper", bfExecutionMapper);
        ReflectionTestUtils.setField(bizFlowService, "planBizSystemTriggerService", planBizSystemTriggerService);
    }

    /**
     * TC001: 存在符合条件的 BfFlowInfo 和 BfExecution
     */
    @Test
    public void testSetErrorStatus_BothExist_ShouldUpdateBoth() {
        String bizSerial = "test-biz-serial";

        // 构造 BfFlowInfo 列表
        List<BfFlowInfo> flowInfoList = new ArrayList<>();
        BfFlowInfo info = new BfFlowInfo();
        info.setId(1L);
        info.setExecStatus(BizFlowStatus.PAUSED.name());
        flowInfoList.add(info);

        // 构造 BfExecution 列表
        List<BfExecution> executionList = new ArrayList<>();
        BfExecution exec = new BfExecution();
        exec.setId(1L);
        exec.setStatus(BizFlowStatus.PAUSED.name());
        executionList.add(exec);

        // mock 查询结果
        when(bfFlowInfoMapper.selectByExample(any(BfFlowInfoExample.class))).thenReturn(flowInfoList);
        when(bfExecutionMapper.selectByExample(any(BfExecutionExample.class))).thenReturn(executionList);

        // 调用被测方法
        bizFlowService.setErrorStatus(bizSerial);

        // 验证更新方法被调用
        verify(bfFlowInfoMapper, times(1)).updateByPrimaryKeySelective(any(BfFlowInfo.class));
        verify(bfExecutionMapper, times(1)).updateByPrimaryKeySelective(any(BfExecution.class));
    }

    /**
     * TC002: 没有符合条件的 BfFlowInfo，但有 BfExecution
     */
    @Test
    public void testSetErrorStatus_FlowInfoEmpty_ExecutionExist_ShouldUpdateExecutionOnly() {
        String bizSerial = "test-biz-serial";

        // flow info 为空
        when(bfFlowInfoMapper.selectByExample(any(BfFlowInfoExample.class))).thenReturn(new ArrayList<>());

        // execution 有数据
        List<BfExecution> executionList = new ArrayList<>();
        BfExecution exec = new BfExecution();
        exec.setId(1L);
        exec.setStatus(BizFlowStatus.PAUSED.name());
        executionList.add(exec);
        when(bfExecutionMapper.selectByExample(any(BfExecutionExample.class))).thenReturn(executionList);

        bizFlowService.setErrorStatus(bizSerial);

        verify(bfFlowInfoMapper, never()).updateByPrimaryKeySelective(any(BfFlowInfo.class));
        verify(bfExecutionMapper, times(1)).updateByPrimaryKeySelective(any(BfExecution.class));
    }

    /**
     * TC003: 有符合条件的 BfFlowInfo，但没有 BfExecution
     */
    @Test
    public void testSetErrorStatus_FlowInfoExist_ExecutionEmpty_ShouldUpdateFlowInfoOnly() {
        String bizSerial = "test-biz-serial";

        // flow info 有数据
        List<BfFlowInfo> flowInfoList = new ArrayList<>();
        BfFlowInfo info = new BfFlowInfo();
        info.setId(1L);
        info.setExecStatus(BizFlowStatus.PAUSED.name());
        flowInfoList.add(info);
        when(bfFlowInfoMapper.selectByExample(any(BfFlowInfoExample.class))).thenReturn(flowInfoList);

        // execution 为空
        when(bfExecutionMapper.selectByExample(any(BfExecutionExample.class))).thenReturn(new ArrayList<>());

        bizFlowService.setErrorStatus(bizSerial);

        verify(bfFlowInfoMapper, times(1)).updateByPrimaryKeySelective(any(BfFlowInfo.class));
        verify(bfExecutionMapper, never()).updateByPrimaryKeySelective(any(BfExecution.class));
    }

    /**
     * TC004: 都没有符合条件的数据
     */
    @Test
    public void testSetErrorStatus_BothEmpty_ShouldNotUpdate() {
        String bizSerial = "test-biz-serial";

        when(bfFlowInfoMapper.selectByExample(any(BfFlowInfoExample.class))).thenReturn(new ArrayList<>());
        when(bfExecutionMapper.selectByExample(any(BfExecutionExample.class))).thenReturn(new ArrayList<>());

        bizFlowService.setErrorStatus(bizSerial);

        verify(bfFlowInfoMapper, never()).updateByPrimaryKeySelective(any(BfFlowInfo.class));
        verify(bfExecutionMapper, never()).updateByPrimaryKeySelective(any(BfExecution.class));
    }
}
