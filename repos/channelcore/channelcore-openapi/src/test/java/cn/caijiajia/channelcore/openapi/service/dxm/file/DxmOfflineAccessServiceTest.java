package cn.caijiajia.channelcore.openapi.service.dxm.file;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.OfflineAccessWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ReconFileConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.service.common.batchfile.impl.TradeBatchFileServiceImpl;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2025/2/25 14:18
 */
public class DxmOfflineAccessServiceTest {

    @InjectMocks
    private DxmOfflineAccessService offlineAccessService;

    @Mock
    private TradeBatchFileServiceImpl tradeBatchFileServiceImpl;

    @Mock
    private ReconFileConfigWrapMapper reconFileConfigWrapMapper;

    @Mock
    private OfflineAccessWrapMapper offlineAccessWrapMapper;

    @Mock
    private DxmFileUtil dxmFileUtil;

    @Mock
    private TradeBatchFileService tradeBatchFileService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Mockito.when(tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> Lists.newArrayList())
                .thenAnswer(invocationOnMock -> {
                    TradeBatchFile tradeBatchFile = new TradeBatchFile();
                    tradeBatchFile.setFileName("offline_crash_db_2025022111045205534_20250221.csv");
                    return Lists.newArrayList(tradeBatchFile);
                });
        Mockito.when(reconFileConfigWrapMapper.queryByChannelAndFileType(Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ReconFileConfig reconFileConfig = new ReconFileConfig();
                    reconFileConfig.setInnerFileAdress("temp");
                    reconFileConfig.setFilePreFix("offline_crash_db_result_%s_%s.csv");
                    reconFileConfig.setFileDirectory("/download/loan1202/download/offline_crash_db/result/%s");
                    return reconFileConfig;
                });
        Mockito.doNothing().when(dxmFileUtil).encryptFile(Mockito.anyString(),Mockito.anyString(),Mockito.any(),Mockito.any());
        Mockito.doNothing().when(dxmFileUtil).uploadFile(Mockito.anyString(),Mockito.anyString(),Mockito.any(),Mockito.any());

        Mockito.when(offlineAccessWrapMapper.queryDataByStatus(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> Lists.newArrayList());
    }

    @Test
    public void uploadOfflineAccessFile() {
        offlineAccessService.uploadOfflineAccessFile("",1000);
    }

    @Test
    public void downloadOfflineAccessFile() {
//        offlineAccessService.downloadOfflineAccessFile("",1000);
    }
}