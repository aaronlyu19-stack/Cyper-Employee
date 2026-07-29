package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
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
 * @date 2023/12/7 10:36
 */
@Ignore
public class SaveAccessLogTest {
    @InjectMocks
    private SaveAccessLog saveAccessLog;
    @Mock
    private AccessLogServiceImpl accessLogService;
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void process() {

        Mockito.when(accessLogService.saveAccessLog(Mockito.anyList(), Mockito.any(), Mockito.anyBoolean(),
                Mockito.anyString(), Mockito.anyString())).thenReturn(null);

        List<String> accessTypeList = new ArrayList<>();
        accessTypeList.add("type1");
        accessTypeList.add("type2");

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

        saveAccessLog.process(processContext, bizContext);

    }
}