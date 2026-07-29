package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.common.ResponseEnum;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractRechargeBO;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.components.integration.contract.ContractProxy;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.credit.CreditIntegrationService;
import cn.caijiajia.channelcore.constants.enums.FileHandleStatus;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.settlerule.FileSyncRepo;
import cn.caijiajia.channelcore.utils.Checker;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * 凭证文件同步服务实现
 * 处理结清证明、放款凭证、代偿凭证文件，同步到协议系统
 *
 * @author xiayu
 * @date 2025-11-12
 */
@Service
@Slf4j
public class CertFileSyncServiceImpl implements IFileSyncService {
    @Autowired
    private FileSyncRepo fileSyncRepo;

    @Autowired
    private FileIntegrationService fileIntegrationService;

    @Resource
    private ConfigIntegrationService configIntegrationService;

    @Autowired
    private CreditIntegrationService creditIntegrationService;

    @Autowired
    private ContractProxy contractProxy;

    @Override
    public void execute(FileSyncBO fileSyncBO) {
        updateStatus(fileSyncBO, FileHandleStatus.INIT, FileHandleStatus.PROCESSING);

        try {
            processFileSync(fileSyncBO);
            updateStatus(fileSyncBO, FileHandleStatus.PROCESSING, FileHandleStatus.SUCCESS);
        } catch (Exception e) {
            log.error("凭证文件同步失败, channel={}, bizSerialNo={}",
                fileSyncBO.getChannel(), fileSyncBO.getBizSerialNo(), e);
            retryOnFailure(fileSyncBO);
        }
    }

    /**
     * 处理文件同步核心逻辑
     *
     * @param fileSyncBO 文件同步业务对象
     */
    private void processFileSync(FileSyncBO fileSyncBO) {
        // 1. 获取渠道配置并增强 BO
        ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(fileSyncBO.getChannel());
        creditIntegrationService.enhanceFileSyncBO(fileSyncBO);

        // 2. 下载并转存文件到 OSS
        fileIntegrationService.sftpToOss(
            fileSyncBO.getChannel(),
            fileSyncBO.getUid(),
            fileSyncBO.getOpenId(),
            fileSyncBO.getBizSerialNo(),
            fileSyncBO.getFileInfoList(),
            channelConfigBo
        );

        // 3. 同步到协议系统
        List<ContractRechargeBO> rechargeList = buildContractRechargeList(fileSyncBO);
        List<ContractRechargeBO> results = contractProxy.contractRecharge(rechargeList);

        // 4. 检查结果
        validateSyncResults(results, fileSyncBO.getBizSerialNo());
    }

    /**
     * 构建协议回灌请求列表
     *
     * @param fileSyncBO 文件同步业务对象
     * @return 协议回灌请求列表
     */
    private List<ContractRechargeBO> buildContractRechargeList(FileSyncBO fileSyncBO) {
        return fileSyncBO.getFileInfoList().stream()
            .map(fileInfoBo -> buildContractRechargeBO(fileSyncBO, fileInfoBo))
            .collect(Collectors.toList());
    }

    /**
     * 构建单个协议回灌 BO
     *
     * @param fileSyncBO 文件同步业务对象
     * @param fileInfoBo 文件信息对象
     * @return 协议回灌业务对象
     */
    private ContractRechargeBO buildContractRechargeBO(FileSyncBO fileSyncBO, FileInfoBo fileInfoBo) {
        ContractRechargeBO contractRechargeBO = new ContractRechargeBO();
        contractRechargeBO.setBizSerial(fileSyncBO.getBizSerialNo());
        contractRechargeBO.setBucketName(fileInfoBo.getFileInfo().getBucketName());
        contractRechargeBO.setFilePath(
            String.join("/", fileInfoBo.getFileInfo().getFilePath(), fileInfoBo.getFileInfo().getFileName())
        );
        contractRechargeBO.setUid(fileSyncBO.getUid());
        contractRechargeBO.setTemplateCode(fileInfoBo.getContractInfo().getTemplateCode());
        return contractRechargeBO;
    }

    /**
     * 验证同步结果
     *
     * @param results 协议回灌结果列表
     * @param bizSerialNo 业务流水号
     */
    private void validateSyncResults(List<ContractRechargeBO> results, String bizSerialNo) {
        if (CollectionUtils.isEmpty(results)) {
            log.warn("协议回灌返回结果为空, bizSerialNo={}", bizSerialNo);
            Checker.throwSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "协议回灌返回结果为空");
        }

        Optional<ContractRechargeBO> failedResult = results.stream()
            .filter(res -> !ResponseEnum.SUCCESS.equals(res.getCode()))
            .findAny();

        if (failedResult.isPresent()) {
            log.error("协议回灌部分失败, bizSerialNo={}, failedResult={}",
                bizSerialNo, failedResult.get());
            Checker.throwSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR,
                "协议回灌失败: " + failedResult.get().getMsg());
        }
    }

    /**
     * 更新文件同步状态
     *
     * @param fileSyncBO 文件同步业务对象
     * @param from 原状态
     * @param to 目标状态
     */
    private void updateStatus(FileSyncBO fileSyncBO, FileHandleStatus from, FileHandleStatus to) {
        fileSyncRepo.updateBySerial(
            fileSyncBO.getId(),
            fileSyncBO.getBizSerialNo(),
            fileSyncBO.getChannel(),
            from.name(),
            to.name()
        );
    }

    /**
     * 失败重试
     *
     * @param fileSyncBO 文件同步业务对象
     */
    private void retryOnFailure(FileSyncBO fileSyncBO) {
        fileSyncRepo.updateStatusAndRetryCount(
            fileSyncBO.getId(),
            fileSyncBO.getBizSerialNo(),
            fileSyncBO.getChannel(),
            FileHandleStatus.PROCESSING.name(),
            FileHandleStatus.INIT.name()
        );
    }
}
