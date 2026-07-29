package cn.caijiajia.channelcore.service.file;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ReconFileConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import com.alibaba.fastjson.JSON;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/11/1 14:51
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({OrderTransferFilePushService.class})
public class OrderTransferFilePushServiceTest {

    @InjectMocks
    private OrderTransferFilePushService orderTransferFilePushService;
    @Mock
    private OssService ossService;
    @Mock
    private ReconFileConfigWrapMapper reconFileConfigWrapMapper;
    @Mock
    private TradeBatchFileWrapMapper tradeBatchFileWrapMapper;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(reconFileConfigWrapMapper.queryByChannelAndFileType(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"channel\":\"BRYC\",\"createBy\":\"SYSTEM\",\"createdAt\":1717410295000,\"fileDirectory\":\"/huanbei_test/soldBorrow/%s\",\"fileName\":\"出让文件\",\"filePreFix\":\"%s_300071.txt\",\"fileType\":\"transferFile\",\"id\":22,\"innerFileAdress\":\"ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_bryc_transfer_oss/\",\"innerOssBucketName\":\"lattebank-bigdata-dp-ads-app-blacklst-sit\",\"port\":10061,\"updateBy\":\"SYSTEM\",\"updatedAt\":1730430342000,\"uploadType\":\"SFTP\",\"url\":\"egressgw.ali-bj-sit01.shuheo.net\",\"userName\":\"huanbei_test\",\"userPws\":\"leVvt+ZT1wIuZw==\"}";
                    return JSON.parseObject(result,ReconFileConfig.class);
                });

        Mockito.when(ossService.listObjects(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"bucketName\":\"lattebank-bigdata-dp-ads-app-blacklst-sit\",\"commonPrefixes\":[],\"maxKeys\":100,\"objectSummaries\":[{\"bucketName\":\"lattebank-bigdata-dp-ads-app-blacklst-sit\",\"eTag\":\"15E3BD987EF21DA88629F46F908334A0-1\",\"key\":\"ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_bryc_transfer_oss/20241101031313267gxzi6iqxk9_M1_1_0_0-0_TableSink1\",\"lastModified\":1730430799000,\"size\":239}],\"prefix\":\"ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_bryc_transfer_oss/\",\"truncated\":false}";
                    return JSON.parseObject(result, ObjectListing.class);
                });

        Mockito.when(ossService.downloadFile(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<InputStream>) invocationOnMock -> {
                    ClassLoader classLoader = this.getClass().getClassLoader();
                    InputStream inputStream = classLoader.getResourceAsStream("test" + File.separator + "ads_app_custaccount_cas_s_api_rec_bryc_transfer_oss");
                    List<String> stringList = IOUtils.readLines(inputStream, StandardCharsets.UTF_8);
                    inputStream.close();
                    StringBuilder result = new StringBuilder();
                    stringList.forEach(e -> {
                        String[] split = e.split(",");
                        split[split.length - 1] = DateFormatUtils.format(new Date(), "yyyyMMdd");
                        result.append(StringUtils.join(split, ",")).append("\n");
                    });
                    return IOUtils.toInputStream(result.toString(), StandardCharsets.UTF_8);
                });

        Mockito.when(ossService.getObjectMetadata(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"contentLength\":239,\"contentType\":\"application/x-www-form-urlencoded\",\"eTag\":\"15E3BD987EF21DA88629F46F908334A0-1\",\"lastModified\":1730430799000}";
                    return JSON.parseObject(result, ObjectMetadata.class);
                });
    }

    @Test
    public void transferFilePush() throws Exception {
        SftpCommons sftpCommons = PowerMockito.mock(SftpCommons.class);
        PowerMockito.whenNew(SftpCommons.class).withAnyArguments().thenReturn(sftpCommons);
        PowerMockito.doNothing().when(sftpCommons).connect(Mockito.anyString(), Mockito.anyInt(), Mockito.anyString(), Mockito.anyString());
        PowerMockito.doNothing().when(sftpCommons).mkdirs(Mockito.anyString());
        PowerMockito.doNothing().when(sftpCommons).put(Mockito.any(),Mockito.anyString());
        PowerMockito.doNothing().when(sftpCommons).disconnect();
        orderTransferFilePushService.transferFilePush("","",DateFormatUtils.format(new Date(), "yyyyMMdd"),0);
    }
}