package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.consts.StrategyConstants;
import cn.caijiajia.channelcore.service.defaults.impl.AccessLogServiceImpl;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 10:12
 */
@Ignore
public class HandlerAccessStrategyTest {

    @InjectMocks
    private HandlerAccessStrategy handlerAccessStrategy;

    @Mock
    private AccessLogServiceImpl accessLogServicec;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void process() {
        List<AccessStrategyOutBo.AccessMode> accessModeList = new ArrayList<>();
        // Add some AccessMode objects to the accessModeList
        Map<String,Object> facts= Maps.newHashMap();
        facts.put("md5Value","md5Value");
        facts.put(StrategyConstants.ACCESS_STRATEGY_RESULT,accessModeList);

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        ProcessContext<BizContext> processContext = BizflowProcessContext.builder().processInfo(processInfo).build();

        BizContext bizContext = new BizContext();
        AccessInBo accessInBo = new AccessInBo();
        accessInBo.setMd5("md5Value");
        bizContext.setAccessInBo(accessInBo);

        ProcessResult result = handlerAccessStrategy.process(processContext, bizContext);

    }

    @Test
    public void exceptionCaught() {
        // Arrange
        AccessInBo accessInBoMock = new AccessInBo();
        String accessExtinfo = "{}";
        accessInBoMock.setAccessExtinfo(accessExtinfo);
        accessInBoMock.setAccessStep(AccessStepEnum.ACCESS);
        String errorMsg = "System Error";

        // Arrange
        Map<String,Object> facts= Maps.newHashMap();

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        // Create a ProcessContext object with an accessType of "CLOSE"
        ProcessContext processContext = BizflowProcessContext.builder().processInfo(processInfo).build();

        BizContext bizContext = new BizContext();
        bizContext.setAccessInBo(accessInBoMock);

        // Act
        ProcessResult result = handlerAccessStrategy.exceptionCaught(processContext, bizContext, new Exception());

    }
}