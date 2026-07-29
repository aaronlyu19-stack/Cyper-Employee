package cn.caijiajia.fundcore.service.pipeline.v2.bizsupport;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * @author 胡彪
 * @date 2020-07-14
 */
public class ToLendPreBizSupportProcessTest extends BaseMockTest {
    @InjectMocks
    private ToLendPreBizSupportProcess toLendPreBizSupportProcess;

    @Test
    public void testDoProcess1() {
        BizflowProcessContext context = BizflowProcessContext.builder().build();
        LendTransBo lendTransBo = LendTransBo.builder()
                .lendProcess(LendProcessParam.builder().build())
                .build();

        ProcessResult processResult = toLendPreBizSupportProcess.doProcess(context, lendTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(lendTransBo.getBizSupport(), BizSupportEnum.LEND_PRE);

    }
}
