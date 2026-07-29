package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.common.AccessStrategyReduceConfig;
import cn.caijiajia.channelcore.service.common.access.AccessStrategyService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 17:22
 */
@Ignore
public class AccessFrontTest {

    @Mock
    private FactsUtils factsUtils;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private AccessStrategyService accessStrategyService;

    @InjectMocks
    private AccessFront accessFront;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void process() {
        // 准备测试数据
        Map<String,Object> facts= Maps.newHashMap();
        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();
        BizContext bizContext = new BizContext();
        AccessInBo accessInBo = new AccessInBo();
        bizContext.setAccessInBo(accessInBo);

        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(true);

        ChannelConfig channelConfig = new ChannelConfig();
        AccessConfig accessConfig = new AccessConfig();
        accessConfig.setAccessStrategy(true);
        channelConfig.setAccessConfig(accessConfig);

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.anyString())).thenReturn(channelConfig);
        Mockito.when(configsUtil.getChannelStrategyGrayConfig(Mockito.anyString(), Mockito.anyString())).thenReturn(new AccessStrategyReduceConfig());
        Mockito.when(accessStrategyService.getAssessZeroFuseTotal(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn("assessZeroFuseTotal");
        Mockito.when(accessStrategyService.getAssessSixFuseTotal(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn("assessSixFuseTotal");

        // 调用被测试的方法
        ProcessResult result = accessFront.process(processContext, bizContext);

    }

    @Test
    public void exceptionCaught() {
    }
}