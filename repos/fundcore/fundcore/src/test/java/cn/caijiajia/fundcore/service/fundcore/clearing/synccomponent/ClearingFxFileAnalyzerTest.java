package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingFileHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.analyzer.ClearingFxFileAnalyzer;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class ClearingFxFileAnalyzerTest extends BaseMockTest {

    @InjectMocks
    ClearingFxFileAnalyzer service;
    @Mock
    private ClearingFileHelper clearingFileHelper;
    @Mock
    private ClearingConfigs clearingConfigs;

    @Test
    public void readFileAndAnalyze() {
        ClearingSyncComponentBo clearingSyncComponentBo = new ClearingSyncComponentBo();
        clearingSyncComponentBo.setBank("SRCBANK");
        clearingSyncComponentBo.setSyncDate(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD));
        when(clearingConfigs.getGetFxFileBucket()).thenReturn("s3");
        when(clearingFileHelper.readFile(anyString(), anyString())).thenReturn(Arrays.asList("CH2222|1|0|3|4|5"));
        service.readFileAndAnalyze(clearingSyncComponentBo);
    }
}