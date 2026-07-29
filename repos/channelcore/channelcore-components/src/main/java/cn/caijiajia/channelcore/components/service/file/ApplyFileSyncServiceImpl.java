package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.components.integration.tradeengine.TradeEngineProxy;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.components.service.credit.CreditIntegrationService;
import cn.caijiajia.channelcore.constants.enums.FileHandleStatus;
import cn.caijiajia.channelcore.constants.enums.SceneEnum;
import cn.caijiajia.channelcore.repository.settlerule.FileSyncRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


/**
 * @author xiayu
 */
@Service
@Slf4j
public class ApplyFileSyncServiceImpl implements IFileSyncService {
    @Autowired
    private FileSyncRepo fileSyncRepo;

    @Autowired
    private FileIntegrationService fileIntegrationService;

    @Resource
    private ConfigIntegrationService configIntegrationService;

    @Autowired
    private TradeEngineProxy tradeEngineProxy;


    @Autowired
    private CreditDbService creditDbService;

    @Autowired
    private CreditIntegrationService creditIntegrationService;

    @Override
    public void execute(FileSyncBO fileSyncBO) {
        // 设置为processing
        fileSyncRepo.updateBySerial(fileSyncBO.getId(), fileSyncBO.getBizSerialNo(), fileSyncBO.getChannel(), FileHandleStatus.INIT.name(), FileHandleStatus.PROCESSING.name());
        try {
            ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(fileSyncBO.getChannel());
            creditIntegrationService.enhanceFileSyncBO(fileSyncBO);
            // 下载文件并转存到oss
            fileIntegrationService.sftpToOss(fileSyncBO.getChannel(), fileSyncBO.getUid(), fileSyncBO.getOpenId(), fileSyncBO.getBizSerialNo(), fileSyncBO.getFileInfoList(), channelConfigBo);
            // 同步文件
            tradeEngineProxy.chanelFileAsync(fileSyncBO);
            fileSyncRepo.updateBySerial(fileSyncBO.getId(), fileSyncBO.getBizSerialNo(), fileSyncBO.getChannel(), FileHandleStatus.PROCESSING.name(), FileHandleStatus.SUCCESS.name());
            if (SceneEnum.CREDIT_SCENE.contains(fileSyncBO.getScene())) {
                creditDbService.updateFileStatus(fileSyncBO.getBizSerialNo(), fileSyncBO.getChannel(), FileHandleStatus.SUCCESS);
            }
        } catch (Exception e) {
            log.info("处理失败, fileSyncRequest{}", fileSyncBO.getBizSerialNo(), e);
            // 设置为init 执行次数加1
            fileSyncRepo.updateStatusAndRetryCount(fileSyncBO.getId(), fileSyncBO.getBizSerialNo(), fileSyncBO.getChannel(), FileHandleStatus.PROCESSING.name(), FileHandleStatus.INIT.name());

        }
    }
}
