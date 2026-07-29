package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.access.impl.HeavyAccessServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.defaults.impl.AccessLogServiceImpl;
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
 * @date 2023/12/7 10:19
 */
@Ignore
public class HeavyAccessTest {

    @Mock
    private AccessLogServiceImpl accessLogServicec;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private HeavyAccessServiceImpl heavyAccessServiceMock;

    @InjectMocks
    private HeavyAccess heavyAccess;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void process() {
        // Arrange
        List<String> accessTypeList = new ArrayList<>();
        accessTypeList.add("heavyAccess");
        Mockito.when(configsUtil.commonInGray(Mockito.any(), Mockito.anyString(), Mockito.anyString())).thenReturn(true);

        Map<String,Object> facts= Maps.newHashMap();
        facts.put("md5Value","md5Value");
        facts.put(BizFact.ACCESS_TYPE.getCode(),accessTypeList);

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        ProcessContext<BizContext> processContext = BizflowProcessContext.builder().processInfo(processInfo).build();

        BizContext bizContext = new BizContext();
        AccessInBo accessInBo = new AccessInBo();
        accessInBo.setMd5("md5Value");
        bizContext.setAccessInBo(accessInBo);

        // Act
        ProcessResult result = heavyAccess.process(processContext, bizContext);


    }

    @Test
    public void exceptionCaught() {

        List<String> accessTypeList = new ArrayList<>();
        accessTypeList.add("heavyAccess");

        Map<String,Object> facts= Maps.newHashMap();
        facts.put("md5Value","md5Value");
        facts.put(BizFact.ACCESS_TYPE.getCode(),accessTypeList);

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        ProcessContext<BizContext> processContext = BizflowProcessContext.builder().processInfo(processInfo).build();

        BizContext bizContext = new BizContext();
        AccessInBo accessInBo = new AccessInBo();
        accessInBo.setMd5("md5Value");
        bizContext.setAccessInBo(accessInBo);
        // Act
        heavyAccess.exceptionCaught(processContext, bizContext, new Exception());


    }
}