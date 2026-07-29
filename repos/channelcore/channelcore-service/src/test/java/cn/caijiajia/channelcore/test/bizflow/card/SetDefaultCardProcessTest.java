package cn.caijiajia.channelcore.test.bizflow.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.processor.bizflow.card.SetDefaultCardProcess;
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
public class SetDefaultCardProcessTest extends PowerMockBaseTest {
@InjectMocks
private SetDefaultCardProcess setDefaultCardProcess;

    @Mock
    private IBindCardService iBindCardService;
    @Test
    public void doProcessing() throws Exception {
        when(iBindCardService,"setDefaultCard",any(),any(),any()).thenReturn(true);
        Map<String,Object> facts=Maps.newHashMap();
        ProcessInfo processInfo=new ProcessInfo<>();
        BindCardInBo bindCardInBo =new BindCardInBo();
        facts.put("bindCardInBo",bindCardInBo);

        processInfo.setFacts(facts);
        ProcessContext context=BizflowProcessContext.builder().processInfo(processInfo).build();
        setDefaultCardProcess.doProcessing(context,new BizContext());
    }
}

