package cn.caijiajia.feecalculator.service.log;

import cn.caijiajia.feecalculator.common.bo.config.LogMonitorConfigBo;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import com.google.common.collect.ImmutableMap;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.stubbing.Answer;

public class LogMonitorServiceTest extends CommonBaseTest {

    @InjectMocks
    private LogMonitorService logMonitorService;
    @Spy
    private Configs configs;

    public void initData(){
        Mockito.when(configs.getLogMonitorConfig())
                .thenAnswer((Answer<LogMonitorConfigBo>) invocationOnMock -> LogMonitorConfigBo.builder()
                        .monitorModeMap(ImmutableMap.of(LogMonitorKeyEnum.REPAY_PLAN_NO_CONTINUOUS.getKey(),"CHECK"))
                        .build());
    }

    @Test
    public void logMonitor() {
        logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_PLAN_NO_CONTINUOUS);
        logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_PLAN_NO_CONTINUOUS,"TEST");
        logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_PLAN_NO_CONTINUOUS,"TEST",new LoanTrialBo());
    }

}