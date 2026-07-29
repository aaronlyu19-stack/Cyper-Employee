package cn.caijiajia.channelcore.service.file;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ReconFileConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 出让文件推送
 * @author wuxiaoxing
 * @date 2024/10/31 17:17
 */
@Slf4j
@Service
public class OrderTransferFilePushService {

    @Autowired
    private OssService ossService;
    @Autowired
    private ReconFileConfigWrapMapper reconFileConfigWrapMapper;
    @Autowired
    private TradeBatchFileWrapMapper tradeBatchFileWrapMapper;

    /**
     * 出让文件推送
     * @param channel 渠道
     * @param fileType 文件类型
     * @param batchNo 批次号
     * @param dayDiff 上传数据差异天数
     * @throws Exception 抛出异常
     */
    public void transferFilePush(String channel, String fileType, String batchNo, Integer dayDiff) throws Exception {
        List<TradeBatchFile> batchList = tradeBatchFileWrapMapper.findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
        if (CollectionUtils.isNotEmpty(batchList) &&
                batchList.stream().anyMatch(file -> TradeBatchProcessStatusEnum.P.name().equals(file.getProcessStatus()) || TradeBatchProcessStatusEnum.S.name().equals(file.getProcessStatus()))) {
            log.warn(">>>{} 检测到 {} {} 已存在! 忽略.", channel, fileType, batchNo);
            return;
        }
        ReconFileConfig reconFileConfig = reconFileConfigWrapMapper.queryByChannelAndFileType(channel, fileType);
        if (Objects.isNull(reconFileConfig)) {
            log.warn(">>>{} {} 未配置! 忽略.", channel, fileType);
            return;
        }

        String fileDate = DateUtil.getDateAddN(batchNo, dayDiff);
        String fileName = String.format(reconFileConfig.getFilePreFix(), fileDate);

        // 生成上传数据
        List<String> dataList = generateDataList(reconFileConfig, batchNo);

        // 拼接本地文件路径
        String localFilePath = String.format("/temp/%s/%s/%s", channel, fileType, fileName);

        // 文件写入本地
        writeFileLocal(dataList, localFilePath, reconFileConfig);

        // 上传文件
        uploadFile(fileName,localFilePath, fileDate, reconFileConfig);

        // 创建新的批次文件记录，准备插入数据库
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(Joiner.on("/").join(reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress()));
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(channel);
        batchFile.setCreatedAt(new Date());
        batchFile.setUpdatedAt(batchFile.getCreatedAt());
        batchFile.setFileName(reconFileConfig.getFileName());
        batchFile.setFileType(fileType);
        batchFile.setFileUuid(UUID.randomUUID().toString());
        batchFile.setProcessStatus(TradeBatchProcessStatusEnum.S.name());//处理中
        batchFile.setFileTransfer(TradeBatchFileTransfer.O.name());//文件是 [输出|输入]
        batchFile.setSuperiorNo(batchFile.getFileUuid());
        // 插入新的批次文件记录
        tradeBatchFileWrapMapper.insert(batchFile);
    }

    private void uploadFile(String fileName,String localPath, String fileDate, ReconFileConfig reconFileConfig) {
        // 初始化并连接 SFTP 客户端
        FtpSupport ftpSupport = new SftpCommons();
        try {
            ftpSupport.connect(reconFileConfig.getUrl(), reconFileConfig.getPort(), reconFileConfig.getUserName(),
                    reconFileConfig.getUserPws());
            log.info("{} 打开sftp成功！", reconFileConfig.getChannel());
        } catch (RuntimeException e) {
            log.error("{} 打开sftp异常", reconFileConfig.getChannel(), e);
        }
        FileInputStream stpPutInp = null;
        String filePath = String.format(reconFileConfig.getFileDirectory(), fileDate);
        File file = new File(localPath);
        try {
            log.info("{} 开始上传文件,本地文件 {}", reconFileConfig.getChannel(), localPath);
            //创建目录
            ftpSupport.mkdirsFiles(filePath);
            // 打开文件输入流，上传文件
            stpPutInp = new FileInputStream(file);
            String dst = String.format("%s/%s",filePath,fileName);
            log.info("{} file push dst {}", reconFileConfig.getChannel(), dst);
            ftpSupport.put(stpPutInp, dst);
            log.info("{} 上传文件成功 dst {}", reconFileConfig.getChannel(), dst);

        } catch (Exception e) {
            throw new RuntimeException(String.format("%s %s 操作文件异常",reconFileConfig.getChannel(),reconFileConfig.getFileType()), e);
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

    private void writeFileLocal(List<String> dataList, String localFilePath, ReconFileConfig reconFileConfig) {

        try {
            if (CollectionUtils.isEmpty(dataList)) {
                // 写入空文件
                FileUtils.writeByteArrayToFile(new File(localFilePath), "".getBytes(StandardCharsets.UTF_8), true);
            }else{
                for (String context : dataList) {
                    // 将每条内容追加写入文件
                    FileUtils.writeByteArrayToFile(new File(localFilePath), (context + "\n").getBytes(StandardCharsets.UTF_8), true);
                }
            }
        } catch (Exception e) {
            // 记录异常信息并抛出运行时异常
            log.error("{} {} 生成文件异常.", reconFileConfig.getChannel(), reconFileConfig.getFileType(), e);
            throw new RuntimeException("生成文件异常.", e);
        }
    }

    private List<String> generateDataList(ReconFileConfig reconFileConfig, String batchNo) {

        List<String> dataList = Lists.newArrayList();

        ObjectListing listing = ossService.listObjects(reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress());
        if (listing.getObjectSummaries().isEmpty()) {
            log.warn(">>>{} 检测到 {},{} 内容为空!", reconFileConfig.getFileType(), reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress());
            return dataList;
        }

        List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
        for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
            if (reconFileConfig.getInnerFileAdress().equals(ossObjectSummary.getKey())) {
                log.warn("{} 非文件路径舍弃,path={}", reconFileConfig.getChannel(), ossObjectSummary.getKey());
                continue;
            }
            ossObjectSummaries.add(ossObjectSummary);
        }

        if (CollectionUtils.isEmpty(ossObjectSummaries)) {
            log.warn(">>>{} 检测到 {},{} 内容为空!", reconFileConfig.getChannel(), reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress());
        }
        log.info("{} 文件对账文件数量.size={},fileType={}", reconFileConfig.getChannel(), ossObjectSummaries.size(), reconFileConfig.getFileType());

        for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
            ObjectMetadata metadata = ossService.getObjectMetadata(ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
            log.info("{} 对账文件OSS fileType={},bucketName={},key={},metadata={}", reconFileConfig.getChannel(), reconFileConfig.getFileType(), ossObjectSummary.getBucketName(), ossObjectSummary.getKey(), JSON.toJSON(metadata));
            InputStream inputStream = null;
            Reader reader = null;
            try {
                log.info(">>>>>{} 开始下载OSS桶 , bucketName:{},key:{}", reconFileConfig.getChannel(), ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                inputStream = ossService.downloadFile(reconFileConfig.getInnerOssBucketName(), ossObjectSummary.getKey());
                reader = new InputStreamReader(inputStream, "UTF-8");
                @SuppressWarnings("resource") CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                log.info("{} csvParser.getRecordNumbe={},fileType={}", reconFileConfig.getChannel(), csvParser.getRecordNumber(), reconFileConfig.getFileType());

                handleData(csvParser, dataList, batchNo, reconFileConfig.getFileType());

                reader.close();
                inputStream.close();
            } catch (Exception e) {
                log.warn("解析文件异常", e);
                throw new RuntimeException("解析文件异常", e);
            } finally {
                try {
                    if (null != reader) {
                        reader.close();
                    }
                    if (null != inputStream) {
                        inputStream.close();
                    }
                } catch (IOException e) {
                    log.error("关闭流异常", e);
                }
            }
        }
        return dataList;
    }

    private void handleData(CSVParser csvParser, List<String> dataList, String batchNo, String fileType) {
        for (CSVRecord csvRecord : csvParser) {
            // 明细每行数据
            Iterator<String> lineStr = csvRecord.iterator();
            List<String> lineList = new ArrayList<>();
            while (lineStr.hasNext()) {
                lineList.add(lineStr.next());
            }
            log.info("handleRepayData batchNo={},fileType={},lineList={}", batchNo, fileType, lineList);
            int batchNoIndex = lineList.size() - 1; // 批次号坐标

            ///// 判断 ‘批次号’ 值是否与今天批次号相等
            if (!(batchNo.equals(lineList.get(batchNoIndex)))) {
                log.info("{}文件内容批次号{}与当天批次号{}不相等", fileType, lineList.get(batchNoIndex), batchNo);
                String logError = String.format("当前第%s行,发现批次号%s,与今天批次号%s不一致。忽略数据", csvRecord.getRecordNumber(), lineList.get(batchNoIndex), batchNo);
                log.error(logError, new RuntimeException("当前行数据不是今天数据"));
                break;
            }
            dataList.add(StringUtils.join(lineList, ",",0,lineList.size()-1));
        }
    }
}
