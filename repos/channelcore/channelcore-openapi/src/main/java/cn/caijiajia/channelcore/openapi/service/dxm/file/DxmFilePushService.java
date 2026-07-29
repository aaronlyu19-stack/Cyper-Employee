package cn.caijiajia.channelcore.openapi.service.dxm.file;

import cn.caijiajia.channelcore.config.service.file.ConfigFilePushDataService;
import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import cn.caijiajia.channelcore.config.service.file.vo.LendInfo;
import cn.caijiajia.channelcore.config.service.file.vo.PrimeFundOrder;
import cn.caijiajia.channelcore.config.service.file.vo.UserInfo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ReconFileConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.hutool.core.lang.UUID;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2023/8/13 0:16
 */
@Service
@Slf4j
public class DxmFilePushService {

    protected Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ReconFileConfigWrapMapper reconFileConfigWrapMapper;
    @Autowired
    private TradeBatchFileService tradeBatchFileService;
    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;
    @Autowired
    private OssService ossService;
    @Autowired
    private ConfigFilePushDataService configFilePushDataService;
    @Autowired
    private DxmFileUtil dxmFileUtil;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Resource
    private ILendBasicService lendBasicService;

    private static final Map<String, List<String>> FILE_MAP = Maps.newHashMap();

    static {
        FILE_MAP.put("reconciliation", Lists.newArrayList("lendFile", "repayFile", "repayPlanFile", "loanRateFile"));
        FILE_MAP.put("serviceFeeLoan", Lists.newArrayList("serviceFeeLoan"));
        FILE_MAP.put("primeFundOrder", Lists.newArrayList("primeFundOrder"));
    }

    private static final String LEND_FILE = "lendFile";
    private static final String REPAY_FILE = "repayFile";
    private static final String REPAY_PLAN_FILE = "repayPlanFile";
    private static final String LOAN_RATE_FILE = "loanRateFile";
    private static final String SERVICE_FEE_LOAN = "serviceFeeLoan";
    private static final String PRIME_FUND_ORDER = "primeFundOrder";


    public void filePush(String batchNo, String fileType, Integer limit) {

        List<TradeBatchFile> batchList = tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(SystemConstant.DXM_ROUTENAME,
                fileType, batchNo);

        if (!batchList.isEmpty()) {
            logger.info(">>>{} 检测到 {},{},{} 已存在,忽略!", SystemConstant.DXM_ROUTENAME, fileType, fileType, batchNo);
            return;
        }

        List<ReconFileConfig> reconFileConfigsByChannel = reconFileConfigWrapMapper.queryByChannel(SystemConstant.DXM_ROUTENAME);
        if (!FILE_MAP.containsKey(fileType)) {
            return;
        }
        List<String> fileTypeList = FILE_MAP.get(fileType);
        List<ReconFileConfig> reconFileConfigs = reconFileConfigsByChannel.stream()
                .filter(e -> fileTypeList.contains(e.getFileType()))
                .collect(Collectors.toList());

        reconFileConfigs.forEach(e -> generateFile(e, batchNo, fileType, limit));
        String fileDate;
        try {
            fileDate = DateUtil.getDateAddN(batchNo, -1);
        } catch (Exception e) {
            log.error("解析日期异常.", e);
            throw new RuntimeException("解析日期异常.", e);
        }

        dxmFileUtil.encryptFile(fileType, fileType + fileDate,
                reconFileConfigs.stream().map(ReconFileConfig::getFilePreFix).collect(Collectors.toList()),".tar.gz");

        dxmFileUtil.uploadFile(DxmFileUtil.TMP_PATH + "/" + fileType, fileType + fileDate, reconFileConfigs.get(0),".tar.gz");

        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(fileType);
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(SystemConstant.DXM_ROUTENAME);
        batchFile.setCreatedAt(new Date());
        batchFile.setUpdatedAt(batchFile.getCreatedAt());
        batchFile.setFileName(fileType);
        batchFile.setFileType(fileType);
        batchFile.setFileUuid(UUID.randomUUID().toString());
        batchFile.setProcessStatus(TradeBatchProcessStatusEnum.S.name());//处理中
        batchFile.setFileTransfer(TradeBatchFileTransfer.O.name());//文件是 [输出|输入]
        batchFile.setSuperiorNo(batchFile.getFileUuid());
        tradeBatchFileService.insert(batchFile);
    }


    private void generateFile(ReconFileConfig reconFileConfig, String batchNo, String fileType, Integer limit) {
        logger.info(">>>DXM 解析 fileType:{}, buketName:{}, fileName:{}, ossAddress:{}, ", reconFileConfig.getFileType(),
                reconFileConfig.getInnerOssBucketName(), reconFileConfig.getFileName(), reconFileConfig.getInnerFileAdress());

        ObjectListing listing = ossService.listObjects(reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress());

        if (listing.getObjectSummaries().isEmpty()) {
            logger.warn(">>>DXM 检测到 {},{} 内容为空!", reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress());
            return;
        }

        List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
        for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
            if (reconFileConfig.getInnerFileAdress().equals(ossObjectSummary.getKey())) {
                logger.warn("DXM 非文件路径舍弃,path={}", ossObjectSummary.getKey());
                continue;
            }
            ossObjectSummaries.add(ossObjectSummary);
        }

        if (CollectionUtils.isEmpty(ossObjectSummaries)) {
            logger.warn(">>>DXM 检测到 {},{} 内容为空!", reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress());
        }
        logger.info("DXM 文件对账文件数量.size={},fileType={}", ossObjectSummaries.size(), reconFileConfig.getFileType());

        //本地临时文件地址，写数据钱先删除一次
        String localTempFilePath = String.format("%s/%s/%s", DxmFileUtil.TMP_PATH, fileType, reconFileConfig.getFilePreFix());
        FileUtils.deleteQuietly(new File(localTempFilePath));

        for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
            InputStream inputStream = null;
            Reader reader = null;
            try {
                logger.info(">>>>>DXM 开始下载OSS桶 , bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                inputStream = ossService.downloadFile(reconFileConfig.getInnerOssBucketName(), ossObjectSummary.getKey());
                reader = new InputStreamReader(inputStream, "UTF-8");
                @SuppressWarnings("resource") CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                logger.info("{} csvParser.getRecordNumbe={},fileType={}", reconFileConfig.getChannel(), csvParser.getRecordNumber(), reconFileConfig.getFileType());

                // 读取文件数据并写入本地
                readAndWriteToLocal(csvParser, reconFileConfig, batchNo, fileType, limit);

            } catch (Exception e) {
                logger.warn("DXM 解析文件异常", e);
                throw new RuntimeException("DXM 解析文件异常", e);
            } finally {
                try {
                    if (null != reader) {
                        reader.close();
                    }
                    if (null != inputStream) {
                        inputStream.close();
                    }
                } catch (IOException e) {
                    logger.error("DXM 关闭流异常", e);
                }
            }

        }
    }

    private void readAndWriteToLocal(CSVParser csvParser, ReconFileConfig reconFileConfig, String batchNo, String fileType, Integer limit) {
        List<FileInfo> dataList = Lists.newArrayList();
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 转list
            List<String> lineList = configFilePushDataService.transList(lineStr);
            logger.info("{} batchNo={},fileType={},lineList={}", reconFileConfig.getChannel(), batchNo, reconFileConfig.getFileType(), lineList);
            // 批次号坐标
            int batchNoIndex = csvRecord.size() - 1;
            // 判断批次号是否一致
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                logger.info("{} {}文件内容批次号{}与当天批次号{}不相等", reconFileConfig.getChannel(), reconFileConfig.getFileType(), lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据", csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }

            // 借款、费率、服务费文件
            if (LEND_FILE.equals(reconFileConfig.getFileType()) ||
                    SERVICE_FEE_LOAN.equals(reconFileConfig.getFileType()) ||
                    LOAN_RATE_FILE.equals(reconFileConfig.getFileType())) {
                addLendData(lineList, reconFileConfig, dataList);
            }

            //还款文件
            if (REPAY_FILE.equals(reconFileConfig.getFileType())) {
                configFilePushDataService.addRepayData(lineList, reconFileConfig, dataList);
            }

            //还款计划
            if (REPAY_PLAN_FILE.equals(reconFileConfig.getFileType())) {
                configFilePushDataService.addRepayPlanData(lineList, reconFileConfig, dataList);
            }

            // 权益支付流水文件
            if (PRIME_FUND_ORDER.equals(reconFileConfig.getFileType())) {
                addPrimeFundOrder(lineList, reconFileConfig, dataList);
            }

            //分批次写入本地
            if (CollectionUtils.isNotEmpty(dataList) && dataList.size() >= limit) {
                writeToLocal(dataList, reconFileConfig, fileType);
                dataList.clear();
            }
        }
        //剩余批次数据写入本次
        if (CollectionUtils.isNotEmpty(dataList)) {
            writeToLocal(dataList, reconFileConfig, fileType);
        }
    }

    private void addLendData(List<String> lineList, ReconFileConfig reconFileConfig, List<FileInfo> lendInfos) {

        LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNoAndChannel(lineList.get(0), reconFileConfig.getChannel());

        List<LendOrder> lendOrderList = lendOrderWrapMapper.queryLentOrdersByUidAndChannel(lendOrder.getUid(), lendOrder.getChannel());
        List<LendOrder> lendOrders = lendOrderList.stream()
                .filter(e -> e.getCreatedAt().before(lendOrder.getCreatedAt()) && !e.getOrderNo().equals(lendOrder.getOrderNo()))
                .collect(Collectors.toList());

        LendInfo lendInfo = LendInfo.builder()
                .ordNo(lineList.get(0))
                .stageInfos(Lists.newArrayList())
                .amount(Integer.parseInt(lineList.get(3)))
                .lentTime(lineList.get(1))
                .outOrdNo(lineList.get(2))
                .applyTimeDate(lineList.get(4))
                .lentTimeDate(lineList.get(1))
                .totalStage(Integer.parseInt(lineList.get(6)))
                .firstRepaymentDate(lineList.get(5))
                .interestRate(NumberUtil.divide(NumberUtil.multiply(Double.parseDouble(lineList.get(7)), 10000), 360, 2).toString())
                .userInfo(UserInfo.builder().cuid(lineList.get(8)).build())
                .paidAmount(Integer.parseInt(lineList.get(10)))
                .unpaidAmount(Integer.parseInt(lineList.get(9)) - Integer.parseInt(lineList.get(10)))
                .firstLend(CollectionUtils.isNotEmpty(lendOrders) ? 2 : 1)
                .build();
        lendInfos.add(lendInfo);
    }


    /**
     * 组装权益支付流水文件内容
     * @param lineList  文件内容
     * @param reconFileConfig  配置文件
     * @param primeFundOrders  权益支付流水文件内容
     */
    private void addPrimeFundOrder(List<String> lineList, ReconFileConfig reconFileConfig, List<FileInfo> primeFundOrders) {

        LendOrderExt lendOrderExt = lendBasicService.queryExtByEquityOrderNo(lineList.get(2));
        if(lendOrderExt != null){
            // 根据第三方订单号和渠道查询借阅订单
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendOrderExt.getSerial(),SystemConstant.DXM_ROUTENAME);
            PrimeFundOrder primeFundOrder = PrimeFundOrder.builder()
                    .customerId(Long.valueOf(lendOrder.getCuid()))
                    .instPrimeOrderId(lendOrderExt.getChannelEquityOrderNo())
                    .instPayNo(lineList.get(2))
                    .bizOrderType(Integer.parseInt(lineList.get(3)))
                    .profitAmount(Long.valueOf(lineList.get(4)))
                    .build();
            primeFundOrders.add(primeFundOrder);
        }else{
            PrimeFundOrder primeFundOrder = PrimeFundOrder.builder()
                    .customerId(Long.valueOf(lineList.get(0)))
                    .instPrimeOrderId(lineList.get(1))
                    .instPayNo(lineList.get(2))
                    .bizOrderType(Integer.parseInt(lineList.get(3)))
                    .profitAmount(Long.valueOf(lineList.get(4)))
                    .build();
            primeFundOrders.add(primeFundOrder);
        }
        logger.info("组装的权益流水文件：primeFundOrders={}", primeFundOrders);
    }

    private void writeToLocal(List<FileInfo> dataList, ReconFileConfig reconFileConfig, String fileType) {
        List<String> context = configFilePushDataService.buildContext(dataList, reconFileConfig.getChannel(), reconFileConfig.getFileType());
        String localTempFilePath = String.format("%s/%s/%s", DxmFileUtil.TMP_PATH, fileType, reconFileConfig.getFilePreFix());
        BufferedWriter bufferedWriter = null;
        try {
            File file = new File(String.format("%s/%s", DxmFileUtil.TMP_PATH, fileType));
            if (!file.exists()) {
                file.mkdirs();
            }
            //数据按行写入本地
            FileUtils.writeLines(new File(localTempFilePath), context, true);
        } catch (Exception e) {
            logger.error(reconFileConfig.getChannel() + "生成文件异常.", e);
            throw new RuntimeException("生成文件异常.", e);
        } finally {
            try {
                if (bufferedWriter != null) {
                    bufferedWriter.close();
                }
            } catch (Exception e) {
                logger.error("关闭bufferedWriter异常.", e);
            }
        }
    }

}
