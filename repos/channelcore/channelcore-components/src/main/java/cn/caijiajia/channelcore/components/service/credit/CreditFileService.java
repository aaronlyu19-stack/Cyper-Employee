package cn.caijiajia.channelcore.components.service.credit;


import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.user.UserApplyInfoBO;
import cn.caijiajia.channelcore.components.domain.user.UserFaceInfoBO;
import cn.caijiajia.channelcore.components.domain.user.UserIdentificationInfoBO;
import cn.caijiajia.channelcore.components.service.file.FileIntegrationService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 授信通用服务
 * @Date:Create: in 2024/8/26 09:54
 */
@Service
public class CreditFileService {


    @Autowired
    private FileIntegrationService fileIntegrationService;


    public List<FileInfoBo> getFileList(String channel, UserApplyInfoBO applyInfo) {
        ArrayList<FileInfoBo> fileInfoBoList = Lists.newArrayList();
        // 活体信息
        List<UserFaceInfoBO> userFaceInfoBOS = applyInfo.getFaceInfoList();
        List<FileInfoBo> faceInfoList = fileIntegrationService.getFaceInfoList(channel, userFaceInfoBOS);
        // 身份证
        UserIdentificationInfoBO identificationInfo = applyInfo.getIdentificationInfo();
        List<FileInfoBo> identificationInfoList = fileIntegrationService.getIdentificationInfoList(channel, identificationInfo);
        // 协议
        List<ContractInfoBO> contractSnapshotsBos = applyInfo.getContractSnapshots();
        List<FileInfoBo> contractInfoList = fileIntegrationService.getContractInfoList(channel, contractSnapshotsBos);
        fileInfoBoList.addAll(faceInfoList);
        fileInfoBoList.addAll(identificationInfoList);
        fileInfoBoList.addAll(contractInfoList);
        return fileInfoBoList;
    }

    public void enhanceFileList(CreditSupplementInfoBo creditSupplementInfoBo, ChannelConfigBo channelConfigBo) {
        List<FileInfoBo> fileList = getFileList(creditSupplementInfoBo.getChannel(), creditSupplementInfoBo.getSupplementInfo());
        // 文件处理
        fileIntegrationService.sftpToOss(creditSupplementInfoBo.getChannel(), creditSupplementInfoBo.getUid(),creditSupplementInfoBo.getOpenId(), creditSupplementInfoBo.getBizSerial(), fileList, channelConfigBo);
        creditSupplementInfoBo.setFileInfoBoList(fileList);
    }

}
