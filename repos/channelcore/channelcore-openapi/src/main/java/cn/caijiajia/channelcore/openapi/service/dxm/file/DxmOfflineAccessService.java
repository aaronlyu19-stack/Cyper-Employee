package cn.caijiajia.channelcore.openapi.service.dxm.file;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.OfflineAccessWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ReconFileConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.OfflineAccess;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.enums.OfflineAccessStatusEnum;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmAccessStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRejectCode;
import cn.caijiajia.channelcore.openapi.constant.xykd.AccessStatus;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.consts.StrategyRefused;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.lang.UUID;
import com.google.common.collect.Lists;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 离线撞库文件下载服务
 * @author wuxiaoxing
 * @date 2025/2/21 15:51
 */
@Service
@Slf4j
public class DxmOfflineAccessService {

    @Autowired
    private ReconFileConfigWrapMapper reconFileConfigWrapMapper;

    @Autowired
    private DxmFileUtil dxmFileUtil;

    @Autowired
    private OfflineAccessWrapMapper offlineAccessWrapMapper;

    @Autowired
    private ITradeBatchFileService tradeBatchFileServiceImpl;

    @Autowired
    private TradeBatchFileService tradeBatchFileService;


    private static final String FILE_TYPE = "offlineAccess";
    private static final String FILE_TYPE_RESULT = "offlineAccessResult";

    /**
     * 上传离线撞库结果文件
     *
     * @param batchNo 批次号
     * @param limit 限制数量
     */
    public void uploadOfflineAccessFile(String batchNo,Integer limit){
        List<TradeBatchFile> outputFileList = tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(SystemConstant.DXM_ROUTENAME,
                FILE_TYPE_RESULT, batchNo);
        if (CollectionUtils.isNotEmpty(outputFileList)) {
            log.warn(">>>{} 检测到 {},{} 推送记录已存在,忽略!", SystemConstant.DXM_ROUTENAME, FILE_TYPE, batchNo);
            return;
        }

        List<TradeBatchFile> inputFileList = tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(SystemConstant.DXM_ROUTENAME,
                FILE_TYPE, batchNo);
        if(CollectionUtils.isEmpty(inputFileList)){
            log.warn(">>>{} 检测到 {},{} 下载记录不存在,忽略!", SystemConstant.DXM_ROUTENAME, FILE_TYPE, batchNo);
            return;
        }

        List<OfflineAccess> offlineAccessList = offlineAccessWrapMapper.queryDataByStatus(batchNo, SystemConstant.DXM_ROUTENAME, 1, 0L,OfflineAccessStatusEnum.INIT.name());
        if(CollectionUtils.isNotEmpty(offlineAccessList)){
            log.info("离线撞库还未执行完成！忽略");
            return;
        }

        ReconFileConfig reconFileConfig = reconFileConfigWrapMapper.queryByChannelAndFileType(SystemConstant.DXM_ROUTENAME, FILE_TYPE_RESULT);

        String inputFileName = inputFileList.get(0).getFileName();

        String[] split = StringUtils.remove(inputFileName, ".csv").split("_");
        String outputFileName = String.format(reconFileConfig.getFilePreFix(),split[split.length-2],split[split.length-1]);

        //结果写到本地
        writeFile(batchNo, outputFileName, limit, DxmFileUtil.TMP_PATH + "/" + reconFileConfig.getFileType());

        //加密文件
        dxmFileUtil.encryptFile(reconFileConfig.getFileType(), StringUtils.remove(outputFileName, ".csv"), Lists.newArrayList(outputFileName),".csv");

        reconFileConfig.setFileDirectory(String.format(reconFileConfig.getFileDirectory(),batchNo));
        //上传文件
        dxmFileUtil.uploadFile(DxmFileUtil.TMP_PATH + "/" + reconFileConfig.getFileType(), StringUtils.remove(outputFileName, ".csv"), reconFileConfig,".csv");

        // 修改文件输入处理中的记录为成功
        inputFileList.stream().filter(inputFile -> Objects.equals(inputFile.getProcessStatus(), TradeBatchProcessStatusEnum.P.name()))
                .forEach(inputFile -> tradeBatchFileService.updatebatchFileById(inputFile.getId(), TradeBatchProcessStatusEnum.S.name()));
        //保存文件处理记录
        saveTradeBatchFile(batchNo, TradeBatchFileTransfer.O.name(), outputFileName, FILE_TYPE_RESULT, TradeBatchProcessStatusEnum.S);
    }

    private void writeFile(String batchNo,String fileName,Integer limit,String filePath){
        new File(filePath).mkdirs();
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath+"/"+fileName))) {
            // 定义表头
            String[] header = {"cmid", "prcidPhoneMd5", "checkResult", "expireTime", "reasonCode", "reasonMsg"};
            // 写入表头
            writer.writeNext(header);
            writeResultToFile(batchNo, limit, 0L,writer);
        } catch (IOException e) {
            log.error("DXM 离线撞库结果写文件异常！{}", e.getMessage());
            throw new ServiceException("DXM 离线撞库结果写文件异常！", e);
        }
    }

    private void writeResultToFile(String batchNo, Integer limit, Long startId,CSVWriter writer) {
        List<OfflineAccess> offlineAccessList = offlineAccessWrapMapper.queryDataByStatus(batchNo, SystemConstant.DXM_ROUTENAME, limit, startId, null);
        if(CollectionUtils.isNotEmpty(offlineAccessList)){
            for (OfflineAccess offlineAccess : offlineAccessList) {
                String[] row = new String[6];
                row[0] = offlineAccess.getCuid();
                row[1] = offlineAccess.getMobileMd5()+"-"+offlineAccess.getIdMd5();
                row[2] = OfflineAccessStatusEnum.SUCCESS.name().equals(offlineAccess.getStatus())? DxmAccessStatus.ALLOW.getCode():DxmAccessStatus.REJECT.getCode();
                row[3] = DateUtil.convert2Str(DateUtil.getDateAddN(offlineAccess.getUpdatedAt(),30),DateUtil.STANDARD_DATE_TIME_FORMAT);
                if(OfflineAccessStatusEnum.SUCCESS.name().equals(offlineAccess.getStatus())){
                    row[4] = "0";
                    row[5] = DxmAccessStatus.ALLOW.getMsg();
                }else if(OfflineAccessStatusEnum.REJECT.name().equals(offlineAccess.getStatus())){
                    row[4] = DxmRejectCode.R0017.getCode();
                    if(StringUtils.isBlank(offlineAccess.getMsg())){
                        row[5] = DxmAccessStatus.REJECT.getMsg();
                    }else{
                        StrategyRefused strategyRefused = StrategyRefused.valueFrom(offlineAccess.getMsg());
                        row[5] = Optional.ofNullable(strategyRefused).map(StrategyRefused::getRefusedMsg).orElse(AccessStatus.REJECT.getMsg());
                    }
                }else{
                    row[4] = DxmRejectCode.R0017.getCode();
                    row[5] = AccessStatus.REJECT.getMsg();
                }
                writer.writeNext(row);
            }
            writeResultToFile(batchNo,limit,offlineAccessList.get(offlineAccessList.size()-1).getId(),writer);
        }
    }

    /**
     * 下载离线访问文件
     * <p>
     * 本方法用于从配置的FTP服务器下载离线访问文件，并进行处理
     * 首先检查数据库中是否已存在相同批次的文件记录，如果存在，则忽略当前请求
     * 如果不存在，则从FTP服务器下载文件，读取文件内容并保存到数据库中
     *
     * @param batchNo 批次号，用于标识特定的文件批次
     * @param limit 处理限制，控制每次处理的文件数量
     */
    public void downloadOfflineAccessFile(String batchNo,Integer limit) {

        List<TradeBatchFile> batchList = tradeBatchFileServiceImpl.findAllByChannelAndFileTypeAndBatchNo(SystemConstant.DXM_ROUTENAME,
                FILE_TYPE, batchNo);

        List<TradeBatchFile> inputFileList = batchList.stream().filter(e -> TradeBatchFileTransfer.I.name().equals(e.getFileTransfer())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(inputFileList)) {
            log.warn(">>>{} 检测到 {},{} 已存在,忽略!", SystemConstant.DXM_ROUTENAME, FILE_TYPE, batchNo);
            return;
        }

        ReconFileConfig reconFileConfig = reconFileConfigWrapMapper.queryByChannelAndFileType(SystemConstant.DXM_ROUTENAME, FILE_TYPE);
        FileUtils.deleteQuietly(new File(reconFileConfig.getInnerFileAdress()));

        String tempPath = reconFileConfig.getInnerFileAdress() + "/temp";

        SftpCommons ftpSupport = new SftpCommons();
        try {
            ftpSupport.connectUsePrivateKeyV1(reconFileConfig.getUrl(), reconFileConfig.getPort(), reconFileConfig.getUserName(),
                    reconFileConfig.getUserPws());

            String filePath = String.format(reconFileConfig.getFileDirectory(), batchNo);
            if (!ftpSupport.isExist(filePath)) {
                log.info("DXM 文件目录不存在，忽略执行，filePath:{}", filePath);
                return;
            }

            new File(tempPath).mkdirs();
            ftpSupport.downloadFolder(filePath, tempPath);
            log.info("DXM 下载离线撞库文件成功！");
        } catch (Exception e) {
            log.error("DXM 下载离线撞库文件异常！", e);
            throw new ServiceException("DXM 下载离线撞库文件异常", e);
        } finally {
            ftpSupport.disconnect();
        }

        //读取文件并保存数据
        String fileName = readAndSave(batchNo, tempPath, reconFileConfig, limit);

        if(StringUtils.isNotBlank(fileName)){
            //保存文件处理记录
            saveTradeBatchFile(batchNo, TradeBatchFileTransfer.I.name(), fileName, FILE_TYPE, TradeBatchProcessStatusEnum.P);
        }
    }


    private void saveTradeBatchFile(String batchNo, String fileTransfer, String fileName, String fileType, TradeBatchProcessStatusEnum processStatus) {
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(fileType);
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(SystemConstant.DXM_ROUTENAME);
        batchFile.setCreatedAt(new Date());
        batchFile.setUpdatedAt(batchFile.getCreatedAt());
        batchFile.setFileName(fileName);
        batchFile.setFileType(fileType);
        batchFile.setFileUuid(UUID.randomUUID().toString());
        batchFile.setProcessStatus(processStatus.name());
        batchFile.setFileTransfer(fileTransfer);//文件是 [输出|输入]
        batchFile.setSuperiorNo(batchFile.getFileUuid());
        tradeBatchFileService.insert(batchFile);
    }

    private String readAndSave(String batchNo,String tempPath,ReconFileConfig reconFileConfig,Integer limit) {
        File file = new File(tempPath);
        try {
            File[] files = file.listFiles();
            if(null == files || files.length == 0){
                log.warn("未下载到文件! {} {} {}", SystemConstant.DXM_ROUTENAME, FILE_TYPE, batchNo);
                return null;
            }
            //解密文件
            if (file.exists() && files.length > 1) {
                for (File listFile : files) {
                    if (listFile.getName().endsWith("csv")) {
                        dxmFileUtil.decryptFile(tempPath, reconFileConfig.getInnerFileAdress(), listFile.getName());

                        try (CSVReader reader = new CSVReader(new FileReader(reconFileConfig.getInnerFileAdress()+"/"+listFile.getName()))) {
                            // 跳过第一行（表头）
                            reader.skip(1);

                            List<OfflineAccess> offlineAccessList = Lists.newArrayList();
                            // 逐行读取剩余行
                            String[] nextLine;
                            while ((nextLine = reader.readNext()) != null) {
                                // 使用逗号分割每一行
                                String[] split = nextLine[1].split("-");

                                OfflineAccess offlineAccess = new OfflineAccess();
                                offlineAccess.setChannel(SystemConstant.DXM_ROUTENAME);
                                offlineAccess.setBatchNo(batchNo);
                                offlineAccess.setCuid(nextLine[0]);
                                offlineAccess.setIdMd5(split[1]);
                                offlineAccess.setMobileMd5(split[0]);
                                offlineAccess.setStatus(OfflineAccessStatusEnum.INIT.name());
                                offlineAccessList.add(offlineAccess);

                                if(offlineAccessList.size()>=limit){
                                    offlineAccessWrapMapper.batchInsert(offlineAccessList);
                                    offlineAccessList.clear();
                                }
                            }

                            if(CollectionUtils.isNotEmpty(offlineAccessList)){
                                offlineAccessWrapMapper.batchInsert(offlineAccessList);
                            }

                        } catch (Exception e) {
                            log.error("文件读取失败！", e);
                            throw new ServiceException("文件读取失败！", e);
                        }
                        return listFile.getName();
                    }
                }
            }
        } finally {
            FileUtils.deleteQuietly(new File(reconFileConfig.getInnerFileAdress()));
        }
        return null;
    }

}
