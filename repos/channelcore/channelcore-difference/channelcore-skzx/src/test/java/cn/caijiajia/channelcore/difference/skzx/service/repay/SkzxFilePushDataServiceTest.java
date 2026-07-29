package cn.caijiajia.channelcore.difference.skzx.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.skzx.config.SkzxFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendSubmitRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static cn.caijiajia.channelcore.constants.SystemConstant.SKZX_ROUTENAME;

/**
 * @author wuxiaoxing
 * @date 2022/12/21 15:31
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SkzxFilePushDataService.class})
public class SkzxFilePushDataServiceTest{

    @InjectMocks
    private SkzxFilePushDataService skzxFilePushDataService;
    @Mock
    private SkzxFilePushPropertiesConfig skzxFilePushPropertiesConfig;
    @Mock
    private ITradeBatchFileService tradeBatchFileServiceImpl;
    @Mock
    private OssService ossService;
    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;
    @Mock
    private RepayOrderWrapMapper repayOrderWrapMapper;
    @Mock
    private TradeBatchFileService tradeBatchFileService;
    @Mock
    private TradeBatchDetailFileService tradeBatchDetailFileService;
    @Mock
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Mock
    private ITradeBatchDetailFileService tradeBatchDetailFileServiceImpl;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(tradeBatchDetailFileServiceImpl.findAllByChannelAndBatchUuid(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<TradeBatchDetailFile>) invocationOnMock -> {
                    TradeBatchDetailFile batchDetailFile = new TradeBatchDetailFile();
                    batchDetailFile.setContext("lattebank-applycenter-sit:ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_skzx_repay_oss/");
                    return batchDetailFile;
                });

        Mockito.doNothing().when(commonPipelineServiceImpl).pushPipeline(Mockito.anyString(), Mockito.any(), Mockito.any());

        Mockito.when(tradeBatchDetailFileService.insert(Mockito.any()))
                .thenAnswer((Answer<Integer>) invocationOnMock -> 1);

        Mockito.when(tradeBatchFileService.insert(Mockito.any()))
                .thenAnswer((Answer<Integer>) invocationOnMock -> 1);

        Mockito.when(repayOrderWrapMapper.queryByInnerSerial(Mockito.anyString()))
                .thenAnswer((Answer<RepayOrder>) invocationOnMock -> {
                    RepayOrder repayOrder = new RepayOrder();
                    repayOrder.setSerial(UUID.randomUUID().toString());
                    return repayOrder;
                });

        Mockito.when(ossService.uploadFile(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.anyString()))
                .thenAnswer((Answer<Boolean>) invocationOnMock -> true);

        Mockito.when(repayOrderWrapMapper.queryByInnerSerial(Mockito.anyString()))
                .thenAnswer((Answer<RepayOrder>) invocationOnMock -> {
                    RepayOrder repayOrder = new RepayOrder();
                    repayOrder.setSerial(UUID.randomUUID().toString());
                    return repayOrder;
                });

        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<BindCard>) invocationOnMock -> {
                    BindCard bindCard = new BindCard();
                    bindCard.setBankCode("ABC");
                    return bindCard;
                });

        Mockito.when(lendOrderExtWrapMapper.queryExtBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<LendOrderExt>) invocationOnMock -> {
                    LendOrderExt lendOrderExt = new LendOrderExt();
                    lendOrderExt.setBank("123");
                    SkzxLendSubmitRequest skzxLendSubmitRequest = SkzxLendSubmitRequest.builder()
                            .partner(SkzxConstants.ICE_HUANBEI_24)
                            .build();
                    lendOrderExt.setExtInfo(JSON.toJSONString(skzxLendSubmitRequest));
                    return lendOrderExt;
                });

        Mockito.when(lendOrderExtWrapMapper.queryExtByOrderNo(Mockito.anyString()))
                .thenAnswer((Answer<LendOrderExt>) invocationOnMock -> {
                    LendOrderExt lendOrderExt = new LendOrderExt();
                    lendOrderExt.setBank("123");
                    SkzxLendSubmitRequest skzxLendSubmitRequest = SkzxLendSubmitRequest.builder()
                            .partner(SkzxConstants.ICE_HUANBEI_24)
                            .build();
                    lendOrderExt.setExtInfo(JSON.toJSONString(skzxLendSubmitRequest));
                    return lendOrderExt;
                });

        Mockito.when(lendOrderWrapMapper.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<LendOrder>) invocationOnMock -> {
                    LendOrder lendOrder = new LendOrder();
                    lendOrder.setSerial(UUID.randomUUID().toString());
                    lendOrder.setCuid(UUID.randomUUID().toString());
                    lendOrder.setBankCardNo("123456789");
                    JSONObject extInfo = new JSONObject();
                    extInfo.put(SkzxConstants.BIZ_REQUEST_PARTNER, "ICE_HUANBEI_24");
                    lendOrder.setExtInfo(extInfo.toJSONString());
                    return lendOrder;
                });

        Mockito.when(ossService.downloadFile(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<InputStream>) invocationOnMock -> {
                    ClassLoader classLoader = this.getClass().getClassLoader();
                    InputStream inputStream = classLoader.getResourceAsStream("test" + File.separator + "ads_app_custaccount_cas_s_api_rec_skzx_repay_oss");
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

        Mockito.when(ossService.getObjectMetadata(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<ObjectMetadata>) invocationOnMock -> {
                    ObjectMetadata metadata = new ObjectMetadata();
                    metadata.setContentMD5("111111");
                    return metadata;
                });

        Mockito.when(ossService.listObjects(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<ObjectListing>) invocationOnMock -> {
                    ObjectListing objectListing = new ObjectListing();
                    List<OSSObjectSummary> objectSummaries = Lists.newArrayList();
                    OSSObjectSummary ossObjectSummary = new OSSObjectSummary();
                    ossObjectSummary.setBucketName("lattebank-bigdata-dp-ads-app-blacklst-sit");
                    ossObjectSummary.setKey("ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_skzx_repay_oss/111111");
                    objectSummaries.add(ossObjectSummary);
                    objectListing.setObjectSummaries(objectSummaries);
                    return objectListing;
                });


        skzxFilePushPropertiesConfig = new SkzxFilePushPropertiesConfig();
        skzxFilePushPropertiesConfig.setBucketName("lattebank-bigdata-dp-ads-app-blacklst-sit");
        skzxFilePushPropertiesConfig.setTmpfilePath("/tmp");
        skzxFilePushPropertiesConfig.setServiceIp("172.19.9.115");
        skzxFilePushPropertiesConfig.setServicePort(22222);
        skzxFilePushPropertiesConfig.setUser("skzx");
        skzxFilePushPropertiesConfig.setPws("lo2NMjj2vua6e9uv");
        List<SkzxFilePushPropertiesConfig.SkzxFilePushObj> skzxFilePushObjList = Lists.newArrayList();
        SkzxFilePushPropertiesConfig.SkzxFilePushObj skzxFilePushObj = new SkzxFilePushPropertiesConfig.SkzxFilePushObj();
        skzxFilePushObj.setFileType("ICE_HUANBEI_24");
        skzxFilePushObj.setFileName("ads_app_custaccount_cas_s_api_rec_skzx_repay_oss");
        skzxFilePushObj.setFilepath("ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_skzx_repay_oss/");
        skzxFilePushObj.setFileHead("[借款申请单号(智信)|合作方借款流水|合作方还款单号|归还总额|本金|利息|罚息|手续费|违约金|其他费用|原始分润金额,优惠分润金额|担保费|咨询费(担保)|保险费|减免金额|还款来源|还款渠道|还款卡行别]");
        skzxFilePushObj.setToDirectory("/ice/shareCheck/");
        skzxFilePushObj.setToDirectoryFilePrefix("shareCheck_ICE_HUANBEI_24.txt");
        skzxFilePushObj.setToDirectoryMd5Prefix("shareCheckOk_ICE_HUANBEI_24.ok");
        skzxFilePushObjList.add(skzxFilePushObj);
        SkzxFilePushPropertiesConfig.SkzxFilePushObj skzxFilePushObj1 = new SkzxFilePushPropertiesConfig.SkzxFilePushObj();
        skzxFilePushObj1.setFileType("ICE_HUANBEI_36");
        skzxFilePushObj1.setFileName("ads_app_custaccount_cas_s_api_rec_skzx_repay_oss");
        skzxFilePushObj1.setFilepath("ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_skzx_repay_oss/");
        skzxFilePushObj1.setFileHead("[借款申请单号(智信)|合作方借款流水|合作方还款单号|归还总额|本金|利息|罚息|手续费|违约金|其他费用|原始分润金额,优惠分润金额|担保费|咨询费(担保)|保险费|减免金额|还款来源|还款渠道|还款卡行别]");
        skzxFilePushObj1.setToDirectory("/ice/shareCheck/");
        skzxFilePushObj1.setToDirectoryFilePrefix("shareCheck_ICE_HUANBEI_36.txt");
        skzxFilePushObj1.setToDirectoryMd5Prefix("shareCheckOk_ICE_HUANBEI_36.ok");
        skzxFilePushObjList.add(skzxFilePushObj1);
        skzxFilePushPropertiesConfig.setDidiFilePushList(skzxFilePushObjList);
        ReflectionTestUtils.setField(skzxFilePushDataService, "skzxFilePushPropertiesConfig", skzxFilePushPropertiesConfig);

        ReflectionTestUtils.setField(skzxFilePushDataService, "bucketName", "lattebank-applycenter-sit");
    }


    @Test
    public void testFilePushSftp() throws Exception {
        SftpCommons sftpCommons = PowerMockito.mock(SftpCommons.class);
        PowerMockito.whenNew(SftpCommons.class).withAnyArguments().thenReturn(sftpCommons);
        PowerMockito.doNothing().when(sftpCommons).connect(Mockito.anyString(), Mockito.anyInt(), Mockito.anyString(), Mockito.anyString());
        PowerMockito.doNothing().when(sftpCommons).mkdirs(Mockito.anyString());
        PowerMockito.doNothing().when(sftpCommons).put(Mockito.any(),Mockito.anyString());
        PowerMockito.doNothing().when(sftpCommons).disconnect();

        Mockito.when(tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<List<TradeBatchFile>>) invocationOnMock -> {
                    TradeBatchFile tradeBatchFile = new TradeBatchFile();
                    return Lists.newArrayList(tradeBatchFile);
                });

        Mockito.when(ossService.downloadFile(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<InputStream>) invocationOnMock -> {
                    ClassLoader classLoader = this.getClass().getClassLoader();
                    return classLoader.getResourceAsStream("test" + File.separator + "ads_app_custaccount_cas_s_api_rec_skzx_repay_oss_temp");
                });

        skzxFilePushDataService.filePushSftp(DateFormatUtils.format(new Date(), "yyyyMMdd"), "ICE_HUANBEI_24", SKZX_ROUTENAME);
    }

    @Test
    public void testReadFileDataPersistence() {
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
                    ossObjectSummary.setKey("ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_skzx_repay_oss/111111");
                    objectSummaries.add(ossObjectSummary);
                    objectListing.setObjectSummaries(objectSummaries);
                    return objectListing;
                });
        skzxFilePushDataService.readFileDataPersistence(DateFormatUtils.format(new Date(), "yyyyMMdd"), "lattebank-bigdata-dp-ads-app-blacklst-sit",
                "ads_app_custaccount_cas_s_api_rec_skzx_repay_oss", "ICE_HUANBEI_24", "ads_app_custaccount.db/ads_app_custaccount_cas_s_api_rec_skzx_repay_oss/");
    }

    @Test
    public void test(){
        StringBuilder sb = new StringBuilder();
        String md5Hex = MD5Util.md5Hex(sb.toString());
        System.out.println("======>>>>"+md5Hex);
    }
}