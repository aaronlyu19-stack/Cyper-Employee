package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 10:01
 */
@Ignore
public class CheckAccessTypeTest {

    @Mock
    private ConfigsUtil configsUtil;

    @InjectMocks
    private CheckAccessType checkAccessType;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

    }

    @Test
    public void process() {
        // Arrange
        AccessInBo accessInBo = new AccessInBo();
        accessInBo.setChannel("channel1");
        accessInBo.setProductId("productId1");

        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setAccessConfig(new AccessConfig());

        List<String> accessTypeList = new ArrayList<>();
        accessTypeList.add("accessType1");
        channelConfig.getAccessConfig().setAccessTypeList(accessTypeList);


        Mockito.when(configsUtil.fetchChannelConfigGray(accessInBo.getChannel())).thenReturn(channelConfig);

        BizContext bizContext = new BizContext();
        bizContext.setAccessInBo(accessInBo);

        accessTypeList.add("CLOSE");

        Map<String,Object> facts= Maps.newHashMap();
        facts.put(BizFact.ACCESS_TYPE.getCode(),accessTypeList);

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        // Create a ProcessContext object with an accessType of "CLOSE"
        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();

        // Act
        ProcessResult result = checkAccessType.process(processContext,bizContext);


    }

    @Test
    public void exceptionCaught() {
        // Arrange
        Map<String,Object> facts= Maps.newHashMap();

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        // Create a ProcessContext object with an accessType of "CLOSE"
        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();

        BizContext bizContext = new BizContext();

        // Act
        ProcessResult result = checkAccessType.exceptionCaught(processContext, bizContext, new Exception());


    }
}