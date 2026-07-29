package cn.caijiajia.payment.service.manage;

import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.domain.bo.manage.mgr.MgrLogBo;
import cn.caijiajia.payment.service.manage.impl.LogServiceImpl;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLogParams;
import cn.caijiajia.tradecommon.tradelog.domain.UnifyOperationLogWithBLOBs;
import cn.caijiajia.tradecommon.tradelog.mapper.UnifyOperationLogMapper;
import cn.caijiajia.tradecommon.tradelog.service.log.ITradeLogService;
import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LogServiceImplTest {

    @InjectMocks
    private LogServiceImpl logService;

    @Mock
    private ITradeLogService tradeLogService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private PayPropertyValidator validator;

    @Mock
    private UnifyOperationLogMapper unifyOperationLogMapper;

    private MgrLogBo logListBo;
    private TradeLogParams tradeLogParams;
    private TradeLog tradeLog;

    @BeforeEach
    public void setUp() {
        // 准备测试数据
        logListBo = new MgrLogBo();
        logListBo.setPageNum(1);
        logListBo.setPageSize(10);
        logListBo.setBizNo("testBizNo");
        logListBo.setBizType("testBizType");

        tradeLogParams = new TradeLogParams();
        tradeLogParams.setBizNo("testBizNo");
        tradeLogParams.setBizType("testBizType");

        tradeLog = new TradeLog();
        tradeLog.setAction("testAction");
        JSONObject remarkJson = new JSONObject();
        JSONObject beforeJson = new JSONObject();
        beforeJson.put("field1", "value1");
        JSONObject afterJson = new JSONObject();
        afterJson.put("field1", "value2");
        remarkJson.put("before", beforeJson);
        remarkJson.put("after", afterJson);
        remarkJson.put("orderNo", "testOrderNo");
        remarkJson.put("manager", "testManager");
        remarkJson.put("reviewer", "testReviewer");
        remarkJson.put("finshAt", "2023-01-01 12:00:00");
        tradeLog.setRemark(remarkJson.toJSONString());

        // 清除之前的Mock配置
        reset(tradeLogService, modelMapper, validator, unifyOperationLogMapper);
    }

    @Test
    public void testGetLogList_SuccessWithLogs() {
        // 配置Mock行为
        doNothing().when(validator).validate(logListBo);
        when(modelMapper.map(logListBo, TradeLogParams.class)).thenReturn(tradeLogParams);

        // Mock查询结果
        UnifyOperationLogWithBLOBs logWithBLOBs = new UnifyOperationLogWithBLOBs();
        when(unifyOperationLogMapper.selectByExampleWithBLOBs(any())).thenReturn(Collections.singletonList(logWithBLOBs));
        when(modelMapper.map(logWithBLOBs, TradeLog.class)).thenReturn(tradeLog);

        // 执行测试方法
        PageResp<MgrLogBo> result = logService.getLogList(logListBo);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.getTotal());
        assertEquals(0, result.getTotalPage());
        assertEquals(1, result.getPageNum());
        assertNotNull(result.getData());
        assertEquals(1, result.getData().size());

        MgrLogBo logBo = result.getData().get(0);
        assertEquals("testAction", logBo.getOperation());
        assertNotNull(logBo.getBefore());
        assertNotNull(logBo.getAfter());
        assertEquals("testOrderNo", logBo.getOrderNo());
        assertEquals("testManager", logBo.getManager());
        assertEquals("testReviewer", logBo.getReviewer());
        assertEquals("2023-01-01 12:00:00", logBo.getFinshAt());

        // 验证交互
        verify(validator).validate(logListBo);
        verify(modelMapper).map(logListBo, TradeLogParams.class);
        verify(unifyOperationLogMapper).selectByExampleWithBLOBs(any());
    }

    @Test
    public void testGetLogList_SuccessWithNoLogs() {
        // 配置Mock行为
        doNothing().when(validator).validate(logListBo);
        when(modelMapper.map(logListBo, TradeLogParams.class)).thenReturn(tradeLogParams);

        // Mock查询结果为空
        when(unifyOperationLogMapper.selectByExampleWithBLOBs(any())).thenReturn(Collections.emptyList());

        // 执行测试方法
        PageResp<MgrLogBo> result = logService.getLogList(logListBo);

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.getTotal());
        assertEquals(0, result.getTotalPage());
        assertEquals(1, result.getPageNum());
        assertNotNull(result.getData());
        assertTrue(result.getData().isEmpty());

        // 验证交互
        verify(validator).validate(logListBo);
        verify(modelMapper).map(logListBo, TradeLogParams.class);
        verify(unifyOperationLogMapper).selectByExampleWithBLOBs(any());
    }

    @Test
    public void testGetLogList_WithValidatorException() {
        // 配置Mock行为 - 验证失败抛出异常
        RuntimeException exception = new RuntimeException("Validation failed");
        doThrow(exception).when(validator).validate(logListBo);

        // 执行测试方法并验证异常
        Exception actualException = assertThrows(RuntimeException.class, () -> {
            logService.getLogList(logListBo);
        });

        // 验证异常
        assertEquals("Validation failed", actualException.getMessage());

        // 验证交互
        verify(validator).validate(logListBo);
        verifyNoMoreInteractions(modelMapper, tradeLogService, unifyOperationLogMapper);
    }

    @Test
    public void testGetLogList_WithEmptyBizNo() {
        // 准备测试数据 - bizNo为空
        logListBo.setBizNo("");

        // 配置Mock行为
        doNothing().when(validator).validate(logListBo);
        when(modelMapper.map(logListBo, TradeLogParams.class)).thenReturn(tradeLogParams);

        // 执行测试方法
        logService.getLogList(logListBo);

        // 验证交互
        verify(validator).validate(logListBo);
        verify(modelMapper).map(logListBo, TradeLogParams.class);
    }

    @Test
    public void testGetLogList_WithEmptyBizType() {
        // 准备测试数据 - bizType为空
        logListBo.setBizType("");

        // 配置Mock行为
        doNothing().when(validator).validate(logListBo);
        when(modelMapper.map(logListBo, TradeLogParams.class)).thenReturn(tradeLogParams);

        // 执行测试方法
        logService.getLogList(logListBo);

        // 验证交互
        verify(validator).validate(logListBo);
        verify(modelMapper).map(logListBo, TradeLogParams.class);
    }

    @Test
    public void testGetLogList_WithRemarkJsonParsingError() {
        // 准备测试数据 - remark格式错误
        TradeLog invalidTradeLog = new TradeLog();
        invalidTradeLog.setAction("testAction");
        invalidTradeLog.setRemark("invalid json format");

        // 配置Mock行为
        doNothing().when(validator).validate(logListBo);
        when(modelMapper.map(logListBo, TradeLogParams.class)).thenReturn(tradeLogParams);

        // Mock查询结果
        UnifyOperationLogWithBLOBs logWithBLOBs = new UnifyOperationLogWithBLOBs();
        when(unifyOperationLogMapper.selectByExampleWithBLOBs(any())).thenReturn(Collections.singletonList(logWithBLOBs));
        when(modelMapper.map(logWithBLOBs, TradeLog.class)).thenReturn(invalidTradeLog);

        // 执行测试方法并验证异常
        Exception exception = assertThrows(Exception.class, () -> {
            logService.getLogList(logListBo);
        });

        // 验证交互
        verify(validator).validate(logListBo);
        verify(modelMapper).map(logListBo, TradeLogParams.class);
        verify(unifyOperationLogMapper).selectByExampleWithBLOBs(any());
    }
}
