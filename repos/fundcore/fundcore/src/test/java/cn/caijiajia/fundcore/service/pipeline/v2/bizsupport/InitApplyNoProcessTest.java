package cn.caijiajia.fundcore.service.pipeline.v2.bizsupport;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

/**
 * @author 胡彪
 * @date 2020-07-09
 */
public class InitApplyNoProcessTest extends BaseMockTest {
    @InjectMocks
    private InitApplyNoProcess initApplyNoProcess;
    @Mock
    private SequenceUtil sequenceUtil;

    @Test
    public void testDoProcessCredit() {
        Mockito.doReturn("1").when(sequenceUtil).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        LendForm lendForm = LendForm.builder().build();
        lendForm.setBank("XISHBANK");
        BizflowProcessContext context = BizflowProcessContext.builder().build();
        LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm)
                .bizSupport(BizSupportEnum.CREDIT)
                .lendProcess(LendProcessParam.builder().build())
                .build();
        ProcessResult processResult = initApplyNoProcess.doProcess(context, lendTransBo);
        Assert.assertEquals(lendTransBo.getLendProcess().getCreditApplyNo(), "1");
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Mockito.verify(sequenceUtil, Mockito.times(1)).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
    }


    @Test
    public void testDoProcessLend() {
        Mockito.doReturn("").when(sequenceUtil).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
        LendForm lendForm = LendForm.builder().build();
        lendForm.setBank("XISHBANK");
        BizflowProcessContext context = BizflowProcessContext.builder().build();
        LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm)
                .bizSupport(BizSupportEnum.LEND)
                .lendProcess(LendProcessParam.builder().build())
                .build();
        ProcessResult processResult = initApplyNoProcess.doProcess(context, lendTransBo);
        Assert.assertEquals(lendTransBo.getLendProcess().getApplyNo(),"");
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.PAUSED);
        Mockito.verify(sequenceUtil, Mockito.times(1)).getSeqNo(Mockito.anyString(), Mockito.any(BizSupportEnum.class));
    }

    @Test(expected = CjjServerException.class)
    public void testDoProcessException() {
        LendForm lendForm = LendForm.builder().build();
        lendForm.setBank("XISHBANK");
        BizflowProcessContext context = BizflowProcessContext.builder().build();
        LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm)
                .bizSupport(BizSupportEnum.LPR_QUERY)
                .lendProcess(LendProcessParam.builder().build())
                .build();
        ProcessResult processResult = initApplyNoProcess.doProcess(context, lendTransBo);
    }
}
