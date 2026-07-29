package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.repayentrance.DefaultRepayEntranceHandle;
import cn.caijiajia.fundcore.service.fundcore.repay.repayentrance.XishbankRepayEntranceHandle;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * @author 胡彪
 * @date 2020-07-13
 */
public class RepayEntranceV2ProcessTest extends BaseMockTest {

    @InjectMocks
    private RepayEntranceV2Process repayEntranceV2Process;

    @Mock
    private DefaultRepayEntranceHandle defaultRepayEntranceHandle;
    @Mock
    private XishbankRepayEntranceHandle xishbankRepayEntranceHandle;

    @Test
    public void testDefault() throws Exception{
        Field field = repayEntranceV2Process.getClass().getDeclaredField("repayEntranceHandles");
        field.setAccessible(true);
        field.set(repayEntranceV2Process,Lists.newArrayList(defaultRepayEntranceHandle,xishbankRepayEntranceHandle));

        Mockito.doReturn(AbstractBizFlowProcess.createSuccessProcessResult()).when(defaultRepayEntranceHandle).handle(Mockito.any(BizflowProcessContext.class),Mockito.any(RepayTransBo.class));
        BizflowProcessContext context = BizflowProcessContext.builder().build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("SRCBANK").bizSerial("2").stageNoList(Lists.newArrayList(1, 2)).build();
        ProcessResult processResult = repayEntranceV2Process.doProcess(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Mockito.verify(defaultRepayEntranceHandle,Mockito.times(1)).handle(Mockito.any(BizflowProcessContext.class),Mockito.any(RepayTransBo.class));
    }

    @Test
    public void testNotDefault() throws Exception{

        Field field = repayEntranceV2Process.getClass().getDeclaredField("repayEntranceHandles");
        field.setAccessible(true);
        field.set(repayEntranceV2Process,Lists.newArrayList(defaultRepayEntranceHandle,xishbankRepayEntranceHandle));
        Mockito.doReturn(AbstractBizFlowProcess.createSuccessProcessResult()).when(xishbankRepayEntranceHandle).handle(Mockito.any(BizflowProcessContext.class),Mockito.any(RepayTransBo.class));
        BizflowProcessContext context = BizflowProcessContext.builder().build();
        RepayTransBo repayTransBo = RepayTransBo.builder().bank("XISHBANK").bizSerial("2").stageNoList(Lists.newArrayList(1, 2)).build();
        ProcessResult processResult = repayEntranceV2Process.doProcess(context, repayTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Mockito.verify(xishbankRepayEntranceHandle,Mockito.times(1)).handle(Mockito.any(BizflowProcessContext.class),Mockito.any(RepayTransBo.class));
    }


}
