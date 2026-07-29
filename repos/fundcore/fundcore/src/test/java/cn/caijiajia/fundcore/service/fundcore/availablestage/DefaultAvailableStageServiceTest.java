package cn.caijiajia.fundcore.service.fundcore.availablestage;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class DefaultAvailableStageServiceTest extends BaseMockTest {

    @InjectMocks
    DefaultAvailableStageService defaultAvailableStageService;
    @Mock
    private ConfigurationService configurationService;
    @Test
    public void getAvailableStages() {
        PeriodAmountMapping periodAmountMapping = new PeriodAmountMapping();
        periodAmountMapping.setPeriod(1);
        periodAmountMapping.setMaxAmt(new BigDecimal("100"));
        periodAmountMapping.setMinAmt(new BigDecimal("100"));
        when(configurationService.getPeriodAmount(anyString(), anyString())).thenReturn(Arrays.asList(periodAmountMapping));

        GetAvailableStagesReq getAvailableStagesReq = new GetAvailableStagesReq();
        getAvailableStagesReq.setAssetId("SRCBNAK");
        getAvailableStagesReq.setBank("SRCBANK");
        defaultAvailableStageService.getAvailableStages(getAvailableStagesReq);
    }
}