package cn.caijiajia.channelcore.difference.didi.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.*;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.didi.config.DidiFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayBO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.userinfo.DidiUserLendAndRepayInfo;
import cn.caijiajia.channelcore.difference.didi.processor.pipeline.DidiFilePushSftpPipeline;
import cn.caijiajia.channelcore.enums.RepayTypeEnum;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.micrometer.core.instrument.util.IOUtils;
import lombok.SneakyThrows;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

import static cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant.*;


@Service
public class DidiFilePushDataService {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;
    @Autowired
    private OssService ossService;
    @Autowired
    private TradeBatchFileService tradeBatchFileService;
    @Autowired
    private TradeBatchDetailFileService tradeBatchDetailFileService;
    @Autowired
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Autowired
    private DidiFilePushSftpPipeline didiFilePushSftpPipeline;
    @Autowired
    private ITradeBatchDetailFileService tradeBatchDetailFileServiceImpl;
    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;
    @Autowired
    private DidiFilePushPropertiesConfig didiFilePushPropertiesConfig;
    @Autowired
    private RepayOrderWrapMapper repayOrderWrapMapper;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private DidiLendInfoService didiLendInfoService;

    public static final String SIMPLE_DATE_TIME_FORMAT_ONE = "yyyy-MM-dd HH:mm:ss";

    /**
     * 上传文件
     *
     * @param batchNo
     * @param fileName
     * @param fileType
     * @param channel
     * @throws RuntimeException
     */
    @Transactional(transactionManager = "transactionManager")
    public void filePushSftp(String batchNo, String fileName, String fileType, String channel)
            throws RuntimeException {
        List<TradeBatchFile> tradeBatchFiles = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
        if (tradeBatchFiles.isEmpty()) {
            logger.info(">>>tradeBatchFile DDJR 对账文件为空,忽略! batchNo:{},fileType:{}", batchNo, fileType);
            return;
        }
        if (tradeBatchFiles.size() > 1) {
            logger.warn(">>>警告,DDJR 对账文件不应该有多个,fileType:{},batchNo:{}", fileType, batchNo);
        }
        TradeBatchFile batchFile = tradeBatchFiles.get(0);
        TradeBatchDetailFile batchDetailFile = tradeBatchDetailFileServiceImpl
                .findAllByChannelAndBatchUuid(channel, batchFile.getFileUuid());
        if (null == batchDetailFile) {
            logger.info("tradeBatchDetailFile DDJR 对账文件内容为空,忽略! batchNo:{},fileType:{},channel:{}", batchNo, fileType, channel);
            return;
        }

        String contextStr = batchDetailFile.getContext();
        if (contextStr.startsWith(bucketName)) {
            String[] contextArray = contextStr.split(":");
            InputStream is = ossService.downloadFile(contextArray[0],
                    contextArray[1]);
            contextStr = IOUtils.toString(is);
            logger.info("DDJR contextArray={},contextStr={}", contextArray, contextStr);
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    logger.error(" io close error ", e);
                }
            }
        }

        JSONArray context = JSONArray.parseArray(contextStr);
        logger.info("DDJR JSONArray context={}", JSONObject.toJSON(context));
        if (context.isEmpty()) {
            logger.info(">>DDJR JSON序列化对象为空,value:{}", batchDetailFile.getContext());
        }

        //////
        DidiFilePushPropertiesConfig.DidiFilePushObj filePush = null; //当前文件 properties配置
        for (DidiFilePushPropertiesConfig.DidiFilePushObj didiFilePushObj :
                didiFilePushPropertiesConfig.getDidiFilePushList()) {
            if (didiFilePushObj.getFileType().equals(fileType)) {
                filePush = didiFilePushObj;
                break;
            }
        }

        ////// SFTP 连接 ..
        FtpSupport ftpSupport = new SftpCommons();
        try {
            ftpSupport.connect(didiFilePushPropertiesConfig.getServiceIp(), didiFilePushPropertiesConfig.getServicePort(),
                    didiFilePushPropertiesConfig.getUser(), didiFilePushPropertiesConfig.getPws());
            logger.info("DDJR打开sftp成功！");
        } catch (RuntimeException e) {
            logger.error("DDJR打开sftp异常", e);
        }

        String fileDate = this.getDateReduce(batchNo);

        //本地临时文件路径
        String localTempFilePath = String.format("%s/%s", didiFilePushPropertiesConfig.getTmpfilePath(),
                String.format(filePush.getToDirectoryFilePrefix(), fileDate));
        BufferedWriter bufferedWriter = null;
        try {
            Iterator<Object> it = context.iterator();
            bufferedWriter = Files.newBufferedWriter(Paths.get(localTempFilePath), Charset.forName("UTF-8"));
            while (it.hasNext()) {
                String lineData = (String) it.next();
                logger.info("DDJR bufferedWriter lineData={}", lineData);
                bufferedWriter.write(lineData);
                bufferedWriter.newLine();
            }
        } catch (Exception e) {
            logger.error("DDJR 生成文件异常.", e);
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

        FileInputStream stpPutInp = null;
        File file = new File(localTempFilePath);
        try {
            logger.info("DDJR 开始上传文件,本地文件:{}", localTempFilePath);
            stpPutInp = new FileInputStream(file);
            String ftpPath = String.format("%s%s/", filePush.getToDirectory(), fileDate);
            // dst 全路径 带文件格式
            String dst = String.format("%s%s", ftpPath,
                    String.format(filePush.getToDirectoryFilePrefix(), fileDate));
            logger.info("DDJR file push ftpPath={},dst={}", ftpPath, dst);
            // //创建目录
            ftpSupport.mkdirs(ftpPath);
            ftpSupport.put(stpPutInp, dst);
            logger.info("DDJR 上传文件成功 dst:{}", dst);
            cleanUp(file);
            stpPutInp.close();
            ftpSupport.disconnect();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("DDJR 操作文件异常", e);
        } finally {
            try {
                if (stpPutInp != null) {
                    stpPutInp.close();
                }
            } catch (IOException e) {
                logger.error("关闭流异常", e);
            }
            cleanUp(file);
            ftpSupport.disconnect();
        }
        ;
        //持久化更新
        TradeBatchFile updatebatchFile = new TradeBatchFile();
        updatebatchFile.setId(batchFile.getId());
        updatebatchFile.setUpdatedAt(new Date());
        updatebatchFile.setProcessStatus(TradeBatchProcessStatusEnum.S.name());
        tradeBatchFileService.updateByPrimaryKeySelective(updatebatchFile);

    }

    /**
     * 生成待上传文件
     *
     * @param batchNo
     * @param fileOssBuketName
     * @param fileName
     * @param fileType
     * @param ossAddress
     * @throws RuntimeException
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public void readFileDataPersistence(String batchNo, String fileOssBuketName,
                                        String fileName, String fileType, String ossAddress) throws RuntimeException {
        logger.info(">>>DDJR 解析 batchNo:{}, fileType:{}, buketNam:{}, fileName:{}, ossAddress:{}, ",
                batchNo, fileType, fileOssBuketName, fileName, ossAddress);
        //////
        List<TradeBatchFile> batchList = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(RouteName_Code, fileType, batchNo);
        if (!batchList.isEmpty()) {
            logger.info(">>>DDJR 检测到 {},{},{} 已存在! 忽略.", fileType, fileName, batchNo);
            return;
        }

        List<String> dataList = new ArrayList<>();
        ObjectListing listing = ossService.listObjects(fileOssBuketName, ossAddress);
        if (listing.getObjectSummaries().isEmpty()) {
            logger.warn(">>>DDJR 检测到 {},{} 内容为空!", fileOssBuketName, ossAddress);
            List<String> data = new ArrayList<>();
            //借款
            if (FILE_TYPE_LEND.equals(fileType)) {
                data = this.handleEmptyLendData();
            }
            //还款
            if (FILE_TYPE_REPAY.equals(fileType)) {
                data = this.handleEmptyRepayData();
            }
            if (CollectionUtils.isNotEmpty(data)) {
                dataList.addAll(data);
            }
        } else {
            List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                if (ossAddress.equals(ossObjectSummary.getKey())) {
                    logger.warn("DDJR 非文件路径舍弃,path={}", ossObjectSummary.getKey());
                    continue;
                }
                ossObjectSummaries.add(ossObjectSummary);
            }

            if(CollectionUtils.isEmpty(ossObjectSummaries)){
                logger.warn(">>>DDJR 检测到 {},{} 内容为空!", fileOssBuketName, ossAddress);
            }
            logger.info("DDJR 文件对账文件数量.size={},fileType={}",ossObjectSummaries.size(),fileType);
            for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
                ObjectMetadata metadata = ossService.getObjectMetadata(ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                logger.info("DDJR对账文件OSS fileType={},bucketName={},key={},metadata={}", fileType, ossObjectSummary.getBucketName(), ossObjectSummary.getKey(), JSON.toJSON(metadata));

                InputStream inputStream = null;
                Reader reader = null;
                List<String> data = new ArrayList<>();
                try {
                    logger.info(">>>>>DDJR 开始下载OSS桶 , bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    inputStream = ossService.downloadFile(fileOssBuketName, ossObjectSummary.getKey());
                    reader = new InputStreamReader(inputStream, "UTF-8");
                    @SuppressWarnings("resource")
                    CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                    logger.info("DDJR csvParser.getRecordNumbe={},fileType={}", csvParser.getRecordNumber(), fileType);
                    //借款
                    if (FILE_TYPE_LEND.equals(fileType)) {
                        data = this.handleLendData(csvParser, batchNo, fileType);
                    }

                    //还款
                    if (FILE_TYPE_REPAY.equals(fileType)) {
                        data = this.handleRepayData(csvParser, batchNo, fileType);
                    }
                    if (CollectionUtils.isNotEmpty(data)) {
                        dataList.addAll(data);
                    }
                    reader.close();
                    inputStream.close();
                } catch (Exception e) {
                    logger.warn("DDJR 解析文件异常", e);
                    throw new RuntimeException("Didi 解析文件异常", e);
                } finally {
                    try {
                        if (null != reader) {
                            reader.close();
                        }
                        if (null != inputStream) {
                            inputStream.close();
                        }
                    } catch (IOException e) {
                        logger.error("Didi 关闭流异常", e);
                    }
                }

            }
        }

        logger.info("DDJR 文件对账记录数量.size={},fileType={}",dataList.size(),fileType);
        String contentMd5 = UUID.randomUUID().toString();

        String accountStr = AliyunVaultContext.getAccount();
        String osskeyName = StrUtil.format("channelcore/batchfile/DDJR/{}/{}", batchNo, contentMd5);
        try {
            if (!accountStr.equals("default")) {
                AliyunVaultContext.setAccount("default");
            }
            ossService.uploadFile(bucketName, osskeyName, new ByteArrayInputStream(JSON.toJSONString(dataList).getBytes()),
                    MediaType.APPLICATION_JSON_VALUE);
        } finally {
            AliyunVaultContext.setAccount(accountStr);
        }
        ;
        ///////
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(fileOssBuketName + "/" + ossAddress);
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(RouteName_Code);
        batchFile.setCreatedAt(new Date());
        batchFile.setUpdatedAt(batchFile.getCreatedAt());
        batchFile.setFileName(fileName);
        batchFile.setFileType(fileType);
        batchFile.setFileUuid(contentMd5);
        batchFile.setProcessStatus(TradeBatchProcessStatusEnum.P.name());//处理中
        batchFile.setFileTransfer(TradeBatchFileTransfer.O.name());//文件是 [输出|输入]
        batchFile.setSuperiorNo(batchFile.getFileUuid());
        tradeBatchFileService.insert(batchFile);
        //////
        TradeBatchDetailFile batchDetail = new TradeBatchDetailFile();
        batchDetail.setBatchNo(batchFile.getBatchNo());
        batchDetail.setBatchUuid(batchFile.getFileUuid());
        batchDetail.setChannel(batchFile.getChannel());
        batchDetail.setCreatedAt(batchFile.getCreatedAt());
        batchDetail.setUpdatedAt(batchFile.getCreatedAt());
        batchDetail.setContext(StrUtil.format("{}:{}", bucketName, osskeyName));
        tradeBatchDetailFileService.insert(batchDetail);

        List<TradeBatchFile> batchFileList = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(RouteName_Code, fileType, batchNo);
        if (null == batchFileList || batchFileList.isEmpty()) {
            logger.info(">>>DDJR 检测到 fileType:{} 文件为空! batchNo:{} 忽略.", fileType, batchNo);
            return;
        }
        ;
        JSONObject facts = new JSONObject();
        facts.put("batchNo", batchNo);
        facts.put("fileName", fileName);
        facts.put("fileType", fileType);
        facts.put("channel", RouteName_Code);
        commonPipelineServiceImpl.pushPipeline(UUID.fastUUID().toString(), facts, didiFilePushSftpPipeline);
    }

    ;


    /**
     * 借（放）款明细处理
     */
    private List<String> handleLendData(CSVParser csvParser, String batchNo, String fileType) throws Exception {
        List<String> data = new ArrayList<>();
        //已处理订单号
        List<String> hasOrders = new ArrayList<>();
        // 序号
        int serialNo = 0;
        //总支用额
        int totalAmount = 0;
        // 明细标题
        Object[] lineTitle = new Object[6];
        lineTitle[0] = "支用唯一标识";
        lineTitle[1] = "支用金额";
        lineTitle[2] = "用户姓名";
        lineTitle[3] = "银行预留手机号";
        lineTitle[4] = "支用时间";
        lineTitle[5] = "支用状态";
        data.add(this.addDelimiter(Arrays.asList(lineTitle), ","));
        for (CSVRecord csvRecord : csvParser) {
            logger.info("DDJR handleLendData doing...");

            Iterator<String> lineStr = csvRecord.iterator();
            // 转list
            List<String> lineList = this.transList(lineStr);
            logger.info("DDJR handleRepayData batchNo={},fileType={},lineList={}", batchNo, fileType, lineList);
            // 批次号坐标
            int batchNoIndex = csvRecord.size() - 1;
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                logger.info("DDJR {}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
                        csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }
            Object[] lineData = new Object[6];
            String innerLendOrderId = lineList.get(0);
            // 订单维度借款文件
            if (hasOrders.contains(innerLendOrderId)) {
                continue;
            } else {
                hasOrders.add(innerLendOrderId);
            }
            //用户借还款信息
            DidiUserLendAndRepayInfo liantongUserLendAndRepayInfo = this.getUserLendAndRepayInfo(innerLendOrderId, "");
            //支用唯一标识
            lineData[0] = liantongUserLendAndRepayInfo.getOutLendOrderId();

            //支用金额
            int amount = Integer.valueOf(lineList.get(2));
            lineData[1] = amount;
            totalAmount += amount;

            //用户姓名
            lineData[2] = liantongUserLendAndRepayInfo.getName();

            //银行预留手机号
            lineData[3] = liantongUserLendAndRepayInfo.getBankMobile();

            //支用时间
            lineData[4] = new SimpleDateFormat(SIMPLE_DATE_TIME_FORMAT_ONE).format(liantongUserLendAndRepayInfo.getLentTime());

            //支用状态
            lineData[5] = didiLendInfoService.getLendStatus(liantongUserLendAndRepayInfo.getLoanStatus());

            data.add(this.addDelimiter(Arrays.asList(lineData), ","));
            serialNo++;
        }
        logger.info("DDJR 借款文件数据data={}", data);
        List<String> result = new ArrayList<>();

        //首行标题
        List<Object> firstLineTitle = new ArrayList<>();
        firstLineTitle.add("总记录数");
        firstLineTitle.add("总支用额");
        result.add(this.addDelimiter(firstLineTitle, ","));
        //首行数据
        List<Object> firstLineData = new ArrayList<>();
        firstLineData.add(serialNo);
        firstLineData.add(totalAmount);
        result.add(this.addDelimiter(firstLineData, ","));

        result.addAll(data);

        logger.info("DDJR 借款文件数据result={}", result);
        return result;
    }

    /**
     * 借（放）款明细处理
     */
    private List<String> handleEmptyLendData() {
        List<String> data = new ArrayList<>();
        // 序号
        int serialNo = 0;
        //总支用额
        int totalAmount = 0;
        // 明细标题
        Object[] lineTitle = new Object[6];
        lineTitle[0] = "支用唯一标识";
        lineTitle[1] = "支用金额";
        lineTitle[2] = "用户姓名";
        lineTitle[3] = "银行预留手机号";
        lineTitle[4] = "支用时间";
        lineTitle[5] = "支用状态";
        data.add(this.addDelimiter(Arrays.asList(lineTitle), ","));
        //首行标题
        List<Object> firstLineTitle = new ArrayList<>();
        firstLineTitle.add("总记录数");
        firstLineTitle.add("总支用额");
        //首行数据
        List<Object> firstLineData = new ArrayList<>();
        firstLineData.add(serialNo);
        firstLineData.add(totalAmount);

        List<String> result = new ArrayList<>();
        result.add(this.addDelimiter(firstLineTitle, ","));
        result.add(this.addDelimiter(firstLineData, ","));
        result.addAll(data);

        logger.info("DDJR 借款文件数据result={}", result);
        return result;
    }


    /**
     * 还款明细处理
     */
    private List<String> handleRepayData(CSVParser csvParser, String batchNo, String fileType) throws Exception {
        List<String> data = new ArrayList<>();
        // 序号
        int serialNo = 0;
        //总还款额
        int totalAmount = 0;
        // 明细标题
        Object[] lineTitle = new Object[7];
        lineTitle[0] = "还款单号";
        lineTitle[1] = "还款金额";
        lineTitle[2] = "用户姓名";
        lineTitle[3] = "银行预留手机号";
        lineTitle[4] = "还款时间";
        lineTitle[5] = "支用唯一标识";
        lineTitle[6] = "还款类型";
        data.add(this.addDelimiter(Arrays.asList(lineTitle), ","));

        // 还款明细
        Map<String, DidiRepayBO> map = this.handlePayData(csvParser, batchNo, fileType);

        Iterator<Map.Entry<String, DidiRepayBO>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, DidiRepayBO> entry = iterator.next();

            //还呗还款交易号
            String innerRepaySerial = entry.getKey();
            DidiRepayBO didiRepayBO = entry.getValue();
            //还呗借款单号
            String innerLendOrderId = didiRepayBO.getOrderNo();

            //用户借还款信息
            DidiUserLendAndRepayInfo didiUserLendAndRepayInfo = this.getUserLendAndRepayInfo(innerLendOrderId, innerRepaySerial);

            // 明细每行数据
            Object[] lineData = new Object[7];
            //当期还款金额
            totalAmount += didiRepayBO.getOrderAmount();

            //外部借款单号
            String outLendOrderId = didiUserLendAndRepayInfo.getOutLendOrderId();

            //外部还款单号
            String outRepaySerial = didiUserLendAndRepayInfo.getOutRepaySerial();

            //滴滴还款订单号(防止一笔批扣流水包含多笔借据无法入账的问题)
            lineData[0] = StringUtils.isEmpty(outRepaySerial) ? innerRepaySerial + innerLendOrderId : outRepaySerial;

            //还款金额
            lineData[1] = didiRepayBO.getOrderAmount();

            //用户姓名
            lineData[2] = didiUserLendAndRepayInfo.getName();

            //银行预留手机号
            lineData[3] = didiUserLendAndRepayInfo.getBankMobile();

            //还款时间
            lineData[4] = didiRepayBO.getRepayTime();

            //支用唯一标识
            lineData[5] = outLendOrderId;

            //还款类型
            lineData[6] = this.getRepayType(didiRepayBO.getRepayType());

            data.add(this.addDelimiter(Arrays.asList(lineData), ","));
            serialNo++;

        }

        logger.info("DDJR 还款文件数据data={}", data);
        List<String> result = new ArrayList<>();

        //首行标题
        List<Object> firstLineTitle = new ArrayList<>();
        firstLineTitle.add("总记录数");
        firstLineTitle.add("总还款额");
        result.add(this.addDelimiter(firstLineTitle, ","));
        //首行数据
        List<Object> firstLineData = new ArrayList<>();
        firstLineData.add(serialNo);
        firstLineData.add(totalAmount);
        result.add(this.addDelimiter(firstLineData, ","));

        result.addAll(data);
        logger.info("DDJR 还款文件数据result={}", result);
        return result;
    }

    /**
     * 还款明细处理
     */
    private List<String> handleEmptyRepayData()  {
        List<String> data = new ArrayList<>();
        // 序号
        int serialNo = 0;
        //总还款额
        int totalAmount = 0;
        // 明细标题
        Object[] lineTitle = new Object[7];
        lineTitle[0] = "还款单号";
        lineTitle[1] = "还款金额";
        lineTitle[2] = "用户姓名";
        lineTitle[3] = "银行预留手机号";
        lineTitle[4] = "还款时间";
        lineTitle[5] = "支用唯一标识";
        lineTitle[6] = "还款类型";
        data.add(this.addDelimiter(Arrays.asList(lineTitle), ","));
        //首行标题
        List<Object> firstLineTitle = new ArrayList<>();
        firstLineTitle.add("总记录数");
        firstLineTitle.add("总还款额");

        //首行数据
        List<Object> firstLineData = new ArrayList<>();
        firstLineData.add(serialNo);
        firstLineData.add(totalAmount);

        List<String> result = new ArrayList<>();
        result.add(this.addDelimiter(firstLineTitle, ","));
        result.add(this.addDelimiter(firstLineData, ","));
        result.addAll(data);
        logger.info("DDJR 还款文件数据result={}", result);
        return result;
    }

    //处理还款明细
    private Map<String, DidiRepayBO> handlePayData(CSVParser csvParser, String batchNo, String fileType) throws Exception {
        Map<String, DidiRepayBO> map = new HashMap();
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 转list
            List<String> lineList = this.transList(lineStr);

            logger.info("DDJR handleRepayData batchNo={},fileType={},lineList={}", batchNo, fileType, lineList);
            int batchNoIndex = lineList.size() - 1; // 批次号坐标

            ///// 判断 ‘批次号’ 值是否与今天批次号相等
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                logger.info("DDJR {}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
                        csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }

            //借款单号
            String orderNo = lineList.get(0);
            //还款单号
            String repayNo = lineList.get(2);
            //
            DidiRepayBO liantongRepayBO =
                    map.get(repayNo) == null ? new DidiRepayBO() : map.get(repayNo);

            //内部借款订单号
            liantongRepayBO.setOrderNo(orderNo);
            //内部还款单号
            liantongRepayBO.setInnerRepaySerial(repayNo);
            //还款时间
            liantongRepayBO.setRepayTime(lineList.get(3));
            //当期还款金额
            Integer stageAmount = this.transToInteger(lineList.get(4))
                    + this.transToInteger(lineList.get(5))
                    + this.transToInteger(lineList.get(6))
                    + this.transToInteger(lineList.get(7))
                    + this.transToInteger(lineList.get(8))
                    + this.transToInteger(lineList.get(9));

            List<DidiRepayBO.StageInfo> stageInfoList =
                    CollectionUtils.isEmpty(liantongRepayBO.getStageInfoList()) ? new ArrayList<>() : liantongRepayBO.getStageInfoList();
            stageInfoList.add(
                    DidiRepayBO.StageInfo.builder()
                            .amount(stageAmount)
                            .installmentNo(lineList.get(1))
                            .build()
            );
            liantongRepayBO.setStageInfoList(stageInfoList);
            liantongRepayBO.setOrderAmount((liantongRepayBO.getOrderAmount() == null ? 0 : liantongRepayBO.getOrderAmount()) + stageAmount);

            //还款类型
            liantongRepayBO.setRepayType(lineList.get(22));

            map.put(repayNo, liantongRepayBO);
        }
        return map;
    }


    private List<String> transList(Iterator<String> lineStr) {
        List<String> list = new ArrayList<>();
        while (lineStr.hasNext()) {
            list.add(lineStr.next());
        }
        return list;
    }


    /**
     * @param innerLendOrderNo hb 借款单号
     * @param innerRepaySerial hb 还款流水号
     * @return 还呗借据流水号   外部借据号
     * 还呗还款流水号   外部还款流水号
     */
    private DidiUserLendAndRepayInfo getUserLendAndRepayInfo(String innerLendOrderNo, String innerRepaySerial) {
        String channel = RouteName_Code;
        logger.info("DDJR getUserLendAndRepayInfo params:innerLendOrderNo={},innerRepaySerial={},channel={}", innerLendOrderNo, innerRepaySerial, channel);
        DidiUserLendAndRepayInfo liantongUserLendAndRepayInfo = DidiUserLendAndRepayInfo.builder()
                .innerLendOrderId(innerLendOrderNo)
                .innerRepaySerial(innerRepaySerial)
                .build();

        //借款
        if (StringUtils.isNotEmpty(innerLendOrderNo)) {
            LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNoAndChannel(innerLendOrderNo, channel);
            if (lendOrder != null) {
                //用户id
                liantongUserLendAndRepayInfo.setUserNo(lendOrder.getCuid());
                //外部借款订单号
                liantongUserLendAndRepayInfo.setOutLendOrderId(lendOrder.getSerial());
                //银行卡号
                liantongUserLendAndRepayInfo.setBankCardNo(lendOrder.getBankCardNo());
                //期数
                liantongUserLendAndRepayInfo.setStage(lendOrder.getStage());
                //资方id
                LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(lendOrder.getSerial(), channel);
                liantongUserLendAndRepayInfo.setAssetId(lendOrderExt == null ? "" : lendOrderExt.getAssetId());
                //放款时间
                liantongUserLendAndRepayInfo.setLentTime(lendOrder.getLentTime());
                //借款状态
                liantongUserLendAndRepayInfo.setLoanStatus(lendOrder.getLoanStatus());
                // 订单对应的银行卡信息
                BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(lendOrder.getCuid(), RouteName_Code, lendOrder.getBankCardNo());
                if (bindCard != null) {
                    liantongUserLendAndRepayInfo.setBankMobile(bindCard.getMobile());
                }
            }
        }

        // 还款信息
        if (StringUtils.isNotEmpty(innerRepaySerial)) {
            RepayOrder repayOrder = repayOrderWrapMapper.queryByInnerSerial(innerRepaySerial);
            if (null != repayOrder) {
                //用户id
                liantongUserLendAndRepayInfo.setUserNo(repayOrder.getCuid());
                //外部还款订单号
                liantongUserLendAndRepayInfo.setOutRepaySerial(repayOrder.getSerial());
                //还款来源
                liantongUserLendAndRepayInfo.setRepayFrom(repayOrder.getRepayFrom());
            }
        }

        //用户信息
        if (StringUtils.isNotEmpty(liantongUserLendAndRepayInfo.getUserNo())) {
            UserInfo userInfo = userInfoWrapMapper.queryByCuidAndChannel(liantongUserLendAndRepayInfo.getUserNo(), RouteName_Code);
            if (userInfo != null) {
                liantongUserLendAndRepayInfo.setName(userInfo.getName());
                liantongUserLendAndRepayInfo.setMobile(userInfo.getMobile());
            }
        }

        logger.info("DDJR getUserLendAndRepayInfo vivoUserLendAndRepayInfo={}", JSONObject.toJSON(liantongUserLendAndRepayInfo));
        return liantongUserLendAndRepayInfo;
    }


    private String addDelimiter(List<Object> list, String delimiter) {
        String result = StringUtils.join(list.toArray(), delimiter);
        logger.info("DDJR 对账文件处理 list:{},delimiter:{},result={}", list, delimiter, result);
        return result;
    }

    /**
     * 还款明细
     *
     * @param amount        还款金额
     * @param installmentNo 分期数
     * @param loanNo        借款单号
     */
    private List getRepayInfo(Object amount, String installmentNo, String loanNo) {
        Map result = new HashMap();
        List<Map> infoList = new ArrayList<>();
        Map info = new HashMap();
        info.put("amount", amount);
        info.put("installmentNo", installmentNo);
        infoList.add(info);

        result.put("info", infoList);
        result.put("loanNo", loanNo);

        return Arrays.asList(result);
    }


    private Integer transToInteger(String number) {
        return StringUtils.isEmpty(number) ? 0 : Integer.valueOf(number);
    }


    // 还款类型  1-主动还款，2-代扣还款，3-线下还款
    private int getRepayType(String repayForm) {
        if (RepayTypeEnum.MANUAL_REPAY.name().equals(repayForm)) {
            return 1;
        }

        if (RepayTypeEnum.AUTO_DEDUCT.name().equals(repayForm)
                || RepayTypeEnum.MANUAL_PARTIAL_DEDUCT.name().equals(repayForm)
                || RepayTypeEnum.MANUAL_DEDUCT_ALL.name().equals(repayForm)) {
            return 2;
        }

        if (RepayTypeEnum.OFFLINE_REPAY.name().equals(repayForm)) {
            return 3;
        }

        return 2;
    }

    private String getDateReduce(String batchNo) {
        String date;
        try {
            date = DateUtil.getDateAddN(batchNo, -1);
        } catch (Exception e) {
            logger.error("解析日期异常.", e);
            throw new RuntimeException("解析日期异常.", e);
        }
        return date;
    }

    @SneakyThrows
    private void cleanUp(File file) {
        if (!file.delete()) {
            logger.warn("file {} cleanUp error", file.getPath());
        }
        logger.info("file {} cleanUp success", file.getPath());
    }
}
