package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.SensitiveCusMobWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.SensitiveCusMob;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.defaults.impl.AccessLogServiceImpl;
import cn.caijiajia.channelcore.service.defaults.impl.UserApplyServiceImpl;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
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
 * @date 2023/12/6 17:51
 */
@Ignore
public class CheckUserAccessTest {

    @Mock
    private CreditQueryServiceImpl creditQueryService;

    @Mock
    private UserApplyServiceImpl userApplyService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private AccessLogServiceImpl accessLogService;

    @InjectMocks
    private CheckUserAccess checkUserAccess;

    @Mock
    private FlowNodeUtils flowNodeUtils;

    @Mock
    private SensitiveCusMobWrapMapper sensitiveCusMobWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        List<UserApply> userApplyList = new ArrayList<>();
        UserApply userApply = new UserApply();
        userApply.setUid("uid");
        userApplyList.add(userApply);

        Mockito.when(creditQueryService.queryUserApplyByCuid(Mockito.any(), Mockito.any())).thenReturn(userApplyList);
        Mockito.when(userApplyService.checkUserApplyAssetAccountExpired(Mockito.any())).thenReturn(false);
        Mockito.when(userApplyService.checkUserApplyDenied(Mockito.any())).thenReturn(false);
    }

    @Test
    public void process() {
        // Arrange
        BizContext bizContext = new BizContext();
        AccessInBo accessInBo = new AccessInBo();
        accessInBo.setChannel("channel");
        accessInBo.setUserId("cuid");
        accessInBo.setMd5("md5");
        accessInBo.setMobileMd5("mobileMd5");
        bizContext.setAccessInBo(accessInBo);

        // Mock input
        Map<String,Object> facts= Maps.newHashMap();

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        ProcessContext<BizContext> processContext = BizflowProcessContext.builder().processInfo(processInfo).build();

        // Act
        ProcessResult result = checkUserAccess.process(processContext, bizContext);



        Mockito.when(configsUtil.checkSensitive())
                .thenAnswer(invocationOnMock -> {
                    return true;
                });
        result = checkUserAccess.process(processContext, bizContext);

    }

    @Test
    public void judgeRejectAccessRepeat(){

        // Arrange
        BizContext bizContext = new BizContext();
        AccessInBo accessInBo = new AccessInBo();
        accessInBo.setChannel("channel");
        accessInBo.setUserId("cuid");
        accessInBo.setMd5("md5");
        accessInBo.setMobileMd5("mobileMd5");
        bizContext.setAccessInBo(accessInBo);

        // Mock input
        Map<String,Object> facts= Maps.newHashMap();

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        ProcessContext<BizContext> processContext = BizflowProcessContext.builder().processInfo(processInfo).build();


        Mockito.when(accessLogService.judgeRejectAccessRepeat(accessInBo.getMd5(),accessInBo.getChannel()))
                .thenAnswer(invocationOnMock -> {
                    return true;
                });
        ProcessResult result = checkUserAccess.process(processContext, bizContext);
    }

    @Test
    public void checkSensitive(){
        // Arrange
        BizContext bizContext = new BizContext();
        AccessInBo accessInBo = new AccessInBo();
        accessInBo.setChannel("channel");
        accessInBo.setUserId("cuid");
        accessInBo.setMd5("md5");
        accessInBo.setMobileMd5("mobileMd5");
        bizContext.setAccessInBo(accessInBo);

        // Mock input
        Map<String,Object> facts= Maps.newHashMap();

        ProcessInfo processInfo = new ProcessInfo<>();
        processInfo.setFacts(facts);

        ProcessContext<BizContext> processContext = BizflowProcessContext.builder().processInfo(processInfo).build();


        Mockito.when(configsUtil.checkSensitive())
                .thenAnswer(invocationOnMock -> {
                    return true;
                });

        Mockito.when(sensitiveCusMobWrapMapper.queryByMobMd5(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    SensitiveCusMob sensitiveCusMob = new SensitiveCusMob();
                    return sensitiveCusMob;
                });

        ProcessResult result = checkUserAccess.process(processContext, bizContext);
    }

}