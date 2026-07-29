package cn.caijiajia.channelcore.difference.skzx.service.repay;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.skzx.config.SkzxFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxRepayBo;
import cn.caijiajia.channelcore.difference.skzx.processor.pipeline.SkzxFilePushSftpPipeline;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import static cn.caijiajia.channelcore.constants.SystemConstant.SKZX_ROUTENAME;


@Service
public class SkzxFilePushDataService {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;
    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;
    @Autowired
    private ITradeBatchDetailFileService tradeBatchDetailFileServiceImpl;
    @Autowired
    private OssService ossService;
    @Autowired
    private TradeBatchFileService tradeBatchFileService;
    @Autowired
    private TradeBatchDetailFileService tradeBatchDetailFileService;
    @Autowired
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Autowired
    private SkzxFilePushSftpPipeline skzxFilePushSftpPipeline;
    @Autowired
    private SkzxFilePushPropertiesConfig skzxFilePushPropertiesConfig;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;
    @Autowired
    private RepayOrderWrapMapper repayOrderWrapMapper;

    /**
     * 上传文件
     *
     * @param batchNo
     * @param fileType
     * @param channel
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public void filePushSftp(String batchNo, String fileType, String channel)
            throws RuntimeException {
        List<TradeBatchFile> tradeBatchFiles = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
        if (tradeBatchFiles.isEmpty()) {
            logger.info(">>>tradeBatchFile SKZX 对账文件为空,忽略! batchNo:{},fileType:{}", batchNo, fileType);
            return;
        }
        if (tradeBatchFiles.size() > 1) {
            logger.warn(">>>警告 SKZX 对账文件不应该有多个,fileType:{},batchNo:{}", fileType, batchNo);
        }
        TradeBatchFile batchFile = tradeBatchFiles.get(0);
        TradeBatchDetailFile batchDetailFile = tradeBatchDetailFileServiceImpl
                .findAllByChannelAndBatchUuid(channel, batchFile.getFileUuid());
        if (null == batchDetailFile) {
            logger.info("tradeBatchDetailFile SKZX 对账文件内容为空,忽略! batchNo:{},fileType:{},channel:{}", batchNo, fileType, channel);
            return;
        }

        String contextStr = batchDetailFile.getContext();
        if (contextStr.startsWith(bucketName)) {
            String[] contextArray = contextStr.split(":");
            InputStream is = ossService.downloadFile(contextArray[0],
                    contextArray[1]);
            contextStr = IOUtils.toString(is);
            logger.info("SKZX contextArray={},contextStr={}", contextArray, contextStr);
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    logger.error(" io close error ", e);
                }
            }
        }

        JSONArray context = JSON.parseArray(contextStr);
        logger.info("SKZX JSONArray context={}", JSON.toJSON(context));
        if (context.isEmpty()) {
            logger.info(">>SKZX JSON序列化对象为空,value:{}", batchDetailFile.getContext());
        }

        //////
        SkzxFilePushPropertiesConfig.SkzxFilePushObj filePush = null; //当前文件 properties配置
        for (SkzxFilePushPropertiesConfig.SkzxFilePushObj skzxFilePushObj :
                skzxFilePushPropertiesConfig.getDidiFilePushList()) {
            if (skzxFilePushObj.getFileType().equals(fileType)) {
                filePush = skzxFilePushObj;
                break;
            }
        }

        String fileDate = this.getDateReduce(batchNo);

        //本地临时文件路径
        assert filePush != null;
        String localTempFilePath = String.format("%s%s", skzxFilePushPropertiesConfig.getTmpfilePath(),
                filePush.getToDirectoryFilePrefix());

        String localMd5TempFilePath = String.format("%s%s", skzxFilePushPropertiesConfig.getTmpfilePath(),
                filePush.getToDirectoryMd5Prefix());

        BufferedWriter bufferedWriter = null;
        BufferedWriter md5BufferedWriter = null;

        try {
            StringBuilder sb = new StringBuilder();
            Iterator<Object> it = context.iterator();
            while (it.hasNext()) {
                String lineData = (String) it.next();
                sb.append(lineData).append("\n");
            }
            bufferedWriter = Files.newBufferedWriter(Paths.get(localTempFilePath), StandardCharsets.UTF_8);
            bufferedWriter.write(sb.toString());
            bufferedWriter.close();

            String md5Hex = MD5Util.md5Hex(sb.toString());
            md5BufferedWriter = Files.newBufferedWriter(Paths.get(localMd5TempFilePath), StandardCharsets.UTF_8);
            md5BufferedWriter.write(md5Hex);
            md5BufferedWriter.close();
        } catch (IOException e) {
            logger.error("SKZX 生成文件异常.", e);
            e.printStackTrace();
        } finally {
            try {
                if (bufferedWriter != null) {
                    bufferedWriter.close();
                }
                if (md5BufferedWriter != null) {
                    md5BufferedWriter.close();
                }
            } catch (Exception e) {
                logger.error("关闭bufferedWriter异常.", e);
            }
        }

        ////// SFTP 连接 ..
        FtpSupport ftpSupport = new SftpCommons();
        try {
            ftpSupport.connect(skzxFilePushPropertiesConfig.getServiceIp(), skzxFilePushPropertiesConfig.getServicePort(),
                    skzxFilePushPropertiesConfig.getUser(), skzxFilePushPropertiesConfig.getPws());
            logger.info("SKZX 打开sftp成功！");
        } catch (RuntimeException e) {
            logger.error("SKZX 打开sftp异常", e);
        }

        FileInputStream stpPutInp = null;
        FileInputStream md5FtpPutInp = null;
        File file = new File(localTempFilePath);
        File md5File = new File(localMd5TempFilePath);
        try {
            logger.info("SKZX 开始上传文件,本地文件:{}", localTempFilePath);
            String ftpPath = String.format("%s%s/", filePush.getToDirectory(), fileDate);
            //创建目录
            ftpSupport.mkdirs(ftpPath);

            stpPutInp = new FileInputStream(file);
            String dst = String.format("%s%s", ftpPath, filePush.getToDirectoryFilePrefix());
            logger.info("SKZX file push ftpPath={},dst={}", ftpPath, dst);
            ftpSupport.put(stpPutInp, dst);
            logger.info("SKZX 上传文件成功 dst:{}", dst);
            this.cleanUp(file);
            stpPutInp.close();

            md5FtpPutInp = new FileInputStream(md5File);
            String md5Dst = String.format("%s%s", ftpPath, filePush.getToDirectoryMd5Prefix());
            logger.info("SKZX md5 file push ftpPath={},dst={}", ftpPath, md5Dst);
            ftpSupport.put(md5FtpPutInp, md5Dst);
            logger.info("SKZX 上传md5文件成功 dst:{}", md5Dst);
            this.cleanUp(md5File);
            md5FtpPutInp.close();

            ftpSupport.disconnect();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("SKZX 操作文件异常", e);
        } finally {
            try {
                if (stpPutInp != null) {
                    stpPutInp.close();
                }
                if (md5FtpPutInp != null) {
                    stpPutInp.close();
                }
            } catch (IOException e) {
                logger.error("关闭流异常", e);
            }
            this.cleanUp(file);
            this.cleanUp(md5File);
            ftpSupport.disconnect();
        }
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
        logger.info(">>>SKZX 解析 batchNo:{}, fileType:{}, buketNam:{}, fileName:{}, ossAddress:{}, ",
                batchNo, fileType, fileOssBuketName, fileName, ossAddress);
        //////
        List<TradeBatchFile> batchList = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(SKZX_ROUTENAME, fileType, batchNo);
        if (!batchList.isEmpty()) {
            logger.info(">>>SKZX 检测到 {},{},{} 已存在! 忽略.", fileType, fileName, batchNo);
            return;
        }

        ObjectListing listing = ossService.listObjects(fileOssBuketName, ossAddress);
        if (listing.getObjectSummaries().isEmpty()) {
            logger.warn(">>>SKZX 检测到 {},{} 内容为空!", fileOssBuketName, ossAddress);
        }

        List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
        for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
            if (ossAddress.equals(ossObjectSummary.getKey())) {
                logger.warn("SKZX 非文件路径舍弃,path={}", ossObjectSummary.getKey());
                continue;
            }
            ossObjectSummaries.add(ossObjectSummary);
        }
        logger.info("SKZX 文件对账文件数量.size={},fileType={}", ossObjectSummaries.size(), fileType);

        List<String> dataList = new ArrayList<>();
        String contentMd5 = UUID.randomUUID().toString();
        for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
            ObjectMetadata metadata = ossService.getObjectMetadata(ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
            logger.info("SKZX 对账文件OSS fileType={},bucketName={},key={},metadata={}", fileType, ossObjectSummary.getBucketName(), ossObjectSummary.getKey(), JSON.toJSON(metadata));
            InputStream inputStream = null;
            Reader reader = null;
            List<String> data = new ArrayList<>();
            try {
                logger.info(">>>>>SKZX 开始下载OSS桶 , bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                inputStream = ossService.downloadFile(fileOssBuketName, ossObjectSummary.getKey());
                reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                @SuppressWarnings("resource")
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                logger.info("SKZX csvParser.getRecordNumbe={},fileType={}", csvParser.getRecordNumber(), fileType);
                //分润对账文件
                data = this.handleShareData(csvParser, batchNo, fileType);
                if (CollectionUtils.isNotEmpty(data)) {
                    dataList.addAll(data);
                }
                reader.close();
                inputStream.close();
            } catch (IOException e) {
                logger.error("SKZX 解析文件异常", e);
                e.printStackTrace();
            } finally {
                try {
                    if (null != reader) {
                        reader.close();
                    }
                    if (null != inputStream) {
                        inputStream.close();
                    }
                } catch (IOException e) {
                    logger.error("SKZX 关闭流异常", e);
                }
            }

        }

        String accountStr = AliyunVaultContext.getAccount();
        String osskeyName = String.format("channelcore/batchfile/SKZX/%s/%s/%s", batchNo, fileType, ossAddress);
        try {
            if (!accountStr.equals("default")) {
                AliyunVaultContext.setAccount("default");
            }
            ossService.uploadFile(bucketName, osskeyName, new ByteArrayInputStream(JSON.toJSONString(dataList).getBytes()),
                    MediaType.APPLICATION_JSON_VALUE);
        } finally {
            AliyunVaultContext.setAccount(accountStr);
        }
        ///////
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(fileOssBuketName + "/" + ossAddress);
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(SKZX_ROUTENAME);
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
        batchDetail.setContext(String.format("%s:%s", bucketName, osskeyName));
        tradeBatchDetailFileService.insert(batchDetail);

        List<TradeBatchFile> batchFileList = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(SKZX_ROUTENAME, fileType, batchNo);
        if (null == batchFileList || batchFileList.isEmpty()) {
            logger.info(">>>SKZX 检测到 fileType:{} 文件为空! batchNo:{} 忽略.", fileType, batchNo);
            return;
        }
        JSONObject facts = new JSONObject();
        facts.put("batchNo", batchNo);
        facts.put("fileName", fileName);
        facts.put("fileType", fileType);
        facts.put("channel", SKZX_ROUTENAME);
        commonPipelineServiceImpl.pushPipeline(UUID.fastUUID().toString(), facts, skzxFilePushSftpPipeline);
    }

    private List<String> handleShareData(CSVParser csvParser, String batchNo, String fileType) {
        List<String> data = new ArrayList<>();
        Map<String, Map<String, SkzxRepayBo>> map = this.handlePayData(csvParser, batchNo, fileType);
        for (Map.Entry<String, Map<String, SkzxRepayBo>> entry : map.entrySet()) {
            String innerRepaySerial = entry.getKey();
            Map<String, SkzxRepayBo> skzxRepayBoMap = entry.getValue();
            for (Map.Entry<String, SkzxRepayBo> skzxRepayBoEntry : skzxRepayBoMap.entrySet()) {
                SkzxRepayBo skzxRepayBo = skzxRepayBoEntry.getValue();
                String innerLendOrderId = skzxRepayBo.getOrderNo();
                LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(innerLendOrderId);
                if(Objects.isNull(lendOrderExt) || StringUtils.isBlank(lendOrderExt.getExtInfo())){
                    logger.error(">>>SKZX handleShareData innerLendOrderId:{} lendOrderExt 为空", innerLendOrderId);
                }
                JSONObject extInfo = JSON.parseObject(lendOrderExt.getExtInfo());
                String partner = extInfo.getString(SkzxConstants.BIZ_REQUEST_PARTNER);
                if (fileType.equals(partner)) {
                    LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNoAndChannel(innerLendOrderId, SKZX_ROUTENAME);
                    RepayOrder repayOrder = repayOrderWrapMapper.queryByInnerSerial(innerRepaySerial);
                    Object[] lineData = new Object[18];
                    lineData[0] = lendOrder.getSerial();
                    lineData[1] = lendOrder.getSerial();
                    lineData[2] = Objects.nonNull(repayOrder) ? repayOrder.getSerial() : innerRepaySerial;
                    lineData[3] = NumberUtil.fen2Yuan(skzxRepayBo.getTotalAmt());
                    lineData[4] = NumberUtil.fen2Yuan(skzxRepayBo.getPrinAmt());
                    lineData[5] = NumberUtil.fen2Yuan(skzxRepayBo.getIntAmt());
                    lineData[6] = NumberUtil.fen2Yuan(skzxRepayBo.getOintAmt());
                    lineData[7] = NumberUtil.fen2Yuan(skzxRepayBo.getFeeAmt());
                    lineData[8] = NumberUtil.fen2Yuan(skzxRepayBo.getLateFeeAmt());
                    lineData[9] = NumberUtil.fen2Yuan(0);

                    Integer shareAmt = SkzxConstants.ICE_HUANBEI_24.equals(partner) ?
                            NumberUtil.multiply(skzxRepayBo.getShareAmt() - skzxRepayBo.getPrinAmt(), 0.23, 0) :
                            NumberUtil.multiply(skzxRepayBo.getShareAmt() - skzxRepayBo.getPrinAmt(), 0.2, 0);

                    lineData[10] = NumberUtil.fen2Yuan(shareAmt) + "," + NumberUtil.fen2Yuan(0);
                    lineData[11] = NumberUtil.fen2Yuan(skzxRepayBo.getGuaranteeAmt());
                    lineData[12] = NumberUtil.fen2Yuan(0);
                    lineData[13] = NumberUtil.fen2Yuan(0);
                    lineData[14] = NumberUtil.fen2Yuan(0);
                    lineData[15] = "";
                    lineData[16] = "";
                    lineData[17] = "";
                    data.add(StringUtils.join(lineData, "|"));
                }
            }
        }
        logger.info("SKZX 对账文件处理 delimiter:{},fileType={},result={}", "|", fileType, data);
        return data;
    }

    private Map<String, Map<String, SkzxRepayBo>> handlePayData(CSVParser csvParser, String batchNo, String fileType) {
        Map<String, Map<String, SkzxRepayBo>> map = Maps.newHashMap();
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 转list
            List<String> lineList = this.transList(lineStr);

            logger.info("SKZX handleRepayData batchNo={},fileType={},lineList={}", batchNo, fileType, lineList);
            int batchNoIndex = lineList.size() - 1; // 批次号坐标

            ///// 判断 ‘批次号’ 值是否与今天批次号相等
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                logger.info("SKZX {}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
                        csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }
            //还款单号
            String repayNo = lineList.get(2);
            String orderNo = lineList.get(0);
            Map<String, SkzxRepayBo> skzxRepayBoMap = map.get(repayNo) == null ? Maps.newHashMap() : map.get(repayNo);
            SkzxRepayBo skzxRepayBo = skzxRepayBoMap.containsKey(orderNo) ? skzxRepayBoMap.get(orderNo) : new SkzxRepayBo();
            skzxRepayBo.setRepayApplyNo(repayNo);
            skzxRepayBo.setOrderNo(lineList.get(0));
            Integer totalAmt = NumberUtil.transToInteger(lineList.get(4))
                    + NumberUtil.transToInteger(lineList.get(5))
                    + NumberUtil.transToInteger(lineList.get(6))
                    + NumberUtil.transToInteger(lineList.get(7))
                    + NumberUtil.transToInteger(lineList.get(8))
                    + NumberUtil.transToInteger(lineList.get(9));
            skzxRepayBo.setTotalAmt(skzxRepayBo.getTotalAmt() + totalAmt);
            skzxRepayBo.setPrinAmt(skzxRepayBo.getPrinAmt() + NumberUtil.transToInteger(lineList.get(4)));
            skzxRepayBo.setIntAmt(skzxRepayBo.getIntAmt() + NumberUtil.transToInteger(lineList.get(5)));
            skzxRepayBo.setOintAmt(skzxRepayBo.getOintAmt() + NumberUtil.transToInteger(lineList.get(8)));
            skzxRepayBo.setFeeAmt(skzxRepayBo.getFeeAmt() + NumberUtil.transToInteger(lineList.get(7)));
            skzxRepayBo.setLateFeeAmt(skzxRepayBo.getLateFeeAmt() + NumberUtil.transToInteger(lineList.get(9)));
            skzxRepayBo.setShareAmt(skzxRepayBo.getShareAmt() + totalAmt);
            skzxRepayBo.setGuaranteeAmt(skzxRepayBo.getGuaranteeAmt() + NumberUtil.transToInteger(lineList.get(6)));

            skzxRepayBoMap.put(orderNo, skzxRepayBo);
            map.put(repayNo, skzxRepayBoMap);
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

    private String getDateReduce(String batchNo) {
        try {
            return DateUtil.getDateAddN(batchNo, -1);
        } catch (Exception e) {
            logger.error("解析日期异常.", e);
            e.printStackTrace();
        }
        return DateUtil.convert2Str(new Date(), DateUtil.SECOND_DATE_FORMAT);
    }

    @SneakyThrows
    private void cleanUp(File file) {
        final boolean delete = file.delete();
        if (!delete) {
            logger.warn("file {} cleanUp error", file.getPath());
        }
    }

}
