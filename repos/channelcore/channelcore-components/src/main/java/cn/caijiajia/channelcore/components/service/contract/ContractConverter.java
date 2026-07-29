package cn.caijiajia.channelcore.components.service.contract;


import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcore.components.domain.contract.ContractRechargeBO;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendSyncAuditResultBO;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.esign.common.bo.CreateSnapshotBySceneResp;
import cn.caijiajia.esign.common.req.ContractRechargeReq;
import cn.caijiajia.tradengine.apply.common.bo.ContractInfoBo;
import cn.caijiajia.tradengine.apply.common.bo.OssStoreInfoBo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xiayu
 */
@Service
public class ContractConverter {
    public static final String CQXD_PROTOCOL = "fzxd";

    /**
     * 转换合同信息
     * @param fileInfoBoList fileInfoBoList
     * @return List<ContractInfoBo>
     */
    public List<ContractInfoBo> convertContractInfoList(List<FileInfoBo> fileInfoBoList) {
        if (CollectionUtils.isEmpty(fileInfoBoList)) {
            return Collections.emptyList();
        }
        return fileInfoBoList.stream().map(this::convertContractInfo).filter(Objects::nonNull).collect(Collectors.toList());
    }


    /**
     * 外部模板编码转换
     * @param templateCode 外部协议编码
     * @return 内部协议编码
     */
    public String convertToInnerTemplateCode(String templateCode) {
        return templateCode;
    }


    private ContractInfoBo convertContractInfo(FileInfoBo fileInfoBo) {
        if (fileInfoBo == null || fileInfoBo.getContractInfo() == null) {
            return null;
        }
        ContractInfoBO contractInfoBO = fileInfoBo.getContractInfo();
        String innerTemplateCode = convertToInnerTemplateCode(contractInfoBO.getTemplateCode());
        FileInfo fileInfo = fileInfoBo.getFileInfo();
        OssStoreInfoBo ossStoreInfoBo = new OssStoreInfoBo();
        ossStoreInfoBo.setBucketName(fileInfo.getBucketName());
        ossStoreInfoBo.setFileName(fileInfo.getFileName());
        ossStoreInfoBo.setFilePath(fileInfo.getFilePath());

        return ContractInfoBo.builder()
                .templateCode(innerTemplateCode)
                .authDate(contractInfoBO.getAuthDate())
                .signDate(contractInfoBO.getSignDate())
                .fileInfo(ossStoreInfoBo)
                .build();
    }


    public ContractRechargeReq buildApplyReq(LendApplyInfoBo lendApplyInfoBo) {
        return buildRechargeReq(lendApplyInfoBo);
    }

    /**
     * 构建协议回灌请求对象
     * 该方法用于根据给定的用户ID、业务序列号、协议信息列表和场景码来构建一个协议回灌请求对象
     * 主要用于整合相关合同信息，以便进行后续的充值处理
     *
     * @param lendApplyInfoBo             借款信息
     * @return ContractRechargeReq 返回一个填充好的协议回灌请求对象
     */
    private ContractRechargeReq buildRechargeReq(LendApplyInfoBo lendApplyInfoBo) {
        ContractRechargeReq contractRechargeReq = new ContractRechargeReq();
        contractRechargeReq.setBizSerial(lendApplyInfoBo.getOrderNo());
        contractRechargeReq.setReqSerial(UUID.randomUUID().toString());
        contractRechargeReq.setScenePeriod(lendApplyInfoBo.getScenePeriod());
        contractRechargeReq.setUid(lendApplyInfoBo.getUid());
        contractRechargeReq.setSceneType(lendApplyInfoBo.getSceneCode());
        contractRechargeReq.setProtocolBody(CQXD_PROTOCOL);
        contractRechargeReq.setBucketName(lendApplyInfoBo.getFileInfoBoList().get(0).getFileInfo().getBucketName());
        contractRechargeReq.setIsSyncRecharge(true);
        String creditType = Optional.ofNullable(lendApplyInfoBo.getLendSyncAuditResultBO()).map(LendSyncAuditResultBO::getCreditType).orElse(null);
        contractRechargeReq.setCreditType(creditType);
        // UserLendInfoBO userLendInfo = lendApplyInfoBo.getUserLendInfo();
        // ContractRechargeReq.BankInfo bankInfo = ContractRechargeReq.BankInfo.builder().bank(userLendInfo.getAssetBank()).assetIdList(Lists.newArrayList(userLendInfo.getAssetId())).build();
        // contractRechargeReq.setBankInfo(bankInfo);
        List<ContractRechargeReq.ContractInfo> contractInfoList = lendApplyInfoBo.getFileInfoBoList().stream().map(this::buildContractInfo).collect(Collectors.toList());
        contractRechargeReq.setContractInfoList(contractInfoList);
        contractRechargeReq.setProductCd(lendApplyInfoBo.getUserLendInfo().getProductCd());

        return contractRechargeReq;

    }

    /**
     * 根据协议信息对象(ContractInfoBo)构建协议充值请求的协议信息对象(ContractRechargeReq.ContractInfo)
     *
     * @param fileInfoBo 含有协议基本信息及文件信息的对象
     * @return 构建后的协议充值请求的协议信息对象
     */
    private ContractRechargeReq.ContractInfo buildContractInfo(FileInfoBo fileInfoBo) {
        ContractRechargeReq.ContractInfo contractInfo = new ContractRechargeReq.ContractInfo();
        ContractInfoBO contractInfoBO = fileInfoBo.getContractInfo();
        contractInfo.setAuthDate(contractInfoBO.getAuthDate());
        contractInfo.setSignDate(contractInfoBO.getSignDate());
        contractInfo.setTemplateCode(contractInfoBO.getTemplateCode());
        contractInfo.setFilePath(fileInfoBo.getFileInfo().getFilePath()
                .concat(Constants.BIAS)
                .concat(fileInfoBo.getFileInfo().getFileName()));
        return contractInfo;
    }

    public List<cn.caijiajia.esign.common.bo.ContractRechargeReq> convertContractRecharge(List<ContractRechargeBO> contractRechargeBOList) {
        if ( contractRechargeBOList == null ) {
            return null;
        }

        List<cn.caijiajia.esign.common.bo.ContractRechargeReq> list = new ArrayList<cn.caijiajia.esign.common.bo.ContractRechargeReq>( contractRechargeBOList.size() );
        for ( ContractRechargeBO contractRechargeBO : contractRechargeBOList ) {
            list.add( contractRechargeBOToContractRechargeReq( contractRechargeBO ) );
        }

        return list;
    }

    private cn.caijiajia.esign.common.bo.ContractRechargeReq contractRechargeBOToContractRechargeReq(ContractRechargeBO contractRechargeBO) {
        if ( contractRechargeBO == null ) {
            return null;
        }

        cn.caijiajia.esign.common.bo.ContractRechargeReq contractRechargeReq = new cn.caijiajia.esign.common.bo.ContractRechargeReq();

        contractRechargeReq.setBizSerial( contractRechargeBO.getBizSerial() );
        contractRechargeReq.setBucketName( contractRechargeBO.getBucketName() );
        contractRechargeReq.setUid( contractRechargeBO.getUid() );
        contractRechargeReq.setTemplateCode( contractRechargeBO.getTemplateCode() );
        contractRechargeReq.setFilePath( contractRechargeBO.getFilePath() );

        return contractRechargeReq;
    }

    public List<ContractRechargeBO> convertContractRechargeResp(List<CreateSnapshotBySceneResp.ContractInfo> contractRechargeRespList) {
        if ( contractRechargeRespList == null ) {
            return null;
        }

        List<ContractRechargeBO> list = new ArrayList<ContractRechargeBO>( contractRechargeRespList.size() );
        for ( CreateSnapshotBySceneResp.ContractInfo contractInfo : contractRechargeRespList ) {
            list.add( contractInfoToContractRechargeBO( contractInfo ) );
        }

        return list;
    }

    private ContractRechargeBO contractInfoToContractRechargeBO(CreateSnapshotBySceneResp.ContractInfo contractInfo) {
        if ( contractInfo == null ) {
            return null;
        }

        ContractRechargeBO contractRechargeBO = new ContractRechargeBO();

        contractRechargeBO.setBizSerial( contractInfo.getBizSerial() );
        contractRechargeBO.setContractPath( contractInfo.getContractPath() );
        contractRechargeBO.setTemplateCode( contractInfo.getTemplateCode() );
        contractRechargeBO.setContractStatus( contractInfo.getContractStatus() );
        contractRechargeBO.setSecondSign( contractInfo.getSecondSign() );

        return contractRechargeBO;
    }

}
