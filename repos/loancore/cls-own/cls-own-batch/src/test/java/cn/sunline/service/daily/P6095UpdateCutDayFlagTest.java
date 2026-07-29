package cn.sunline.service.daily;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.config.DailyJobCfgBo;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.batch.daily.s6000.P6095UpdateCutDayFlag;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import cn.sunline.common.enums.Indicator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Fail.fail;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;

public class P6095UpdateCutDayFlagTest {

    @InjectMocks
    private P6095UpdateCutDayFlag processor;

    @Mock
    private LoanCoreAppConfig mockLoanCoreAppConfig;

    @Mock
    private DailyJobCfgBo mockDailyJobCfgBo;

    @Mock
    private P6000EntityUtil mockP6000EntityUtil;

    @Mock
    private Logger mockLogger;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 使用反射注入 logger
        try {
            java.lang.reflect.Field loggerField = P6095UpdateCutDayFlag.class.getDeclaredField("logger");
            loggerField.setAccessible(true);
            loggerField.set(processor, mockLogger);
        } catch (Exception e) {
            fail("Failed to inject mock logger: " + e.getMessage());
        }
    }

    @Test
    public void testProcess_SwitchDisabled_ShouldReturnOriginalItem() {
        // Arrange
        Mockito.when(mockLoanCoreAppConfig.getDailyJobCfgBo()).thenReturn(mockDailyJobCfgBo);
        Mockito.when(mockDailyJobCfgBo.isP6095UpdateCutDayFlagSwitch()).thenReturn(false);

        List<LoanInfo> loanInfos = new ArrayList<>();
        LineItem<List<LoanInfo>> item = new LineItem<>();
        item.setLineObject(loanInfos);
        try {
            LineItem<List<LoanInfo>> result = processor.process(item);
            // Assert
            assertEquals(item, result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    @Test
    public void testProcess_SwitchEnabled_ShouldUpdateCutDayTagAndFlush() throws Exception {
        // Arrange
        Mockito.when(mockLoanCoreAppConfig.getDailyJobCfgBo()).thenReturn(mockDailyJobCfgBo);
        Mockito.when(mockDailyJobCfgBo.isP6095UpdateCutDayFlagSwitch()).thenReturn(true);

        ClsLoan clsLoan = new ClsLoan();
        LoanInfo loanInfo = new LoanInfo();
        loanInfo.setLoan(clsLoan);

        List<LoanInfo> loanInfos = new ArrayList<>();
        loanInfos.add(loanInfo);

        LineItem<List<LoanInfo>> item = new LineItem<>();
        item.setLineObject(loanInfos);

        // Act
        try {
            LineItem<List<LoanInfo>> result = processor.process(item);
            // Assert
            assertEquals(Indicator.N.name(), clsLoan.getCutDayTag());
            assertEquals(item, result);
            verify(mockP6000EntityUtil).P6095IntFeeNoticeFlushEntity();
        }catch (Exception e){
            throw new RuntimeException(e);
        }



    }
}
