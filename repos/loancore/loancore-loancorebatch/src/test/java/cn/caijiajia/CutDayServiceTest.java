package cn.caijiajia;

import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.loancorebatch.CutDayService;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.springbatch.ext.JobExecutionService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

/**
 * @author zfl
 * @date 2024/12/10 16:35
 */
public class CutDayServiceTest extends BaseTest {
    @InjectMocks
    private CutDayService cutDayService;
    @Mock
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Mock
    private JobExecutionService jobExecutionService;

    public void initData() {
        ReflectionTestUtils.setField(cutDayService, "dailyPodSize", "2");
        ReflectionTestUtils.setField(cutDayService, "graceSeconds", "0");
        ReflectionTestUtils.setField(cutDayService, "dailyWaitTime", "1000");
    }

    @Test
    public void cutDay() {
//        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenReturn(initLastCurrentSystemStatusDO());
//        Mockito.when(jobExecutionService.loadSpringBatchContext(Mockito.any(), Mockito.any())).thenReturn(null);
//        Mockito.when(jobExecutionService.loadSpringBatchContext(Mockito.any(), Mockito.any())).thenReturn(null);
//        cutDayService.run(null, 0);
//        ArgumentCaptor<SystemStatusDO> systemStatusDO = getSystemStatusDO();
//        SystemStatusDO value = systemStatusDO.getValue();
//        Assert.assertEquals(value.getBusinessDate(), LocalDate.now());
//        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenReturn(initCurrentSystemStatusDO());
//        cutDayService.run(null, 1);
    }

    @Test
    public void testSplit() {
        String[] array = StringUtils.split("a,0", ",");
        System.out.println(array[0]);
    }

    private SystemStatusDO initCurrentSystemStatusDO() {
        return new SystemStatusDO()
                .setProcessDate(LocalDate.now().minusDays(1))
                .setLastProcessDate(LocalDate.now().minusDays(2))
                .setBusinessDate(LocalDate.now());
    }

    private SystemStatusDO initLastCurrentSystemStatusDO() {
        return new SystemStatusDO()
                .setProcessDate(LocalDate.now().minusDays(2))
                .setLastProcessDate(LocalDate.now().minusDays(3))
                .setBusinessDate(LocalDate.now().minusDays(1));
    }

    /**
     * 获取 PostLimitBo
     *
     * @return PostLimitBo
     */
    private ArgumentCaptor<SystemStatusDO> getSystemStatusDO() {
        ArgumentCaptor<SystemStatusDO> systemStatusDOArgumentCaptor = ArgumentCaptor.forClass(SystemStatusDO.class);
        Mockito.verify(dailyRepositoryProxy).save(systemStatusDOArgumentCaptor.capture());
        return systemStatusDOArgumentCaptor;
    }
}
