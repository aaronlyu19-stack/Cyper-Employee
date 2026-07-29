package cn.caijiajia.channelcore.openapi.service.ksqb;

import cn.caijiajia.channelcore.config.service.file.ConfigFilePushDataService;
import cn.caijiajia.channelcore.config.service.file.vo.*;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ReconFileConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RepayOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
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
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE;

/**
 * 快手钱包对账文件推送
 *
 * @author wuxiaoxing
 * @date 2023/8/13 0:16
 */
@Service
@Slf4j
public class KsqbFilePushService {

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
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private KsqbIncomeService ksqbIncomeService;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private RepayOrderWrapMapper repayOrderWrapMapper;

    protected String tempPath() {
        return "/tmp/KSQB";
    }

    protected String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }

    /**
     * 文件推送处理。
     * 根据批次号和文件类型，检查是否已存在相同批次号和文件类型的文件。如果不存在，则根据配置生成文件，上传文件到指定位置，并记录文件信息到数据库。
     *
     * @param batchNo  批次号
     * @param fileType 文件类型
     */
    public void filePush(String batchNo, String fileType) {

        // 根据渠道、文件类型和批次号查询已存在的文件批次列表
        List<TradeBatchFile> batchList = tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(channel(),
                fileType, batchNo);

        // 如果查询到已存在的文件，则记录日志并返回
        if (!batchList.isEmpty()) {
            logger.info(">>>{} 检测到 {},{},{} 已存在,忽略!", channel(), fileType, fileType, batchNo);
            return;
        }

        // 根据渠道和文件类型查询文件配置信息
        ReconFileConfig reconFileConfig = reconFileConfigWrapMapper.queryByChannelAndFileType(channel(), fileType);

        String fileDate;
        try {
            // 尝试根据批次号解析文件日期
            fileDate = DateUtil.getDateAddN(batchNo, -1);
        } catch (Exception e) {
            // 如果解析异常，记录日志并抛出异常
            log.error("解析日期异常.", e);
            throw new RuntimeException("解析日期异常.", e);
        }
        // 根据文件配置前缀和解析的日期生成文件名
        String fileName = String.format("%s%s%s", reconFileConfig.getFilePreFix(), fileDate,".csv");
        // 生成文件
        generateFile(reconFileConfig, batchNo, fileType, fileName, fileDate);
        // 上传文件
        uploadReconFile(fileDate, fileType, fileName, reconFileConfig);
        // 创建并插入新的文件批次信息到数据库
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(fileType);
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(channel());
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

    /**
     * 上传 recon 文件到指定的 SFTP 服务器。
     *
     * @param fileDate        文件日期，用于在服务器端创建文件目录
     * @param fileType        文件类型，用于在本地和服务器端组织文件
     * @param fileName        文件名，包括文件的扩展名
     * @param reconFileConfig SFTP 服务器配置，包括 URL、端口、用户名和密码
     * @throws RuntimeException 当 SFTP 连接失败或文件操作异常时抛出
     */
    private void uploadReconFile(String fileDate, String fileType, String fileName, ReconFileConfig reconFileConfig) {
        // 初始化并连接 SFTP 客户端
        FtpSupport ftpSupport = new SftpCommons();
        try {
            ftpSupport.connect(reconFileConfig.getUrl(), reconFileConfig.getPort(), reconFileConfig.getUserName(),
                    reconFileConfig.getUserPws());
            log.info("{} 打开sftp成功！", channel());
        } catch (RuntimeException e) {
            log.error("{} 打开sftp异常", channel(), e);
        }
        FileInputStream stpPutInp = null;
        // 构造本地文件路径
        String localPath = String.format("%s/%s/%s", this.tempPath(), fileType, fileName);
        File file = new File(localPath);
        try {
            log.info("{} 开始上传文件,本地文件:{}", channel(), localPath);
            // 创建服务器端目录
            String fileDirectory = String.format("%s%s", reconFileConfig.getFileDirectory(), fileDate);
            //创建目录
            ftpSupport.mkdirs(fileDirectory);
            // 打开文件输入流，上传文件
            stpPutInp = new FileInputStream(file);
            String dst = String.format("%s/%s", fileDirectory, fileName);
            log.info("{} file push ftpPath={},dst={}", channel(), fileDate, dst);
            ftpSupport.put(stpPutInp, dst);
            log.info("{} 上传文件成功 dst:{}", channel(), dst);

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(String.format("%s 操作文件异常", channel()), e);
        } finally {
            // 关闭文件输入流，删除本地文件，断开 SFTP 连接
            try {
                if (stpPutInp != null) {
                    stpPutInp.close();
                }

            } catch (IOException e) {
                log.error("关闭流异常", e);
            }
            FileUtils.deleteQuietly(file);
            ftpSupport.disconnect();
        }
    }

    /**
     * 根据给定的配置生成文件。该方法主要负责从OSS服务中下载指定路径下的文件，解析这些文件，并将解析结果写入本地文件。
     *
     * @param reconFileConfig 重建文件的配置，包含文件类型、OSS桶名称、文件地址等信息。
     * @param batchNo         批次号，用于标识数据的批次。
     * @param fileType        文件类型，根据不同的文件类型执行不同的解析逻辑。
     * @param fileName        文件名，用于标识具体的文件。
     */
    private void generateFile(ReconFileConfig reconFileConfig, String batchNo, String fileType, String fileName, String fileDate) {
        // 记录开始解析的日志信息
        logger.info(">>>{} 解析 fileType:{}, buketName:{}, fileName:{}, ossAddress:{}, ", channel(), reconFileConfig.getFileType(),
                reconFileConfig.getInnerOssBucketName(), reconFileConfig.getFileName(), reconFileConfig.getInnerFileAdress());
        // 列出指定桶和地址下的所有对象
        ObjectListing listing = ossService.listObjects(reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress());
        // 检查列表是否为空，如果为空，则直接写入空数据到本地文件并返回
        if (listing.getObjectSummaries().isEmpty()) {
            logger.warn(">>>{} 检测到 {},{} 内容为空!", channel(), reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress());
            writeFileLocal(fileType, fileName, Lists.newArrayList(), reconFileConfig);
            return;
        }
        // 过滤掉地址相同的对象，并收集剩余的对象概要
        List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
        for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
            if (reconFileConfig.getInnerFileAdress().equals(ossObjectSummary.getKey())) {
                logger.warn("{} 非文件路径舍弃,path={}", channel(), ossObjectSummary.getKey());
                continue;
            }
            ossObjectSummaries.add(ossObjectSummary);
        }

        // 再次检查收集到的对象概要列表是否为空，如果为空，则写入空数据到本地文件并返回
        if (CollectionUtils.isEmpty(ossObjectSummaries)) {
            logger.warn(">>>{} 检测到 {},{} 内容为空!", channel(), reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress());
            writeFileLocal(fileType, fileName, Lists.newArrayList(), reconFileConfig);
            return;
        }
        // 记录文件数量和文件类型的日志信息
        logger.info("{} 文件对账文件数量.size={},fileType={}", channel(), ossObjectSummaries.size(), reconFileConfig.getFileType());
        // 用于存储解析结果的数据列表
        List<FileInfo> dataList = new ArrayList<>();
        for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
            InputStream inputStream = null;
            Reader reader = null;
            try {
                // 下载指定的OSS对象并打开输入流
                logger.info(">>>>>{} 开始下载OSS桶 , bucketName:{},key:{}", channel(), ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                inputStream = ossService.downloadFile(reconFileConfig.getInnerOssBucketName(), ossObjectSummary.getKey());
                reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                @SuppressWarnings("resource") CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                logger.info("{} csvParser.getRecordNumbe={},fileType={}", channel(), csvParser.getRecordNumber(), reconFileConfig.getFileType());
                // 借款文件
                if ("lendFile".equals(reconFileConfig.getFileType())) {
                    handleLendData(csvParser, batchNo, reconFileConfig, dataList);
                }
                // 还款文件
                if ("repayFile".equals(reconFileConfig.getFileType())) {
                    handleRepayData(csvParser, batchNo, reconFileConfig, dataList);
                }

                //还款计划文件
                if ("repayPlanFile".equals(reconFileConfig.getFileType())) {
                    handleRepayPlanData(csvParser, batchNo, reconFileConfig, dataList);
                }

                //授信文件
                if ("creditFile".equals(reconFileConfig.getFileType())) {
                    handleCreditData(csvParser, batchNo, reconFileConfig, dataList);
                }

            } catch (Exception e) {
                // 记录解析文件异常的日志
                logger.warn("{} 解析文件异常", channel(), e);
                throw new RuntimeException(String.format("%s 解析文件异常", channel()), e);
            } finally {
                // 尝试关闭读取器和输入流
                try {
                    if (null != reader) {
                        reader.close();
                    }
                    if (null != inputStream) {
                        inputStream.close();
                    }
                } catch (IOException e) {
                    logger.error("{} 关闭流异常", channel(), e);
                }
            }

        }
        if ("lendFile".equals(reconFileConfig.getFileType())) {
            ksqbIncomeService.incomeNotify(dataList, fileDate,channel());
        }
        // 将解析结果写入本地文件
        writeFileLocal(fileType, fileName, dataList, reconFileConfig);
    }

    public void handleRepayPlanData(CSVParser csvParser, String batchNo, ReconFileConfig reconFileConfig, List<FileInfo> repayPlanInfos) {
        for (CSVRecord csvRecord : csvParser) {
            // 明细每行数据
            Iterator<String> lineStr = csvRecord.iterator();
            // 转list
            List<String> lineList = configFilePushDataService.transList(lineStr);
            logger.info("handleRepayPlanData batchNo={},fileType={},lineList={}", batchNo, reconFileConfig.getFileType(), lineList);
            int batchNoIndex = lineList.size() - 1; // 批次号坐标

            ///// 判断 ‘批次号’ 值是否与今天批次号相等
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                logger.info("{}文件内容批次号{}与当天批次号{}不相等", reconFileConfig.getFileType(), lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据", csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }

            //已还金额
            Integer padAmo = Integer.parseInt(lineList.get(10))
                    + Integer.parseInt(lineList.get(11))
                    + Integer.parseInt(lineList.get(12))
                    + Integer.parseInt(lineList.get(13))
                    + Integer.parseInt(lineList.get(14))
                    + Integer.parseInt(lineList.get(15));
            //应还金额
            Integer shdAmo = Integer.parseInt(lineList.get(4))
                    + Integer.parseInt(lineList.get(5))
                    + Integer.parseInt(lineList.get(6))
                    + Integer.parseInt(lineList.get(7))
                    + Integer.parseInt(lineList.get(8))
                    + Integer.parseInt(lineList.get(9));

            repayPlanInfos.add(
                    RepayPlanInfo.builder()
                            .ordNo(lineList.get(0))
                            .temNo(Integer.parseInt(lineList.get(1)))
                            .padAmo(padAmo)
                            .shdAmo(shdAmo)
                            .padPri(Integer.parseInt(lineList.get(10)))
                            .padInt(Integer.parseInt(lineList.get(11)))
                            .padGuaFee(Integer.parseInt(lineList.get(12)))
                            .padPreFee(Integer.parseInt(lineList.get(13)))
                            .padPen(Integer.parseInt(lineList.get(14)))
                            .padLatFee(Integer.parseInt(lineList.get(15)))
                            .shdPri(Integer.parseInt(lineList.get(4)))
                            .shdInt(Integer.parseInt(lineList.get(5)))
                            .shdGuaFee(Integer.parseInt(lineList.get(6)))
                            .shdPreFee(Integer.parseInt(lineList.get(7)))
                            .shdPen(Integer.parseInt(lineList.get(8)))
                            .shdLatFee(Integer.parseInt(lineList.get(9)))
                            .batNo(lineList.get(28))
                            .outOrdNo(lineList.get(22))
                            .totalStage(Integer.valueOf(lineList.get(23)))
                            .payOffDate(StringUtils.isNotBlank(lineList.get(24)) && lineList.get(24).length() == 10 ? DateUtil.convert2Str(DateUtil.convert2Date(lineList.get(24), DateUtil.STANDARD_DATE_FORMAT), SECOND_DATE_FORMAT) : "")
                            .payOffDateLong(StringUtils.isNotBlank(lineList.get(24)) && lineList.get(24).length() == 10 ? DateUtil.convert2Date(lineList.get(24), DateUtil.STANDARD_DATE_FORMAT).getTime() : 0)
                            .repaymentDate(DateUtil.convert2Str(DateUtil.convert2Date(lineList.get(25), DateUtil.STANDARD_DATE_FORMAT), SECOND_DATE_FORMAT))
                            .repaymentDateLong(DateUtil.convert2Date(lineList.get(25), DateUtil.STANDARD_DATE_FORMAT).getTime())
                            .planStatus(lineList.get(26))
                            .exceedStatus(lineList.get(27))
                            .wavPrin(Integer.parseInt(lineList.get(16)))
                            .wavInt(Integer.parseInt(lineList.get(17)))
                            .wavPen(Integer.parseInt(lineList.get(18)))
                            .wavLateFee(Integer.parseInt(lineList.get(19)))
                            .wavGuarFee(Integer.parseInt(lineList.get(20)))
                            .wavPreFee(Integer.parseInt(lineList.get(21)))
                            .repayType(lineList.get(28))
                            .overdueDays(Integer.valueOf(lineList.get(29)))
                            .build());
        }
    }

    /**
     * 处理还款数据
     *
     * @param csvParser       CSV解析器，用于遍历CSV文件的每行记录
     * @param batchNo         当天的批次号
     * @param reconFileConfig 对账文件配置信息，包含文件类型等配置
     * @param repayInfos      还款信息列表，用于存储处理过程中的还款信息对象
     */
    private void handleRepayData(CSVParser csvParser, String batchNo, ReconFileConfig reconFileConfig, List<FileInfo> repayInfos) {
        for (CSVRecord csvRecord : csvParser) {
            // 处理每行CSV记录
            Iterator<String> lineStr = csvRecord.iterator();
            // 将当前行数据转换为List格式
            List<String> lineList = configFilePushDataService.transList(lineStr);
            logger.info("handleRepayData batchNo={},fileType={},lineList={}", batchNo, reconFileConfig.getFileType(), lineList);
            int batchNoIndex = lineList.size() - 1; // 批次号坐标

            // 检查批次号是否匹配
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                // 如果批次号不匹配，则记录日志并跳出当前循环
                logger.info("{}文件内容批次号{}与当天批次号{}不相等", reconFileConfig.getFileType(), lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据", csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }
            // 根据内部序列号查找已有的还款信息
            RepayInfo repayInfo = (RepayInfo) repayInfos.stream()
                    .filter(e -> ((RepayInfo) e).getOutRepayNo().equals(lineList.get(0)))
                    .findFirst().orElse(null);

            // 如果未找到对应的还款信息，则根据外部序列号查询还款订单，并构建新的还款信息
            if (Objects.isNull(repayInfo)) {
                RepayOrder repayOrder = repayOrderWrapMapper.queryBySerialAndChannel(lineList.get(0), lineList.get(2));
                // 如果还款订单不存在，则跳过当前记录的处理
                if (Objects.isNull(repayOrder)) {
                    continue;
                }

                List<Integer> stages = JSON.parseArray(repayOrder.getStages(), Integer.class);

                // 构建新的还款信息对象
                repayInfo = RepayInfo.builder()
                        .outRepayNo(repayOrder.getSerial())
                        .innerSerial(repayOrder.getInnerSerial())
                        .stages(StringUtils.join(stages,"#"))
                        .build();
                // 如果还款订单中有结果信息，则解析并设置到还款信息对象
                if (StringUtils.isNotBlank(repayOrder.getResultInfo())) {
                    RepayApplyResultResp repayApplyResultResp = JSON.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);
                    repayInfo.setRepayAmount(repayApplyResultResp.getSuccessAmount());
                    setRepayAmountIfAbsent(repayInfo, repayOrder);
                    repayInfo.setRepayTimeLong(Optional.of(repayApplyResultResp)
                            .map(RepayApplyResultResp::getUpdateAt)
                            .orElse(repayOrder.getUpdatedAt())
                            .getTime());
                }
                if (repayInfo.getRepayAmount() != null && repayInfo.getRepayAmount() > 0) {
                    repayInfo.setRepayStatus(RespChannelCoreCode.STATUS_S.getCode());
                } else {
                    repayInfo.setRepayStatus(RespChannelCoreCode.STATUS_F.getCode());
                }

                // 将新的还款信息添加到列表中
                repayInfos.add(repayInfo);
            }
        }
    }

    private void setRepayAmountIfAbsent(RepayInfo repayInfo, RepayOrder repayOrder) {
        if (repayInfo == null || repayInfo.getRepayAmount() != null) {
            return;
        }
        try {
            JSONObject resultInfo = JSON.parseObject(repayOrder.getResultInfo());
            if (resultInfo == null) {
                return;
            }
            repayInfo.setRepayAmount(resultInfo.getInteger("repaySuccessAmount"));
        } catch (Exception e) {
            log.error("ks resultInfo parse error", e);
        }
    }

    /**
     * 处理贷款明细数据
     *
     * @param csvParser       CSV文件解析器，用于遍历CSV文件的每一行记录
     * @param batchNo         批次号，用于核对数据的批次一致性
     * @param reconFileConfig 核对文件配置信息，包含文件类型、渠道等重要配置
     * @param lendInfos       贷款信息列表，用于存储处理过的贷款明细数据
     */
    public void handleLendData(CSVParser csvParser, String batchNo, ReconFileConfig reconFileConfig, List<FileInfo> lendInfos) {
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 转换当前行记录为列表形式
            List<String> lineList = configFilePushDataService.transList(lineStr);
            logger.info("{} handleLendData batchNo={},fileType={},lineList={}", reconFileConfig.getChannel(), batchNo, reconFileConfig.getFileType(), lineList);
            // 确认批次号是否一致
            int batchNoIndex = csvRecord.size() - 1;
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                // 批次号不一致时，记录日志并跳出当前循环
                logger.info("{} {}文件内容批次号{}与当天批次号{}不相等", reconFileConfig.getChannel(), reconFileConfig.getFileType(), lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据", csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }

            // 根据订单号查找或创建贷款信息
            LendInfo lendInfo = (LendInfo) lendInfos.stream()
                    .filter(e -> ((LendInfo) e).getOutOrdNo().equals(lineList.get(0)))
                    .findFirst().orElse(null);

            if (Objects.isNull(lendInfo)) {
                // 如果找不到对应的贷款信息，则创建新的贷款信息并填充数据
                lendInfo = new LendInfo();
                LendOrder lendOrder = lendOrderWrapMapper.queryBySerialAndChannel(lineList.get(0), reconFileConfig.getChannel());

                // 查询并处理用户的贷款记录
                List<LendOrder> lendOrderList = lendOrderWrapMapper.queryLentOrdersByUidAndChannel(lendOrder.getUid(), lendOrder.getChannel());
                List<LendOrder> lendOrders = lendOrderList.stream()
                        .filter(e -> e.getCreatedAt().before(lendOrder.getCreatedAt()) && !e.getOrderNo().equals(lendOrder.getOrderNo()))
                        .collect(Collectors.toList());

                // 填充贷款信息详情
                lendInfo.setOrdNo(lendOrder.getOrderNo());
                lendInfo.setLentTime(Objects.nonNull(lendOrder.getLentTime())?new SimpleDateFormat(SIMPLE_DATE_TIME_FORMAT_ONE).format(lendOrder.getLentTime()):null);
                lendInfo.setAmount(Integer.valueOf(lineList.get(4)));
                if (StringUtils.isNotBlank(lineList.get(7))) {
                    lendInfo.setFirstInterestDate(DateUtil.convert2Date(lineList.get(7), DateUtil.STANDARD_DATE_FORMAT).getTime());
                }
                lendInfo.setFirstLend(lendOrders.size() >= 1 ? 2 : 1);
                lendInfo.setTotalStage(lendOrder.getStage());

                lendInfo.setOutOrdNo(lendOrder.getSerial());
                lendInfo.setUserInfo(configFilePushDataService.buildUserInfo(lendOrder));
                lendInfo.setRate(lineList.get(8));
                lendInfo.setLendStatus(configFilePushDataService.getLendStatus(lendOrder.getLoanStatus()));
                // 将新创建的贷款信息添加到列表中
                lendInfos.add(lendInfo);
            }

        }
    }

    /**
     * 将数据写入本地文件。
     *
     * @param fileType        文件类型，用于指定目标文件的类型。
     * @param fileName        文件名称，指定将要创建的文件的名称。
     * @param dataList        包含文件内容信息的列表，每个FileInfo对象代表文件中的一条数据。
     * @param reconFileConfig 重建文件的配置，包含通道、文件类型等配置信息。
     */
    private void writeFileLocal(String fileType, String fileName, List<FileInfo> dataList, ReconFileConfig reconFileConfig) {
        // 构建文件内容
        List<String> contextList = configFilePushDataService.buildContext(dataList, reconFileConfig.getChannel(), reconFileConfig.getFileType());
        // 拼接本地文件路径
        String localFilePath = String.format("%s/%s/%s", tempPath(), fileType, fileName);
        // 当内容列表不为空时，将内容写入文件
        if (CollectionUtils.isNotEmpty(contextList)) {
            try {
                for (String context : contextList) {
                    // 将每条内容追加写入文件
                    FileUtils.writeByteArrayToFile(new File(localFilePath), (context+"\n").getBytes(StandardCharsets.UTF_8), true);
                }
            } catch (Exception e) {
                // 记录异常信息并抛出运行时异常
                logger.error(reconFileConfig.getChannel() + "生成文件异常.", e);
                throw new RuntimeException("生成文件异常.", e);
            }
        }
    }

    /**
     * 处理信用数据
     *
     * @param csvParser       CSV解析器，用于遍历CSV文件的每行记录
     * @param batchNo         批次号，用于核对数据的批次一致性
     * @param reconFileConfig 核对文件配置，包含文件类型和渠道等信息
     * @param creditInfos     信用信息列表，用于存储处理后的信用信息
     */
    private void handleCreditData(CSVParser csvParser, String batchNo, ReconFileConfig reconFileConfig, List<FileInfo> creditInfos) {
        for (CSVRecord csvRecord : csvParser) {
            Iterator<String> lineStr = csvRecord.iterator();
            // 转换每行记录为列表
            List<String> lineList = configFilePushDataService.transList(lineStr);
            logger.info("{} handleCreditData batchNo={},fileType={},lineList={}", reconFileConfig.getChannel(), batchNo, reconFileConfig.getFileType(), lineList);
            // 确认批次号是否一致
            int batchNoIndex = csvRecord.size() - 1;
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                // 批次号不一致时记录日志
                logger.info("{} {}文件内容批次号{}与当天批次号{}不相等", reconFileConfig.getChannel(), reconFileConfig.getFileType(), lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据", csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                logger.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }
            // 查找或创建信用信息，并查询授信结果
            CreditInfo creditInfo = (CreditInfo) creditInfos.stream()
                    .filter(e -> ((CreditInfo) e).getApplyNo().equals(lineList.get(0)))
                    .findFirst().orElse(null);

            if (Objects.isNull(creditInfo)) {
                creditInfo = new CreditInfo();
                // 填充信用信息基础字段
                creditInfo.setApplyNo(lineList.get(0));
                creditInfo.setUid(lineList.get(1));
                creditInfo.setChannel(lineList.get(2));

                UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(creditInfo.getApplyNo(), creditInfo.getChannel());
                creditInfo.setCuid(userApplyLog.getCuid());
                if (SubmitStatusEnum.SUBMIT_SUCCESS.name().equals(userApplyLog.getStatus())) {
                    // 查询授信结果
                    QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(creditInfo.getUid(), channel());
                    creditInfo.setResult(queryCreditResponse.getResult());
                    creditInfo.setLimit(queryCreditResponse.getLimit());
                    creditInfo.setMaxAmount(queryCreditResponse.getMaxAmount());
                    if (CollectionUtils.isNotEmpty(queryCreditResponse.getLoanRate())) {
                        creditInfo.setLoanRate(queryCreditResponse.getLoanRate().get(0));
                    }
                    creditInfo.setApprovalTime(queryCreditResponse.getApprovalTime());
                } else {
                    // 根据不同的提交状态设置信用信息结果
                    SubmitStatusEnum submitStatusEnum = SubmitStatusEnum.valueOf(userApplyLog.getStatus());
                    switch (submitStatusEnum) {
                        //失败
                        case SUBMIT_FAIL:
                            creditInfo.setResult(RespChannelCoreCode.STATUS_F.getCode());
                            break;
                        //处理中
                        case INIT:
                        case SUBMITING:
                            creditInfo.setResult(RespChannelCoreCode.STATUS_P.getCode());
                            break;
                        //成功
                        default:
                            creditInfo.setResult(RespChannelCoreCode.STATUS_S.getCode());
                            break;
                    }
                }
                creditInfos.add(creditInfo);
            }
        }
    }


}
