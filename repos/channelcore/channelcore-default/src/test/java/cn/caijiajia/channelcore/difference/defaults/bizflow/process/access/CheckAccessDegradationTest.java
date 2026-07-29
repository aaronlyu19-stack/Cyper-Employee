package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.consts.BizFact;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 9:55
 */
@Ignore
public class CheckAccessDegradationTest {

    @InjectMocks
    private CheckAccessDegradation checkAccessDegradation;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void process() {
        // Create a BizContext object with an AccessInBo object
        BizContext bizContext = new BizContext();
        AccessInBo accessInBo = new AccessInBo();
        bizContext.setAccessInBo(accessInBo);

        List<String> accessTypeList = new ArrayList<>();
        accessTypeList.add("CLOSE");

        Map<String,Object> facts= Maps.newHashMap();
        facts.put(BizFact.ACCESS_TYPE.getCode(),accessTypeList);

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        // Create a ProcessContext object with an accessType of "CLOSE"
        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();


        // Call the process method
        ProcessResult result = checkAccessDegradation.process(processContext,bizContext );

    }
}