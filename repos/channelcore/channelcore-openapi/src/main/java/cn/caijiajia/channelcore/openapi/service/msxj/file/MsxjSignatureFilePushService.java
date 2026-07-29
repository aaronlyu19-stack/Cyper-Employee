package cn.caijiajia.channelcore.openapi.service.msxj.file;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ReconFileConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.esign.EsignFeignClient;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 签章文件推送
 * @author wuxiaoxing
 * @date 2023/9/4 17:57
 */
@Service
@Slf4j
public class MsxjSignatureFilePushService {

    @Autowired
    private EsignFeignClient esignFeignClient;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private OssService ossService;
    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;
    @Autowired
    private TradeBatchFileService tradeBatchFileService;
    @Autowired
    private ReconFileConfigWrapMapper reconFileConfigWrapMapper;

    private static final String TMP_PATH = "/temp/MSXJ";

    /**
     * 文件推送函数，用于根据批次号、文件类型和渠道从外部系统下载文件，然后上传到另一个系统，并记录文件信息。
     *
     * @param batchNo 批次号，用于标识一批文件。
     * @param fileType 文件类型，用于区分不同类型的文件。
     * @param channel 渠道标识，用于区分不同的数据来源或推送目标。
     * @throws RuntimeException 如果解析日期出现异常，则抛出运行时异常。
     */
    public void filePush(String batchNo, String fileType, String channel) {
        // 根据批次号、文件类型和渠道查询已存在的批次文件列表
        List<TradeBatchFile> batchList = tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(channel,
                fileType, batchNo);

        // 如果已存在相同批次号、文件类型和渠道的文件，则直接返回，忽略本次推送
        if (!batchList.isEmpty()) {
            // 记录解析日期的异常信息，并抛出运行时异常
            log.info(">>>{} 检测到 {},{},{} 已存在,忽略!", channel, fileType, fileType, batchNo);
            return;
        }

        String fileDate;
        // 尝试根据批次号解析日期，可能会抛出异常
        try {
            fileDate = DateUtil.getDateAddN(batchNo, -1);
        } catch (Exception e) {
            log.error("解析日期异常.", e);
            throw new RuntimeException("解析日期异常.", e);
        }

        // 构造本地临时文件夹路径
        String localTempFolder = String.format("%s/%s", TMP_PATH, fileType);
        // 下载文件到本地临时目录
        downLoadLendFile(fileDate, channel, localTempFolder);
        // 查询对账文件配置信息
        ReconFileConfig reconFileConfig = reconFileConfigWrapMapper.queryByChannelAndFileType(channel, fileType);
        // 上传文件到目标系统
        uploadFile(channel, fileDate, fileType, localTempFolder, reconFileConfig);

        // 创建新的批次文件记录，准备插入数据库
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(fileType);
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(channel);
        batchFile.setCreatedAt(new Date());
        batchFile.setUpdatedAt(batchFile.getCreatedAt());
        batchFile.setFileName(fileType);
        batchFile.setFileType(fileType);
        batchFile.setFileUuid(UUID.randomUUID().toString());
        batchFile.setProcessStatus(TradeBatchProcessStatusEnum.S.name());//处理中
        batchFile.setFileTransfer(TradeBatchFileTransfer.O.name());//文件是 [输出|输入]
        batchFile.setSuperiorNo(batchFile.getFileUuid());
        // 插入新的批次文件记录
        tradeBatchFileService.insert(batchFile);
    }

    private void uploadFile(String channel, String fileDate, String fileType, String localTempFolder, ReconFileConfig reconFileConfig) {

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
        File fileFolder = new File(localTempFolder);
        File[] uploadFiles = BooleanUtils.isTrue(fileFolder.exists()) ? fileFolder.listFiles() : null;

        try {
            log.info("{} 开始上传文件,本地文件:{}", channel, localTempFolder);
            // 在SFTP服务器上创建文件目录
            String fileDirectory = String.format("%s/%s", reconFileConfig.getFileDirectory(), fileDate);
            ftpSupport.mkdirs(fileDirectory);
            String fileTypeDirectory = String.format("%s/%s", fileDirectory, fileType);
            ftpSupport.mkdirs(fileTypeDirectory);
            if (Objects.nonNull(uploadFiles) && uploadFiles.length > 0) {
                for (File file : uploadFiles) {
                    ftpSupport.mkdirs(fileDirectory);
                    // 打开本地文件的输入流，准备上传
                    stpPutInp = new FileInputStream(file);

                    String dst = String.format("%s/%s", fileTypeDirectory, file.getName());
                    log.info("{} file push ftpPath={},dst={}", channel, fileDate, dst);
                    // 上传文件到SFTP服务器
                    ftpSupport.put(stpPutInp, dst);
                }
            }
            String okFilePath = String.format("%s/%s", localTempFolder, "OK");
            FileUtils.writeByteArrayToFile(new File(okFilePath), "".getBytes(StandardCharsets.UTF_8), true);
            stpPutInp = new FileInputStream(okFilePath);
            ftpSupport.put(stpPutInp, String.format("%s/%s", fileTypeDirectory, "OK"));
            log.info("{} 上传文件成功 dst:{}", channel, fileDirectory);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("操作文件异常", e);
        } finally {
            // 关闭文件输入流，删除本地文件，断开 SFTP 连接
            try {
                if (stpPutInp != null) {
                    stpPutInp.close();
                }
            } catch (IOException e) {
                // 记录关闭流过程中出现的异常信息
                log.error("关闭流异常", e);
            }
            // 断开与SFTP服务器的连接，释放网络资源
            ftpSupport.disconnect();

            // 删除本地的临时文件，避免占用磁盘空间
            FileUtils.deleteQuietly(fileFolder);

        }
    }

    private void downLoadLendFile(String fileDate, String channel, String localTempFolder) {
        List<LendOrderExt> lendOrders = lendOrderExtWrapMapper.queryLendOrderExtsByChannelAndBatchNo(channel, fileDate, LendOrderExtStatusEnum.SUCCESS.name());
        if (CollectionUtils.isEmpty(lendOrders)) {
            return;
        }

        for (LendOrderExt lendOrderExt : lendOrders) {
            LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNoAndChannel(lendOrderExt.getOrderNo(), channel);
            //获取签章协议
            List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", lendOrder.getOrderNo(), null, lendOrder.getUid(),
                    SceneCodeEnum.LOAN_STEP.name(), "api", channel);
            if (CollectionUtils.isEmpty(snapshotResponseList)) {
                log.warn("{} 未查询到本订单 {} 协议！", channel, lendOrderExt.getOrderNo());
            }

            List<SnapshotResponse> contractList = Lists.newArrayList();
            List<SnapshotResponse> guaranteeList = Lists.newArrayList();

            for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                Map paramsMap = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
                if (lendOrder.getOrderNo().equals(snapshotResponse.getBizSerial())
                        || (Objects.nonNull(paramsMap) && lendOrder.getOrderNo().equals(paramsMap.get("contractNoNew")))) {
                    if ("LEND_CONTRACT".equals(snapshotResponse.getContractType())) {
                        contractList.add(snapshotResponse);
                    }
                    if ("ENTRUST_GUARANTEE".equals(snapshotResponse.getContractType())) {
                        guaranteeList.add(snapshotResponse);
                    }
                }
            }

            if (contractList.size() > 0) {
                downLoadFileFromOss(contractList.get(0), lendOrder.getSerial() + "_X03.pdf", localTempFolder);
            }
            if (guaranteeList.size() > 0) {
                downLoadFileFromOss(guaranteeList.get(0), lendOrder.getSerial() + "_X04.pdf", localTempFolder);
            }
            if (guaranteeList.size() > 1) {
                downLoadFileFromOss(guaranteeList.get(1), lendOrder.getSerial() + "_X05.pdf", localTempFolder);
            }
        }
    }

    private void downLoadFileFromOss(SnapshotResponse snapshotResponse, String pdfName, String localTempFolder) {
        String bucketName = snapshotResponse.getBucketName();
        if (StringUtils.isEmpty(bucketName)) {
            log.warn("esign oss bucketName is null.snapshotResponse={}", JSONObject.toJSON(snapshotResponse));
            bucketName = configs.getEsignOssBucketName();
        }
        String filePath = snapshotResponse.getFilePath();

        InputStream inputStream = null;
        try {
            File file = new File(localTempFolder);
            if (!file.exists()) {
                file.mkdirs();
            }
            inputStream = ossService.downloadFile(bucketName, filePath);
            String localTempFilePath = String.format("%s/%s", localTempFolder, pdfName);
            FileUtils.writeByteArrayToFile(new File(localTempFilePath), IOUtils.toByteArray(inputStream), false);
        } catch (IOException e) {
            log.error("下载pdf异常", e);
            throw new RuntimeException("下载pdf异常", e);
        } finally {
            if (Objects.nonNull(inputStream)) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // 获取文件 oss 信息
    private List<SnapshotResponse> getSnapshotsByScene(String source, String serial, String templateCode,
                                                      String uid, String sceneCode, String fromApp, String channel) {
        return esignFeignClient.snapshotsByScene(source, serial,
                templateCode, uid, sceneCode, fromApp, channel);
    }

}
