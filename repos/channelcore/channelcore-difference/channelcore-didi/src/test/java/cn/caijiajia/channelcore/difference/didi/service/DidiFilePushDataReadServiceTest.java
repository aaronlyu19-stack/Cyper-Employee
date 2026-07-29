package cn.caijiajia.channelcore.difference.didi.service;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.*;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.didi.config.DidiFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.didi.processor.pipeline.DidiFilePushSftpPipeline;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import org.apache.commons.io.IOUtils;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiFilePushDataReadServiceTest extends PowerMockBaseTest {


    @InjectMocks
    private DidiFilePushDataService didiFilePushDataReadService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private OssService ossService;
    @Mock
    private ILendBasicService lendBasicServiceImpl;
    @Mock
    private TradeBatchFileService tradeBatchFileService;
    @Mock
    private TradeBatchDetailFileService tradeBatchDetailFileService;
    @Mock
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Mock
    private DidiFilePushSftpPipeline didiFilePushSftpPipeline;
    @Mock
    private ITradeBatchDetailFileService tradeBatchDetailFileServiceImpl;
    @Mock
    private ITradeBatchFileService tradeBatchFileServiceImpl;
    @Mock
    private DidiFilePushPropertiesConfig didiFilePushPropertiesConfig;
    @Mock
    private RepayOrderWrapMapper repayOrderWrapMapper;
    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;
    @Mock
    private DidiLendInfoService didiLendInfoService;
    @Mock
    private String bucketName = "lattebank-applycenter-sit";
    @Mock
    private SftpCommons ftpSupport;

    @Before
    public void init() {


        try {
            TradeBatchFile tradeBatchFile = new TradeBatchFile();
            tradeBatchFile.setBatchNo("20220525");
            List<TradeBatchFile> tradeBatchFiles = new ArrayList<>();
            tradeBatchFiles.add(tradeBatchFile);
            //1
            when(tradeBatchFileServiceImpl, "findAllByChannelAndFileTypeAndBatchNo", any(), any(), any()).thenReturn(tradeBatchFiles);

            //2
            TradeBatchDetailFile batchDetailFile = new TradeBatchDetailFile();
            batchDetailFile.setBatchUuid("uuid");
            batchDetailFile.setContext("lattebank-applycenter-sit:channelcore/batchfile/TCJR/20210914/XEU6sxjWz79eb8stoMJrqw==");
            when(tradeBatchDetailFileServiceImpl, "findAllByChannelAndBatchUuid", any(), any()).thenReturn(batchDetailFile);
            when(ossService, "downloadFile", any(), any()).thenReturn(IOUtils.toInputStream("[\"320|1105000.00\",\"1|AS202205261155351|13700.00|638.93|20220526222202\",\"2|AS202205261152202|500.00|23.30|20220526215202\",\"3|AS202205261151320|1000.00|41.30|20220526213802\",\"312|AS202205251157217|1000.00|12.74|20220526060802\",\"313|AS202205251157170|5000.00|63.67|20220526061316\",\"314|AS202205251156422|1000.00|41.30|20220526060802\",\"315|AS202205251156387|7000.00|289.08|20220526060803\",\"316|AS202205251154248|1000.00|41.30|20220526060602\",\"317|AS202205251154056|1000.00|41.30|20220526060403\",\"318|AS202205251153281|1000.00|41.30|20220526060802\",\"319|AS202205251152709|4000.00|88.79|20220526060902\",\"320|AS202205251152520|500.00|6.37|20220526061003\"]", Charset.defaultCharset()));
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    @Test
    public void filePushSftp() throws Exception {
        didiFilePushDataReadService.filePushSftp("20220525", "签章协议", "签章协议", "VIVO");
    }

    @Test
    public void readFileDataPersistence() throws Exception {
        when(tradeBatchFileServiceImpl, "findAllByChannelAndFileTypeAndBatchNo", any(), any(), any()).thenReturn(new ArrayList<TradeBatchFile>());
        ObjectListing objectListing = new ObjectListing();
        List<OSSObjectSummary> getObjectSummaries = Lists.newArrayList(new OSSObjectSummary());
        objectListing.setObjectSummaries(getObjectSummaries);
        when(ossService, "listObjects", any(), any()).thenReturn(objectListing);
        when(ossService, "getObjectMetadata", any(), any()).thenReturn(new ObjectMetadata());
        LendOrder lendOrder=new LendOrder();
        lendOrder.setLentTime(new Date());
        lendOrder.setStage(12);
        lendOrder.setLoanStatus("LEND_SUCCESS");
        when(lendOrderWrapMapper, "queryByOrderNoAndChannel", any(), any()).thenReturn(lendOrder);
        when(lendOrderExtWrapMapper, "queryExtBySerialAndChannel", any(), any()).thenReturn(new LendOrderExt());
        when(bindCardWrapMapper, "queryByCuidAndChannelAndCardNo", any(), any(),any()).thenReturn(new BindCard());
        when(repayOrderWrapMapper, "queryByInnerSerial", any()).thenReturn(new RepayOrder());
        when(didiLendInfoService, "getLendStatus", any()).thenReturn(1);
        when(ossService, "downloadFile", any(), any()).thenReturn(IOUtils.toInputStream("69,500,500,2022-05-25 11:11:11,20220525", Charset.defaultCharset()));
        didiFilePushDataReadService.readFileDataPersistence("20220525", "fileOssBuketName", "借款文件", "借款文件", "ossAddress");
        when(ossService, "downloadFile", any(), any()).thenReturn(IOUtils.toInputStream("69,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,20220525", Charset.defaultCharset()));
        didiFilePushDataReadService.readFileDataPersistence("20220525", "fileOssBuketName", "还款文件", "还款文件", "ossAddress");
    }
}