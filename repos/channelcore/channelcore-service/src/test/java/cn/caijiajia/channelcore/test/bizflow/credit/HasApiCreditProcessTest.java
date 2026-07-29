package cn.caijiajia.channelcore.test.bizflow.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessRequest;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImpl;
import cn.caijiajia.channelcore.service.processor.bizflow.credit.HasApiCreditProcess;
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
public class HasApiCreditProcessTest extends PowerMockBaseTest {
@InjectMocks
private HasApiCreditProcess hasApiCreditProcess;

    @Mock
    private CreditApplyServiceImpl creditApplyServiceImpl;
    @Test
    public void doProcessing() throws Exception {
        when(creditApplyServiceImpl,"hasApiCredit",any()).thenReturn(true);
        Map<String,Object> facts=Maps.newHashMap();
        ProcessInfo processInfo=new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext context=BizflowProcessContext.builder().processInfo(processInfo).build();
        hasApiCreditProcess.doProcessing(context,new BizContext());
    }
}

