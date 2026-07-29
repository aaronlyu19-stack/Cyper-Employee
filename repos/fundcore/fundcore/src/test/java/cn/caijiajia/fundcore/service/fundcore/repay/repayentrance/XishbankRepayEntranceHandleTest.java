package cn.caijiajia.fundcore.service.fundcore.repay.repayentrance;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

/**
 * @author 胡彪
 * @date 2020-07-13
 */
public class XishbankRepayEntranceHandleTest extends BaseMockTest {

    @InjectMocks
    private XishbankRepayEntranceHandle xishbankRepayEntranceHandle;
    @Mock
    private SequenceUtil sequenceUtil;

    @Test
    public void testHandleNotTransLog() {
        Mockito.doReturn("1").when(sequenceUtil).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        Mockito.doReturn(null).when(transLogService).selectTransLogByBizSerial(Mockito.anyString());
        Mockito.doNothing().when(transLogService).insertTransLog(Mockito.any(TransLog.class));


        BizflowProcessContext context = BizflowProcessContext.builder().build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBAK").bizSerial("2").stageNoList(Lists.newArrayList(1, 2)).build();


        ProcessResult handle = xishbankRepayEntranceHandle.handle(context, repayTransBo);
        Assert.assertEquals(handle.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(repayTransBo.getRepayApplyNo(), "1");
        Mockito.verify(sequenceUtil, Mockito.times(1)).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        Mockito.verify(transLogService, Mockito.times(1)).selectTransLogByBizSerial(Mockito.anyString());
        Mockito.verify(transLogService, Mockito.times(1)).insertTransLog(Mockito.any(TransLog.class));
    }


    @Test
    public void testHandleHasTransLog() {
        Mockito.doReturn("2").when(sequenceUtil).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        Mockito.doReturn(new TransLog()).when(transLogService).selectTransLogByBizSerial(Mockito.anyString());
        Mockito.doNothing().when(transLogService).updateTransLogByBizSerial(Mockito.any(TransLog.class), Mockito.anyString());

        BizflowProcessContext context = BizflowProcessContext.builder().build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBAK").bizSerial("2").stageNoList(Lists.newArrayList(1, 2)).build();
        ProcessResult handle = xishbankRepayEntranceHandle.handle(context, repayTransBo);

        Assert.assertEquals(handle.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(repayTransBo.getRepayApplyNo(), "2");
        Mockito.verify(sequenceUtil, Mockito.times(1)).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        Mockito.verify(transLogService, Mockito.times(1)).selectTransLogByBizSerial(Mockito.anyString());
        Mockito.verify(transLogService, Mockito.times(1)).updateTransLogByBizSerial(Mockito.any(TransLog.class), Mockito.anyString());
    }
}
