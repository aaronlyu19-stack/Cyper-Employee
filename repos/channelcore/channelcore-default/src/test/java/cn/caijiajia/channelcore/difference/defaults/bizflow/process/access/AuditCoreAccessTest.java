package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.access.impl.AuditCoreAccessServiceImpl;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 17:43
 */
@Ignore
public class AuditCoreAccessTest {

    @Mock
    private FactsUtils factsUtils;

    @InjectMocks
    private AuditCoreAccessServiceImpl auditCoreAccessService;

    @InjectMocks
    private AuditCoreAccess auditCoreAccess;
    @Mock
    private Configs configs;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void process() {
        List<String> accessTypeList = Arrays.asList("AUDIT_CORE");
        // Mock input
        Map<String,Object> facts= Maps.newHashMap();
        facts.put(BizFact.ACCESS_TYPE.getCode(),accessTypeList);

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);
        ProcessContext<BizContext> processContext = BizflowProcessContext.builder().processInfo(processInfo).build();
        BizContext bizContext = new BizContext();
        AccessInBo accessInBo = new AccessInBo();
        bizContext.setAccessInBo(accessInBo);


        // Mock behavior of auditCoreAccessService.access()
        Mockito.when(auditCoreAccessService.access(Mockito.any())).thenReturn(true);

        // Call the method to be tested
        ProcessResult result = auditCoreAccess.process(processContext, bizContext);

    }

    @Test
    public void testAuditCoreAccess() {
        List<String> accessTypeList = Arrays.asList("AUDIT_CORE");
        // Mock input
        Map<String,Object> facts= Maps.newHashMap();
        facts.put(BizFact.ACCESS_TYPE.getCode(),accessTypeList);

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);
        AccessInBo accessInBo = new AccessInBo();
        accessInBo.setChannel("DXM");
        Mockito.when(configs.getChannelcoreChannelLightAccess()).thenReturn(Maps.newHashMap());

        // Call the method to be tested
        auditCoreAccessService.access(accessInBo);

    }
}