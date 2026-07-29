package cn.caijiajia.channelcore.difference.aqy.service.file;

import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.difference.aqy.config.AqyFilePushPropertiesConfig;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.common.batchfile.impl.TradeBatchDetailFileServiceImpl;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import com.google.common.collect.Lists;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/2/15 15:00
 */

public class AqyFilePushDataServiceTest {

    @InjectMocks
    private AqyFilePushDataService aqyFilePushDataService;

    @Mock
    private ITradeBatchFileService tradeBatchFileServiceImpl;

    @Mock
    private OssService ossService;

    @Mock
    private TradeBatchDetailFileServiceImpl tradeBatchDetailFileServiceImpl;

    @Mock
    private AqyFilePushPropertiesConfig aqyFilePushPropertiesConfig;

    @Mock
    private TradeBatchFileService tradeBatchFileService;

    @Mock
    private TradeBatchDetailFileService tradeBatchDetailFileService;

    @Mock
    private CommonPipelineServiceImpl commonPipelineServiceImpl;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void filePushSftp() {

    }

    @Test
    public void readFileDataPersistence() {
        Mockito.doNothing().when(commonPipelineServiceImpl).pushPipeline(Mockito.anyString(),Mockito.any(),Mockito.any());

        Mockito.when(tradeBatchFileService.insert(Mockito.any()))
                .thenReturn(1);

        Mockito.when(tradeBatchDetailFileService.insert(Mockito.any()))
                .thenReturn(1);

        Mockito.when(tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<List<TradeBatchFile>>) invocationOnMock -> Lists.newArrayList())
                .thenAnswer((Answer<List<TradeBatchFile>>) invocationOnMock -> {
                    TradeBatchFile tradeBatchFile = new TradeBatchFile();
                    return Lists.newArrayList(tradeBatchFile);
                });

        Mockito.when(ossService.listObjects(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<ObjectListing>) invocationOnMock -> {
                    ObjectListing objectListing = new ObjectListing();
                    List<OSSObjectSummary> objectSummaries = Lists.newArrayList();
                    OSSObjectSummary ossObjectSummary = new OSSObjectSummary();
                    ossObjectSummary.setBucketName("lattebank-bigdata-dp-ads-app-blacklst-sit");
                    ossObjectSummary.setKey("ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_aqy_repay_oss/111111");
                    objectSummaries.add(ossObjectSummary);
                    objectListing.setObjectSummaries(objectSummaries);
                    return objectListing;
                });

        Mockito.when(ossService.downloadFile(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<InputStream>) invocationOnMock -> {
                    ClassLoader classLoader = this.getClass().getClassLoader();
                    InputStream inputStream = classLoader.getResourceAsStream("test" + File.separator + "ads_app_custaccount_cas_s_api_rec_aqy_lend_oss");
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
        aqyFilePushDataService.readFileDataPersistence(DateFormatUtils.format(new Date(), "yyyyMMdd"), "lattebank-bigdata-dp-ads-app-blacklst-sit",
                "ads_app_custaccount_cas_s_api_rec_aqy_lend_oss", "借款文件", "ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_aqy_lend_oss/");

        Mockito.when(ossService.downloadFile(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<InputStream>) invocationOnMock -> {
                    ClassLoader classLoader = this.getClass().getClassLoader();
                    InputStream inputStream = classLoader.getResourceAsStream("test" + File.separator + "ads_app_custaccount_cas_s_api_rec_aqy_repay_oss");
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
        aqyFilePushDataService.readFileDataPersistence(DateFormatUtils.format(new Date(), "yyyyMMdd"), "lattebank-bigdata-dp-ads-app-blacklst-sit",
                "ads_app_custaccount_cas_s_api_rec_aqy_repay_oss", "还款文件", "ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_aqy_repay_oss/");
    }

    public static void main(String[] args) throws FileNotFoundException {
        FtpSupport ftpSupport = new SftpCommons();
        ftpSupport.connectUsePrivateKeyV1("egressgw.ali-bj-sit01.shuheo.net", 10045,
                "huanbei", "huanbei@sftptest_rsa");
    }
}