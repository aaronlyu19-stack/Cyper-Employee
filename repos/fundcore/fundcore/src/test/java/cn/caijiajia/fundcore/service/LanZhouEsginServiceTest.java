package cn.caijiajia.fundcore.service;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 兰州银行签章Service单元测试
 */
public class LanZhouEsginServiceTest extends BaseMockTest {

    @InjectMocks
    private LanZhouEsginService lanZhouEsginService;

    @Mock
    private ContractLogService contractLogService;

    @Mock
    private ContractSignLogService contractSignLogService;

    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 测试场景：协议不存在，签章失败，不写签章记录
     */
    @Test
    public void testRealtimeSign_contractNotExist() {
        Mockito.when(contractLogService.queryContractLog("ORDER_001", "lzbank.jkht"))
                .thenReturn(null);

        boolean result = lanZhouEsginService.realtimeSign("ORDER_001");

        Assert.assertFalse(result);
        Mockito.verify(contractSignLogService, Mockito.never()).insertSelective(any());
    }

    /**
     * 测试场景：协议存在但S3路径为空，签章失败，不写签章记录
     */
    @Test
    public void testRealtimeSign_s3PathNull() {
        ContractLog contractLog = new ContractLog();
        contractLog.setS3Path(null);
        Mockito.when(contractLogService.queryContractLog("ORDER_001", "lzbank.jkht"))
                .thenReturn(contractLog);

        boolean result = lanZhouEsginService.realtimeSign("ORDER_001");

        Assert.assertFalse(result);
        Mockito.verify(contractSignLogService, Mockito.never()).insertSelective(any());
    }

    /**
     * 测试场景：签章成功，首次插入签章记录
     */
    @Test
    public void testRealtimeSign_success() {
        ContractLog contractLog = new ContractLog();
        contractLog.setS3Path("/path/to/contract.pdf");
        Mockito.when(contractLogService.queryContractLog("ORDER_001", "lzbank.jkht"))
                .thenReturn(contractLog);
        Mockito.when(contractSignLogService.selectByStageOrderNoAndTemplateCode("ORDER_001", "lzbank.jkht"))
                .thenReturn(Collections.emptyList());

        CommonResult commonResult = new CommonResult();
        commonResult.setStatus(StatusEnum.SUCCESS);
        Mockito.when(fundGatewayAdaptor.sendMsg(
                eq("LANZHOUBANK"),
                eq(TransCodeEnum.CONTRACT_RECHARGE),
                anyString(),
                eq(CommonResult.class))
        ).thenReturn(commonResult);

        boolean result = lanZhouEsginService.realtimeSign("ORDER_001");

        Assert.assertTrue(result);
        Mockito.verify(contractSignLogService).insertSelective(any());
    }

    /**
     * 测试场景：签章成功，已有记录则更新
     */
    @Test
    public void testRealtimeSign_success_updateExist() {
        ContractLog contractLog = new ContractLog();
        contractLog.setS3Path("/path/to/contract.pdf");
        Mockito.when(contractLogService.queryContractLog("ORDER_001", "lzbank.jkht"))
                .thenReturn(contractLog);

        ContractSignLog existLog = new ContractSignLog();
        existLog.setStageOrderNo("ORDER_001");
        Mockito.when(contractSignLogService.selectByStageOrderNoAndTemplateCode("ORDER_001", "lzbank.jkht"))
                .thenReturn(Lists.newArrayList(existLog));

        CommonResult commonResult = new CommonResult();
        commonResult.setStatus(StatusEnum.SUCCESS);
        Mockito.when(fundGatewayAdaptor.sendMsg(
                eq("LANZHOUBANK"),
                eq(TransCodeEnum.CONTRACT_RECHARGE),
                anyString(),
                eq(CommonResult.class))
        ).thenReturn(commonResult);

        boolean result = lanZhouEsginService.realtimeSign("ORDER_001");

        Assert.assertTrue(result);
        Mockito.verify(contractSignLogService, Mockito.never()).insertSelective(any());
        Mockito.verify(contractSignLogService).updateSignLogByOrderNoAndType(any(), eq("ORDER_001"), eq("lzbank.jkht"));
    }

    /**
     * 测试场景：签章返回失败，不写签章记录
     */
    @Test
    public void testRealtimeSign_returnFail() {
        ContractLog contractLog = new ContractLog();
        contractLog.setS3Path("/path/to/contract.pdf");
        Mockito.when(contractLogService.queryContractLog("ORDER_001", "lzbank.jkht"))
                .thenReturn(contractLog);

        CommonResult commonResult = new CommonResult();
        commonResult.setStatus(StatusEnum.FAIL);
        Mockito.when(fundGatewayAdaptor.sendMsg(
                eq("LANZHOUBANK"),
                eq(TransCodeEnum.CONTRACT_RECHARGE),
                anyString(),
                eq(CommonResult.class))
        ).thenReturn(commonResult);

        boolean result = lanZhouEsginService.realtimeSign("ORDER_001");

        Assert.assertFalse(result);
        Mockito.verify(contractSignLogService, Mockito.never()).insertSelective(any());
    }

    /**
     * 测试场景：签章返回null，不写签章记录
     */
    @Test
    public void testRealtimeSign_returnNull() {
        ContractLog contractLog = new ContractLog();
        contractLog.setS3Path("/path/to/contract.pdf");
        Mockito.when(contractLogService.queryContractLog("ORDER_001", "lzbank.jkht"))
                .thenReturn(contractLog);

        Mockito.when(fundGatewayAdaptor.sendMsg(
                eq("LANZHOUBANK"),
                eq(TransCodeEnum.CONTRACT_RECHARGE),
                anyString(),
                eq(CommonResult.class))
        ).thenReturn(null);

        boolean result = lanZhouEsginService.realtimeSign("ORDER_001");

        Assert.assertFalse(result);
        Mockito.verify(contractSignLogService, Mockito.never()).insertSelective(any());
    }

    /**
     * 测试场景：签章接口异常，不写签章记录
     */
    @Test
    public void testRealtimeSign_exception() {
        ContractLog contractLog = new ContractLog();
        contractLog.setS3Path("/path/to/contract.pdf");
        Mockito.when(contractLogService.queryContractLog("ORDER_001", "lzbank.jkht"))
                .thenReturn(contractLog);

        Mockito.when(fundGatewayAdaptor.sendMsg(
                eq("LANZHOUBANK"),
                eq(TransCodeEnum.CONTRACT_RECHARGE),
                anyString(),
                eq(CommonResult.class))
        ).thenThrow(new RuntimeException("Connection timeout"));

        boolean result = lanZhouEsginService.realtimeSign("ORDER_001");

        Assert.assertFalse(result);
        Mockito.verify(contractSignLogService, Mockito.never()).insertSelective(any());
    }
}
