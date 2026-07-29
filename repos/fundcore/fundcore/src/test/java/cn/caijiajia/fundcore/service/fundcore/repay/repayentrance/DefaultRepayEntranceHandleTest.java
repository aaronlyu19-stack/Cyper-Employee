package cn.caijiajia.fundcore.service.fundcore.repay.repayentrance;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 胡彪
 * @date 2020-07-13
 */
public class DefaultRepayEntranceHandleTest extends BaseMockTest {

    @InjectMocks
    private DefaultRepayEntranceHandle defaultRepayEntranceHandle;
    @Mock
    private SequenceUtil sequenceUtil;

    @Test
    public void testTypeIsNull() {
        Mockito.doReturn("1").when(sequenceUtil).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        TransLog transLog = new TransLog();
        transLog.setBizSerial("1");
        Mockito.doReturn(transLog).when(transLogService).findTransLogByBizSerial(Mockito.anyString());
        Mockito.doNothing().when(transLogService).updateTransLogByBizSerial(Mockito.any(TransLog.class), Mockito.anyString());
        Mockito.doReturn(new StageOrder()).when(stageOrderService).getStageOrderByStageOrderNo(Mockito.anyString());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("SRCBANK")
                .bizSerial("2")
                .repayReq(RepayReq.builder().repayTypeEnum(null).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();
        ProcessResult handle = defaultRepayEntranceHandle.handle(context, repayTransBo);
        Assert.assertEquals(handle.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Mockito.verify(sequenceUtil, Mockito.times(1)).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        Mockito.verify(transLogService, Mockito.times(1)).findTransLogByBizSerial(Mockito.anyString());
        Mockito.verify(transLogService, Mockito.times(1)).updateTransLogByBizSerial(Mockito.any(TransLog.class), Mockito.anyString());
        Mockito.verify(stageOrderService, Mockito.times(1)).getStageOrderByStageOrderNo(Mockito.anyString());

    }

    @Test
    public void testRepayNoIsNull() {
        Mockito.doReturn("").when(sequenceUtil).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        TransLog transLog = new TransLog();
        transLog.setBizSerial("1");
        Mockito.doReturn(transLog).when(transLogService).findTransLogByBizSerial(Mockito.anyString());
        Mockito.doReturn(new StageOrder()).when(stageOrderService).getStageOrderByStageOrderNo(Mockito.anyString());


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("SRCBANK")
                .bizSerial("2")
                .repayReq(RepayReq.builder().repayTypeEnum(RepayTypeEnum.OFFLINE).bizSerial("2").stagePlans(Lists.newArrayList(RepayReq.StagePlanBo.builder().stageOrderNo("1").build())).build())
                .dataJson(new JSONObject())
                .stageNoList(Lists.newArrayList(1, 2))
                .build();
        ProcessResult handle = defaultRepayEntranceHandle.handle(context, repayTransBo);
        Assert.assertEquals(handle.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertTrue(repayTransBo.getDataJson().containsKey("isOffRepay"));
        Mockito.verify(sequenceUtil, Mockito.times(1)).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        Mockito.verify(transLogService, Mockito.times(0)).updateTransLogByBizSerial(Mockito.any(TransLog.class), Mockito.anyString());
        Mockito.verify(stageOrderService, Mockito.times(1)).getStageOrderByStageOrderNo(Mockito.anyString());
    }
}
