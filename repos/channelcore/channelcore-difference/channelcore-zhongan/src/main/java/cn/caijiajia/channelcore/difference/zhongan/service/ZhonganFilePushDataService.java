package cn.caijiajia.channelcore.difference.zhongan.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.difference.zhongan.config.ZhonganFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganLendBO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayBO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayPaidBO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.userinfo.ZhonganUserLendAndRepayInfo;
import cn.caijiajia.channelcore.difference.zhongan.processor.pipeline.ZhonganFilePushSftpPipeline;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.micrometer.core.instrument.util.IOUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.csv.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

import static cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant.*;


@Service
public class ZhonganFilePushDataService {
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
    private ZhonganFilePushSftpPipeline zhonganFilePushSftpPipeline;
    @Autowired
    private ITradeBatchDetailFileService tradeBatchDetailFileServiceImpl;
    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;
    @Autowired
    private ZhonganFilePushPropertiesConfig zhonganFilePushPropertiesConfig;
    @Autowired
    private RepayOrderWrapMapper repayOrderWrapMapper;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private ZhongAnResourceService zhongAnResourceService;

    private static final String DIVIDE_NUM = "100";
    public static final String SIMPLE_DATE_TIME_FORMAT_ONE = "yyyy-MM-dd HH:mm:ss";


    @Transactional(transactionManager = "transactionManager")
    public void filePushSftp(String batchNo, String fileName, String fileType, String channel)
            throws RuntimeException {
        List<TradeBatchFile> tradeBatchFiles = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
        if (tradeBatchFiles.isEmpty()) {
            logger.info(">>>众安小贷对账文件为空,忽略! batchNo:{},fileType:{}", batchNo, fileType);
            return;
        }
        ;
        if (tradeBatchFiles.size() > 1) logger.warn(">>>警告,众安小贷对账文件不应该有多个,fileType={},batchNo={}", fileType, batchNo);
        TradeBatchFile batchFile = tradeBatchFiles.get(0);
        TradeBatchDetailFile batchDetailFile = tradeBatchDetailFileServiceImpl
                .findAllByChannelAndBatchUuid(channel, batchFile.getFileUuid());
        if (null == batchDetailFile) {
            logger.info("众安小贷对账文件内容为空,忽略! batchNo:{},fileType:{},channel:{}", batchNo, fileType, channel);
            return;
        }
        ;

        String contextStr = batchDetailFile.getContext();
        if (contextStr.startsWith(bucketName)) {
            String[] contextArray = contextStr.split(":");
            InputStream is = ossService.downloadFile(contextArray[0],
                    contextArray[1]);
            contextStr = IOUtils.toString(is);
            if (is != null) {
                try {
                    is.close();
                } catch (IOException e) {
                    logger.error(" io close error ", e);
                }
            }
        }
        logger.info("下载后的对账文件内容为：{}", JSON.toJSON(contextStr));
        JSONArray context = JSONArray.parseArray(contextStr);
        if (context.isEmpty()) {
            logger.info(">>JSON序列化对象为空,value:{}", batchDetailFile.getContext());
            //对账内容为空也要推送给对方
        }
        ZhonganFilePushPropertiesConfig.ZhonganFilePushObj filePush = null; //当前文件 properties配置

        for (ZhonganFilePushPropertiesConfig.ZhonganFilePushObj zhonganFilePushObj :
                zhonganFilePushPropertiesConfig.getZhonganFilePushList()) {
            if (zhonganFilePushObj.getFileType().equals(fileType)) {
                filePush = zhonganFilePushObj;
                break;
            }
        }

        ////// OSS连接
        /////插入头
        context.add(0, JSONArray.parseArray(filePush.getFileHead()));
        logger.info("新增头文件内容为：{}", JSON.toJSON(context));
        Iterator<Object> it = context.iterator();
        int index = 0;
        CSVPrinter csvPrinter = null;

        String fileDate;
        try {
            fileDate = DateUtil.getDateAddN(batchNo, -1);
        } catch (Exception e) {
            logger.error("解析日期异常.", e);
            throw new RuntimeException("解析日期异常.", e);
        }

        String localTempFilePath = String.format("%s/%s", zhonganFilePushPropertiesConfig.getTmpfilePath(),
                String.format(filePush.getToDirectoryFilePrefix(), fileDate));
        try {
            BufferedWriter buffer = Files.newBufferedWriter(Paths.get(localTempFilePath), Charset.forName("UTF-8"));
            while (it.hasNext()) {
                JSONArray con_data = (JSONArray) it.next();
                //////////
                Object[] values = con_data.toArray(new Object[con_data.size() - 1]);
                if (index == 0) {
                    csvPrinter = new CSVPrinter(buffer, CSVFormat.DEFAULT.withQuote(null).withQuoteMode(QuoteMode.ALL_NON_NULL));
                }
                ;
                csvPrinter.printRecord(values);
                index++;
            }
            ;
            csvPrinter.flush();
        } catch (Exception e) {
            logger.error("生成CSV文件异常.", e);
            throw new RuntimeException("生成CSV文件异常.", e);
        }
        ;

        FileInputStream stpPutInp = null;
        File file = new File(localTempFilePath);
        try {
            logger.info("开始上传文件,本地文件:{}", localTempFilePath);
            stpPutInp = new FileInputStream(file);
            String ftpPath = String.format("%s%s/", filePush.getToDirectory(), batchNo);
            // dst 全路径 带文件格式
            String dst = String.format("%s%s", ftpPath,
                    String.format(filePush.getToDirectoryFilePrefix(), fileDate));
            logger.info("ZAXD file push ftpPath={},dst={}", ftpPath, dst);
            zhongAnResourceService.uploadFile(dst, stpPutInp);
            file.delete();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("操作文件异常", e);
        } finally {
            try {
                if (stpPutInp != null) stpPutInp.close();
            } catch (IOException e) {
                logger.error("关闭流异常", e);
            }
        }
        /////持久化更新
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
    @Transactional(transactionManager = "transactionManager")
    public void readFileDataPersistence(String channel, String batchNo, String fileOssBuketName,
                                        String fileName, String fileType, String ossAddress) throws RuntimeException {

        List<TradeBatchFile> batchList = tradeBatchFileServiceImpl
                .findAllByChannelAndFileTypeAndBatchNo(RouteName_Code, fileType, batchNo);
        if (!batchList.isEmpty()) {
            logger.info(">>>ZAXD 检测到 {},{},{} 已存在! 忽略.", fileType, fileName, batchNo);
            return;
        }

        //单独解析轻重资产借还款对账文件内容
        List<Object[]> data = extractData(channel, batchNo, fileOssBuketName, fileType, ossAddress);
        logger.info("ZAXD 文件对账记录数量.size={},fileType={}",data.size(),fileType);
        String contentMd5 = UUID.randomUUID().toString();
        String accountStr = AliyunVaultContext.getAccount();
        String osskeyName = StrUtil.format("channelcore/batchfile/ZAXD/{}/{}", batchNo, contentMd5);
        try {
            if (!accountStr.equals("default")) {
                AliyunVaultContext.setAccount("default");
            }
            logger.info("生成临时文件的内容：{}", JSONArray.toJSONString(data));
            ossService.uploadFile(bucketName, osskeyName, new ByteArrayInputStream(JSONArray.toJSONString(data).getBytes()),
                    MediaType.APPLICATION_JSON_VALUE);
        } finally {
            AliyunVaultContext.setAccount(accountStr);
        }
        ;
        ///////
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(fileOssBuketName + "/" + ossAddress);
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(ZhonganSystemConstant.RouteName_Code);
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
                .findAllByChannelAndFileTypeAndBatchNo(ZhonganSystemConstant.RouteName_Code, fileType, batchNo);
        if (null == batchFileList || batchFileList.isEmpty()) {
            logger.info(">>>ZAXD 检测到 fileType:{} 文件为空! batchNo:{} 忽略.", fileType, batchNo);
            return;
        }
        ;
        JSONObject facts = new JSONObject();
        facts.put("batchNo", batchNo);
        facts.put("fileName", fileName);
        facts.put("fileType", fileType);
        facts.put("channel", ZhonganSystemConstant.RouteName_Code);
        commonPipelineServiceImpl.pushPipeline(UUID.fastUUID().toString(), facts, zhonganFilePushSftpPipeline);
    }

    //解析借还款对账文件内容
    private List<Object[]> extractData(String channel, String batchNo, String fileOssBuketName, String fileType, String ossAddressArray){
        logger.info(">>>ZAXD 解析 batchNo:{}, fileType:{}, buketNam:{}, ossAddress:{}, ",
                batchNo, fileType, fileOssBuketName, ossAddressArray);
        List<Object[]> data = new ArrayList<>();
        String[] ossAddressList=ossAddressArray.split(",");
        for(int i=0;i<ossAddressList.length;i++){
            String ossAddress=ossAddressList[i];
            ObjectListing listing = ossService.listObjects(fileOssBuketName, ossAddress);
            if (listing.getObjectSummaries().isEmpty()) {
                logger.warn(">>>ZAXD 检测到 {},{} 内容为空!", fileOssBuketName, ossAddress);
                continue;
            }

            List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                if (ossAddress.equals(ossObjectSummary.getKey())) {
                    logger.warn("ZAXD非文件路径舍弃,path={}", ossObjectSummary.getKey());
                    continue;
                }
                ossObjectSummaries.add(ossObjectSummary);
            }

            for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
                InputStream inputStream = null;
                Reader reader = null;
                try {
                    logger.info(">>>>>ZAXD 开始下载OSS桶 , bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    inputStream = ossService.downloadFile(fileOssBuketName, ossObjectSummary.getKey());
                    reader = new InputStreamReader(inputStream, "UTF-8");
                    @SuppressWarnings("resource")
                    CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                    logger.info("ZAXD csvParser.getRecordNumbe={},fileType={}", csvParser.getRecordNumber(), fileType);
                    //重资产借款
                    if (FILE_TYPE_LEND.equals(fileType)) {
                        if (i == 0) {
                            data = this.handleLendData(data,channel, csvParser, batchNo, fileType);
                        } else {
                            data = this.handleLightLendData(data,channel, csvParser, batchNo, fileType);
                        }

                    }

                    //重资产还款
                    if (FILE_TYPE_REPAY.equals(fileType)) {
                        if (i == 0) {
                            data = this.handleRepayData(data,channel, csvParser, batchNo, fileType);
                        } else {
                            data = this.handleLightRepayData(data,channel, csvParser, batchNo, fileType);
                        }

                    }

                    reader.close();
                    inputStream.close();
                } catch (Exception e) {
                    logger.warn("ZAXD解析文件异常", e);
                    throw new RuntimeException("ZAXD解析文件异常", e);
                } finally {
                    try {
                        if (null != reader) {
                            reader.close();
                        }
                        if (null != inputStream) {
                            inputStream.close();
                        }
                    } catch (IOException e) {
                        logger.error("ZAXD关闭流异常", e);
                    }
                }
            }
        }

        return data;
    }


    /**
     * 重资产借款明细处理
     */
    private List<Object[]> handleLendData(List<Object[]> data,String channel, CSVParser csvParser, String batchNo, String fileType) throws Exception {
        // 还款明细
        Map<String, ZhonganLendBO> map = this.convertLendData(channel, csvParser, batchNo, fileType);

        Iterator<Map.Entry<String, ZhonganLendBO>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            // 明细每行数据
            Object[] lineData = new Object[9];
            Map.Entry<String, ZhonganLendBO> entry = iterator.next();
            //还呗还款交易号
            String orderNo = entry.getKey();
            ZhonganLendBO zhonganLendBO = entry.getValue();

            String innerLendOrderId = orderNo;
            //用户借还款信息
            ZhonganUserLendAndRepayInfo zhonganUserLendAndRepayInfo = this.getUserLendAndRepayInfo(innerLendOrderId, "");
            //借款订单号
            lineData[0] = zhonganUserLendAndRepayInfo.getOutLendOrderId();

            //供应商借款协议号
            lineData[1] = null;

            //分期期数
            lineData[2] = zhonganLendBO.getStage();

            //借款金额
            lineData[3] = zhonganLendBO.getLendAmount();

            //放款金额（只有放款成功的，所以放款金额=借款金额）
            lineData[4] = zhonganLendBO.getLendAmount();

            //放款成功/失败时间
            lineData[5] = new SimpleDateFormat(SIMPLE_DATE_TIME_FORMAT_ONE).format(zhonganUserLendAndRepayInfo.getLentTime());

            //还款方式
            lineData[6] = "20";

            //订单类型
            lineData[7] = "2";

            //状态
            lineData[8] = "3";

            data.add(lineData);

        }
        logger.info("ZAXD重资产借款文件数据data={}", data);
        return data;
    }

    /**
     * 轻资产借款明细处理
     */
    private List<Object[]> handleLightLendData(List<Object[]> data,String channel, CSVParser csvParser, String batchNo, String fileType) throws Exception {
        // 还款明细
        Map<String, ZhonganLendBO> map = this.convertLightLendData(channel, csvParser, batchNo, fileType);

        Iterator<Map.Entry<String, ZhonganLendBO>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            // 明细每行数据
            Object[] lineData = new Object[9];
            Map.Entry<String, ZhonganLendBO> entry = iterator.next();
            //还呗还款交易号
            String orderNo = entry.getKey();
            ZhonganLendBO zhonganLendBO = entry.getValue();

            String innerLendOrderId = orderNo;
            //用户借还款信息
            ZhonganUserLendAndRepayInfo zhonganUserLendAndRepayInfo = this.getUserLendAndRepayInfo(innerLendOrderId, "");
            //借款订单号
            lineData[0] = zhonganUserLendAndRepayInfo.getOutLendOrderId();

            //供应商借款协议号
            lineData[1] = null;

            //分期期数
            lineData[2] = zhonganLendBO.getStage();

            //借款金额
            lineData[3] = zhonganLendBO.getLendAmount();

            //放款金额（只有放款成功的，所以放款金额=借款金额）
            lineData[4] = zhonganLendBO.getLendAmount();

            //放款成功/失败时间
            lineData[5] = new SimpleDateFormat(SIMPLE_DATE_TIME_FORMAT_ONE).format(zhonganUserLendAndRepayInfo.getLentTime());

            //还款方式
            lineData[6] = "20";

            //订单类型
            lineData[7] = "2";

            //状态
            lineData[8] = "3";

            data.add(lineData);

        }
        logger.info("ZAXD轻资产借款文件数据data={}", data);
        return data;
    }


    /**
     * 重资产还款明细处理
     */
    private List<Object[]> handleRepayData(List<Object[]> data,String channel, CSVParser csvParser, String batchNo, String fileType) throws Exception {
        // 还款明细
        Map<String, ZhonganRepayBO> map = this.handlePayData(channel, csvParser, batchNo, fileType);

        Iterator<Map.Entry<String, ZhonganRepayBO>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, ZhonganRepayBO> entry = iterator.next();
            //还呗还款交易号
            String innerRepaySerial = entry.getKey();
            ZhonganRepayBO zhonganRepayBO = entry.getValue();

            // 明细每行数据
            Object[] lineData = new Object[12];

            //还呗借款单号
            String innerLendOrderId = zhonganRepayBO.getOrderNo();

            //用户借还款信息
            ZhonganUserLendAndRepayInfo zhonganUserLendAndRepayInfo = this.getUserLendAndRepayInfo(innerLendOrderId, innerRepaySerial);

            //外部借款单号
            String loanNo = zhonganUserLendAndRepayInfo.getOutLendOrderId();

            //还款外部流水号
            lineData[0] = zhonganUserLendAndRepayInfo.getOutRepaySerial();

            //外部借款流水号
            lineData[1] = loanNo;

            //还款期数
            lineData[2] = StringUtils.join(zhonganRepayBO.getStageInfoList(), ";");

            //还款总金额
            lineData[3] = zhonganRepayBO.getOrderAmount();

            //已还本金
            lineData[4] = zhonganRepayBO.getOrderPrincipal();

            //已还利息
            lineData[5] = zhonganRepayBO.getOrderFee();

            //已还服务费
            lineData[6] = zhonganRepayBO.getOrderWarryFee();

            //已还罚息
            lineData[7] = zhonganRepayBO.getOrderInterest();

            //还款时间
            lineData[8] = zhonganRepayBO.getRepayTime();

            //还款完成时间
            lineData[9] = zhonganRepayBO.getRepayTime();

            //还款类型
            lineData[10] = zhonganRepayBO.getStageInfoList().size() > 1 ? 3 : 1;

            //状态
            lineData[11] = "3";

            data.add(lineData);
        }
        logger.info("ZAXD重资产还款文件数据data={}", data);
        return data;
    }

    /**
     * 轻资产还款明细处理
     */
    private List<Object[]> handleLightRepayData(List<Object[]> data,String channel, CSVParser csvParser, String batchNo, String fileType) throws Exception {
        // 还款明细
        Map<String, ZhonganRepayBO> map = this.handleLightPayData(channel, csvParser, batchNo, fileType);

        Iterator<Map.Entry<String, ZhonganRepayBO>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, ZhonganRepayBO> entry = iterator.next();
            //还呗还款交易号
            String innerRepaySerial = entry.getKey();
            ZhonganRepayBO zhonganRepayBO = entry.getValue();

            // 明细每行数据
            Object[] lineData = new Object[12];

            //还呗借款单号
            String innerLendOrderId = zhonganRepayBO.getOrderNo();

            //用户借还款信息
            ZhonganUserLendAndRepayInfo zhonganUserLendAndRepayInfo = this.getUserLendAndRepayInfo(innerLendOrderId, innerRepaySerial);

            //外部借款单号
            String loanNo = zhonganUserLendAndRepayInfo.getOutLendOrderId();

            //还款外部流水号
            lineData[0] = zhonganUserLendAndRepayInfo.getOutRepaySerial();

            //外部借款流水号
            lineData[1] = loanNo;

            //还款期数
            lineData[2] = StringUtils.join(zhonganRepayBO.getStageInfoList(), ";");

            //还款总金额
            lineData[3] = zhonganRepayBO.getOrderAmount();

            //已还本金
            lineData[4] = zhonganRepayBO.getOrderPrincipal();

            //已还利息
            lineData[5] = zhonganRepayBO.getOrderFee();

            //已还服务费
            lineData[6] = zhonganRepayBO.getOrderWarryFee();

            //已还罚息
            lineData[7] = zhonganRepayBO.getOrderInterest();

            //还款时间
            lineData[8] = zhonganRepayBO.getRepayTime();

            //还款完成时间
            lineData[9] = zhonganRepayBO.getRepayTime();

            //还款类型
            lineData[10] = zhonganRepayBO.getStageInfoList().size() > 1 ? 3 : 1;

            //状态
            lineData[11] = "3";

            data.add(lineData);
        }
        logger.info("ZAXD轻资产还款文件数据data={}", data);
        return data;
    }


    //处理重资产借款明细
    private Map<String, ZhonganLendBO> convertLendData(String channel, CSVParser csvParser, String batchNo, String fileType) throws Exception {
        Map<String, ZhonganLendBO> map = new HashMap();
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 转list
            List<String> lineList = this.transList(lineStr);

            logger.info("ZAXD handleLendData batchNo={},fileType={},lineList={}", batchNo, fileType, lineList);
            int batchNoIndex = lineList.size() - 1; // 批次号坐标
            int channelIndex = lineList.size() - 2;//渠道号
            ///// 判断 ‘批次号’ 值是否与今天批次号相等
            if (!(batchNo.equals(lineList.get(batchNoIndex))) || !(channel.equals(lineList.get(channelIndex)))) {
                logger.info("ZAXD {}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
                        csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }

            //借款单号
            String orderNo = lineList.get(0);
            ZhonganLendBO zhonganLendBO =
                    map.get(orderNo) == null ? new ZhonganLendBO() : map.get(orderNo);

            //订单号
            zhonganLendBO.setOrderNo(orderNo);
            zhonganLendBO.setStage(Integer.parseInt(lineList.get(1)));
            //当期还款金额
            Integer lendAmount = this.transToInteger(lineList.get(2));
            BigDecimal lendAmountByYuan = NumberUtil.divide(String.valueOf(lendAmount), DIVIDE_NUM, 2);
            zhonganLendBO.setLendAmount(lendAmountByYuan);
            zhonganLendBO.setChannel(lineList.get(22));
            zhonganLendBO.setBatchNo(lineList.get(23));
            map.put(orderNo, zhonganLendBO);
        }
        return map;
    }

    //处理轻资产借款明细
    private Map<String, ZhonganLendBO> convertLightLendData(String channel, CSVParser csvParser, String batchNo, String fileType) throws Exception {
        Map<String, ZhonganLendBO> map = new HashMap();
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 转list
            List<String> lineList = this.transList(lineStr);

            logger.info("ZAXD handleLendData batchNo={},fileType={},lineList={}", batchNo, fileType, lineList);
            int batchNoIndex = lineList.size() - 1; // 批次号坐标
            ///// 判断 ‘批次号’ 值是否与今天批次号相等
            if (!batchNo.equals(lineList.get(batchNoIndex))) {
                logger.info("ZAXD {}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据",
                        csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }

            //借款单号
            String orderNo = lineList.get(0);
            ZhonganLendBO zhonganLendBO =
                    map.get(orderNo) == null ? new ZhonganLendBO() : map.get(orderNo);

            //订单号
            zhonganLendBO.setOrderNo(orderNo);
            zhonganLendBO.setStage(Integer.parseInt(lineList.get(1)));
            //当期还款金额
            Integer lendAmount = this.transToInteger(lineList.get(2));
            BigDecimal lendAmountByYuan = NumberUtil.divide(String.valueOf(lendAmount), DIVIDE_NUM, 2);
            zhonganLendBO.setLendAmount(lendAmountByYuan);
            zhonganLendBO.setChannel(channel);
            zhonganLendBO.setBatchNo(lineList.get(batchNoIndex));
            map.put(orderNo, zhonganLendBO);
        }
        return map;
    }


    //处理重资产还款明细
    private Map<String, ZhonganRepayBO> handlePayData(String channel, CSVParser csvParser, String batchNo, String fileType) throws Exception {
        Map<String, ZhonganRepayBO> map = new HashMap();
        Map<String, ZhonganRepayPaidBO> paidMap = new HashMap();
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 转list
            List<String> lineList = this.transList(lineStr);

            logger.info("ZAXD handleRepayData batchNo={},fileType={},lineList={}", batchNo, fileType, lineList);
            int batchNoIndex = lineList.size() - 1; // 批次号坐标
            int channelIndex = lineList.size() - 2;//渠道号
            ///// 判断 ‘批次号’ 值是否与今天批次号相等
            if (!(batchNo.equals(lineList.get(batchNoIndex))) || !(channel.equals(lineList.get(channelIndex)))) {
                logger.info("ZAXD {}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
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
            ZhonganRepayBO zhonganRepayBO =
                    map.get(repayNo) == null ? new ZhonganRepayBO() : map.get(repayNo);
            //每一期已还累加值
            ZhonganRepayPaidBO zhonganRepayPaidBO = paidMap.get(repayNo + ":" + lineList.get(1)) == null ? new ZhonganRepayPaidBO() : paidMap.get(repayNo + ":" + lineList.get(1));

            //内部借款订单号
            zhonganRepayBO.setOrderNo(orderNo);
            //内部还款单号
            zhonganRepayBO.setInnerRepaySerial(repayNo);
            //还款时间
            zhonganRepayBO.setRepayTime(lineList.get(3));
            //当期还款金额
            Integer stageAmount = this.transToInteger(lineList.get(4))
                    + this.transToInteger(lineList.get(5))
                    + this.transToInteger(lineList.get(6))
                    + this.transToInteger(lineList.get(7))
                    + this.transToInteger(lineList.get(8))
                    + this.transToInteger(lineList.get(9));
            BigDecimal stageAmountByYuan = NumberUtil.divide(String.valueOf(stageAmount), DIVIDE_NUM, 2);


            int principal = this.transToInteger(lineList.get(16));
            if (principal > zhonganRepayPaidBO.getPrincipal()) {
                zhonganRepayPaidBO.setPrincipal(principal);
            }
            int fee = this.transToInteger(lineList.get(17));
            if (fee > zhonganRepayPaidBO.getFee()) {
                zhonganRepayPaidBO.setFee(fee);
            }
            int warryFee = this.transToInteger(lineList.get(18));
            if (warryFee > zhonganRepayPaidBO.getWarryFee()) {
                zhonganRepayPaidBO.setWarryFee(warryFee);
            }
            int interest = this.transToInteger(lineList.get(19)) + this.transToInteger(lineList.get(20));
            if (interest > zhonganRepayPaidBO.getInterest()) {
                zhonganRepayPaidBO.setInterest(interest);
            }
            paidMap.put(repayNo + ":" + lineList.get(1), zhonganRepayPaidBO);

            List<String> stageInfoList =
                    CollectionUtils.isEmpty(zhonganRepayBO.getStageInfoList()) ? new ArrayList<>() : zhonganRepayBO.getStageInfoList();
            if (!stageInfoList.contains(lineList.get(1))) {
                stageInfoList.add(
                        lineList.get(1));
            }
            zhonganRepayBO.setStageInfoList(stageInfoList);
            zhonganRepayBO.setOrderAmount(
                    ((zhonganRepayBO.getOrderAmount() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderAmount()).add(stageAmountByYuan)).setScale(2)
            );

//            zhonganRepayBO.setOrderPrincipal(
//                    ((zhonganRepayBO.getOrderPrincipal() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderPrincipal()).add(principalByYuan)).setScale(2)
//            );
//
//            zhonganRepayBO.setOrderFee(
//                    ((zhonganRepayBO.getOrderFee() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderFee()).add(feeByYuan)).setScale(2)
//            );
//
//            zhonganRepayBO.setOrderWarryFee(
//                    ((zhonganRepayBO.getOrderWarryFee() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderWarryFee()).add(warryFeeByYuan)).setScale(2)
//            );
//
//            zhonganRepayBO.setOrderInterest(
//                    ((zhonganRepayBO.getOrderInterest() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderInterest()).add(interestByYuan)).setScale(2)
//            );
            //已还针对拆分订单要聚合
            map.put(repayNo, zhonganRepayBO);
        }
        //根据还款号遍历还款订单已还map累加
        for (Map.Entry<String, ZhonganRepayPaidBO> entry : paidMap.entrySet()) {
            String key = entry.getKey();
            ZhonganRepayPaidBO zhonganRepayPaidBOStage = entry.getValue();
            String repayNoStage = key.split(":")[0];
            ZhonganRepayBO zhonganRepayBOStage = map.get(repayNoStage);

            BigDecimal principalByYuan = NumberUtil.divide(String.valueOf(zhonganRepayPaidBOStage.getPrincipal()), DIVIDE_NUM, 2);
            zhonganRepayBOStage.setOrderPrincipal(
                    ((zhonganRepayBOStage.getOrderPrincipal() == null ? new BigDecimal(0) : zhonganRepayBOStage.getOrderPrincipal()).add(principalByYuan)).setScale(2)
            );
            BigDecimal feeByYuan = NumberUtil.divide(String.valueOf(zhonganRepayPaidBOStage.getFee()), DIVIDE_NUM, 2);
            zhonganRepayBOStage.setOrderFee(
                    ((zhonganRepayBOStage.getOrderFee() == null ? new BigDecimal(0) : zhonganRepayBOStage.getOrderFee()).add(feeByYuan)).setScale(2)
            );
            BigDecimal warryFeeByYuan = NumberUtil.divide(String.valueOf(zhonganRepayPaidBOStage.getWarryFee()), DIVIDE_NUM, 2);
            zhonganRepayBOStage.setOrderWarryFee(
                    ((zhonganRepayBOStage.getOrderWarryFee() == null ? new BigDecimal(0) : zhonganRepayBOStage.getOrderWarryFee()).add(warryFeeByYuan)).setScale(2)
            );
            BigDecimal interestByYuan = NumberUtil.divide(String.valueOf(zhonganRepayPaidBOStage.getInterest()), DIVIDE_NUM, 2);
            zhonganRepayBOStage.setOrderInterest(
                    ((zhonganRepayBOStage.getOrderInterest() == null ? new BigDecimal(0) : zhonganRepayBOStage.getOrderInterest()).add(interestByYuan)).setScale(2)
            );

        }
        return map;
    }

    //处理轻资产还款明细
    private Map<String, ZhonganRepayBO> handleLightPayData(String channel, CSVParser csvParser, String batchNo, String fileType) throws Exception {
        Map<String, ZhonganRepayBO> map = new HashMap();
        Map<String, ZhonganRepayPaidBO> paidMap = new HashMap();
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 转list
            List<String> lineList = this.transList(lineStr);

            logger.info("ZAXD handleRepayData batchNo={},fileType={},lineList={}", batchNo, fileType, lineList);
            int batchNoIndex = lineList.size() - 1; // 批次号坐标
            ///// 判断 ‘批次号’ 值是否与今天批次号相等
            if (!batchNo.equals(lineList.get(batchNoIndex))) {
                logger.info("ZAXD {}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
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
            ZhonganRepayBO zhonganRepayBO =
                    map.get(repayNo) == null ? new ZhonganRepayBO() : map.get(repayNo);
            //每一期已还累加值
            ZhonganRepayPaidBO zhonganRepayPaidBO = paidMap.get(repayNo + ":" + lineList.get(1)) == null ? new ZhonganRepayPaidBO() : paidMap.get(repayNo + ":" + lineList.get(1));

            //内部借款订单号
            zhonganRepayBO.setOrderNo(orderNo);
            //内部还款单号
            zhonganRepayBO.setInnerRepaySerial(repayNo);
            //还款时间
            zhonganRepayBO.setRepayTime(lineList.get(3));
            //当期还款金额
            Integer stageAmount = this.transToInteger(lineList.get(4))
                    + this.transToInteger(lineList.get(5))
                    + this.transToInteger(lineList.get(6))
                    + this.transToInteger(lineList.get(7))
                    + this.transToInteger(lineList.get(8))
                    + this.transToInteger(lineList.get(9));
            BigDecimal stageAmountByYuan = NumberUtil.divide(String.valueOf(stageAmount), DIVIDE_NUM, 2);


            int principal = this.transToInteger(lineList.get(16));
            if (principal > zhonganRepayPaidBO.getPrincipal()) {
                zhonganRepayPaidBO.setPrincipal(principal);
            }
            int fee = this.transToInteger(lineList.get(17));
            if (fee > zhonganRepayPaidBO.getFee()) {
                zhonganRepayPaidBO.setFee(fee);
            }
            int warryFee = this.transToInteger(lineList.get(18));
            if (warryFee > zhonganRepayPaidBO.getWarryFee()) {
                zhonganRepayPaidBO.setWarryFee(warryFee);
            }
            int interest = this.transToInteger(lineList.get(19)) + this.transToInteger(lineList.get(20));
            if (interest > zhonganRepayPaidBO.getInterest()) {
                zhonganRepayPaidBO.setInterest(interest);
            }
            paidMap.put(repayNo + ":" + lineList.get(1), zhonganRepayPaidBO);

            List<String> stageInfoList =
                    CollectionUtils.isEmpty(zhonganRepayBO.getStageInfoList()) ? new ArrayList<>() : zhonganRepayBO.getStageInfoList();
            if (!stageInfoList.contains(lineList.get(1))) {
                stageInfoList.add(
                        lineList.get(1));
            }
            zhonganRepayBO.setStageInfoList(stageInfoList);
            zhonganRepayBO.setOrderAmount(
                    ((zhonganRepayBO.getOrderAmount() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderAmount()).add(stageAmountByYuan)).setScale(2)
            );

//            zhonganRepayBO.setOrderPrincipal(
//                    ((zhonganRepayBO.getOrderPrincipal() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderPrincipal()).add(principalByYuan)).setScale(2)
//            );
//
//            zhonganRepayBO.setOrderFee(
//                    ((zhonganRepayBO.getOrderFee() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderFee()).add(feeByYuan)).setScale(2)
//            );
//
//            zhonganRepayBO.setOrderWarryFee(
//                    ((zhonganRepayBO.getOrderWarryFee() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderWarryFee()).add(warryFeeByYuan)).setScale(2)
//            );
//
//            zhonganRepayBO.setOrderInterest(
//                    ((zhonganRepayBO.getOrderInterest() == null ? new BigDecimal(0) : zhonganRepayBO.getOrderInterest()).add(interestByYuan)).setScale(2)
//            );
            //已还针对拆分订单要聚合
            map.put(repayNo, zhonganRepayBO);
        }
        //根据还款号遍历还款订单已还map累加
        for (Map.Entry<String, ZhonganRepayPaidBO> entry : paidMap.entrySet()) {
            String key = entry.getKey();
            ZhonganRepayPaidBO zhonganRepayPaidBOStage = entry.getValue();
            String repayNoStage = key.split(":")[0];
            ZhonganRepayBO zhonganRepayBOStage = map.get(repayNoStage);

            BigDecimal principalByYuan = NumberUtil.divide(String.valueOf(zhonganRepayPaidBOStage.getPrincipal()), DIVIDE_NUM, 2);
            zhonganRepayBOStage.setOrderPrincipal(
                    ((zhonganRepayBOStage.getOrderPrincipal() == null ? new BigDecimal(0) : zhonganRepayBOStage.getOrderPrincipal()).add(principalByYuan)).setScale(2)
            );
            BigDecimal feeByYuan = NumberUtil.divide(String.valueOf(zhonganRepayPaidBOStage.getFee()), DIVIDE_NUM, 2);
            zhonganRepayBOStage.setOrderFee(
                    ((zhonganRepayBOStage.getOrderFee() == null ? new BigDecimal(0) : zhonganRepayBOStage.getOrderFee()).add(feeByYuan)).setScale(2)
            );
            BigDecimal warryFeeByYuan = NumberUtil.divide(String.valueOf(zhonganRepayPaidBOStage.getWarryFee()), DIVIDE_NUM, 2);
            zhonganRepayBOStage.setOrderWarryFee(
                    ((zhonganRepayBOStage.getOrderWarryFee() == null ? new BigDecimal(0) : zhonganRepayBOStage.getOrderWarryFee()).add(warryFeeByYuan)).setScale(2)
            );
            BigDecimal interestByYuan = NumberUtil.divide(String.valueOf(zhonganRepayPaidBOStage.getInterest()), DIVIDE_NUM, 2);
            zhonganRepayBOStage.setOrderInterest(
                    ((zhonganRepayBOStage.getOrderInterest() == null ? new BigDecimal(0) : zhonganRepayBOStage.getOrderInterest()).add(interestByYuan)).setScale(2)
            );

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
     * @param innerLendOrderNo
     * @param innerRepaySerial
     * @return 还呗借据流水号   外部借据号
     * 还呗还款流水号   外部还款流水号
     */
    private ZhonganUserLendAndRepayInfo getUserLendAndRepayInfo(String innerLendOrderNo, String innerRepaySerial) {
        String channel = RouteName_Code;
        logger.info("ZAXD getUserLendAndRepayInfo params:innerLendOrderNo={},innerRepaySerial={},channel={}", innerLendOrderNo, innerRepaySerial, channel);
        ZhonganUserLendAndRepayInfo zhonganUserLendAndRepayInfo = ZhonganUserLendAndRepayInfo.builder()
                .innerLendOrderId(innerLendOrderNo)
                .innerRepaySerial(innerRepaySerial)
                .build();

        //借款
        if (StringUtils.isNotEmpty(innerLendOrderNo)) {
            LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNoAndChannel(innerLendOrderNo, channel);
            if (lendOrder != null) {
                //用户id
                zhonganUserLendAndRepayInfo.setUserNo(lendOrder.getCuid());
                //外部借款订单号
                zhonganUserLendAndRepayInfo.setOutLendOrderId(lendOrder.getSerial());
                //银行卡号
                zhonganUserLendAndRepayInfo.setBankCardNo(lendOrder.getBankCardNo());
                //期数
                zhonganUserLendAndRepayInfo.setStage(lendOrder.getStage());
                //资方id
                LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(lendOrder.getSerial(), channel);
                zhonganUserLendAndRepayInfo.setAssetId(lendOrderExt == null ? "" : lendOrderExt.getAssetId());
                //放款时间
                zhonganUserLendAndRepayInfo.setLentTime(lendOrder.getLentTime());
            }
        }

        // 还款信息
        if (StringUtils.isNotEmpty(innerRepaySerial)) {
            RepayOrder repayOrder = repayOrderWrapMapper.queryByInnerSerial(innerRepaySerial);
            if (null != repayOrder) {
                //用户id
                zhonganUserLendAndRepayInfo.setUserNo(repayOrder.getCuid());
                //外部还款订单号
                zhonganUserLendAndRepayInfo.setOutRepaySerial(repayOrder.getSerial());
                //还款来源
                zhonganUserLendAndRepayInfo.setRepayFrom(repayOrder.getRepayFrom());
            }
        }
        logger.info("ZAXD getUserLendAndRepayInfo zhonganUserLendAndRepayInfo={}", JSONObject.toJSON(zhonganUserLendAndRepayInfo));
        return zhonganUserLendAndRepayInfo;
    }


    private String addDelimiter(List<Object> list, String delimiter) {
        String result = StringUtils.join(list.toArray(), delimiter);
        logger.info("ZAXD 对账文件处理 list:{},delimiter:{},result={}", list, delimiter, result);
        return result;
    }


    private int transToInteger(String number) {
        return StringUtils.isEmpty(number) ? 0 : Integer.valueOf(number).intValue();
    }


    //还款模式
    //  0-自动还款
    //  1-主动还款
    private int getRepayType(String repayForm) {
        if (RepayWay.MANUAL_REPAY.name().equals(repayForm)) {
            return 1;
        }
        return 0;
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


}
