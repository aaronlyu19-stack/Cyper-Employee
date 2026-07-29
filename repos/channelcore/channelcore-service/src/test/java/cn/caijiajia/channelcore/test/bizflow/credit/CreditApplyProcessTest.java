package cn.caijiajia.channelcore.test.bizflow.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImpl;
import cn.caijiajia.channelcore.service.processor.bizflow.credit.CreditApplyProcess;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-11 11:36:37
*/
@Ignore
public class CreditApplyProcessTest extends PowerMockBaseTest {
@InjectMocks
private CreditApplyProcess creditApplyProcess;

    @Mock
    private CreditApplyServiceImpl creditApplyServiceImpl;
    @Test
    public void doProcessing() throws Exception {
        when(creditApplyServiceImpl,"creditApply",any(),any(),any(),any()).thenReturn(new ApplyResp());
        Map<String,Object> facts= Maps.newHashMap();
        ProcessInfo processInfo=new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext context=BizflowProcessContext.builder().processInfo(processInfo).build();
        creditApplyProcess.doProcessing(context,new BizContext());
    }
}

