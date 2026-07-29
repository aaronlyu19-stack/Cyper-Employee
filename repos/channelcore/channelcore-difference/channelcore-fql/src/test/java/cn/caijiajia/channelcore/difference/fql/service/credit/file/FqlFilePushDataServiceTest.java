package cn.caijiajia.channelcore.difference.fql.service.credit.file;

import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.difference.fql.service.file.FqlFilePushDataService;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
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
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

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
@RunWith(PowerMockRunner.class)
@PrepareForTest({FqlFilePushDataService.class})
@Ignore
public class FqlFilePushDataServiceTest {

    @InjectMocks
    private FqlFilePushDataService filePushDataService;

    @Mock
    private ITradeBatchFileService tradeBatchFileServiceImpl;

    @Mock
    private OssService ossService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

    }

    @Test
    public void filePushSftp() {

    }

    @Test
    public void readFileDataPersistence() {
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
                    ossObjectSummary.setKey("ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_fql_repay_oss/111111");
                    objectSummaries.add(ossObjectSummary);
                    objectListing.setObjectSummaries(objectSummaries);
                    return objectListing;
                });

        Mockito.when(ossService.downloadFile(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<InputStream>) invocationOnMock -> {
                    ClassLoader classLoader = this.getClass().getClassLoader();
                    InputStream inputStream = classLoader.getResourceAsStream("test" + File.separator + "ads_app_custaccount_cas_s_api_rec_fql_lend_oss");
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
        filePushDataService.readFileDataPersistence(DateFormatUtils.format(new Date(), "yyyyMMdd"), "lattebank-bigdata-dp-ads-app-blacklst-sit",
                "ads_app_custaccount_cas_s_api_rec_fql_lend_oss", "借款文件", "ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_fql_lend_oss/");

        Mockito.when(ossService.downloadFile(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<InputStream>) invocationOnMock -> {
                    ClassLoader classLoader = this.getClass().getClassLoader();
                    InputStream inputStream = classLoader.getResourceAsStream("test" + File.separator + "ads_app_custaccount_cas_s_api_rec_fql_repay_oss");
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
        filePushDataService.readFileDataPersistence(DateFormatUtils.format(new Date(), "yyyyMMdd"), "lattebank-bigdata-dp-ads-app-blacklst-sit",
                "ads_app_custaccount_cas_s_api_rec_fql_repay_oss", "还款文件", "ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_fql_repay_oss/");
    }

    public static void main(String[] args) throws FileNotFoundException {
        FtpSupport ftpSupport = new SftpCommons();
        ftpSupport.connectUsePrivateKeyV1("egressgw.ali-bj-sit01.shuheo.net", 10045,
                "huanbei", "huanbei@sftptest_rsa");
    }
}