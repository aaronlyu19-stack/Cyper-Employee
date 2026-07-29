package cn.caijiajia.fundcore.service.pipeline.proofapply.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.proofapply.interfac.IProofDownServer;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * @author liuhai
 * @Date : 2023/11/28
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.JSBANK, supportBanks = {BankEnum.AIBANK, BankEnum.ZSBANK, BankEnum.HYCFC, BankEnum.HRBANK,
        BankEnum.JSCFC, BankEnum.MEIZHOUBANK, BankEnum.MZXWDBANK, BankEnum.XIAOMIXJ, BankEnum.KUNLUNBANK, BankEnum.FBHYBANK,BankEnum.HBCFC,BankEnum.HECFC})
public class JsbankProofDownService implements IProofDownServer {
    private final String INTERFACE_ID = "d.%s.voucher.transfer";

    private final String VOUCHER_PATH = "VOUCHER_";

    private final String SLASH = "/";

    private final String PDF = ".pdf";

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Autowired
    ProofApplyCertService proofApplyCertService;

    @Autowired
    private S3Service s3Service;


    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private Configs configs;


    @Override
    public FileGwTransferResp downLoadProof(CertApplyGwTransBo bo) {
        if (isInterFacePath2oss(bo)) {
            String interfaceId = String.format(INTERFACE_ID, bo.getBank().toLowerCase());
            //根据bo信息调文件网关进行下载
            FileGwTransferReq compensatoryReq = new FileGwTransferReq();
            Map<String, Object> compensatoryMap = new HashMap();
            compensatoryReq.setBizSerial(UuidUtils.getUuid());
            compensatoryMap.put("lendApplyNo", bo.getCertApplyResult().getTransSerial());
            compensatoryMap.put("loanReceiptNo", bo.getCertApplyResult().getLoanReceiptNo());
            compensatoryMap.put("voucherType", bo.getStatusType().name());
            compensatoryMap.put("voucherApplyDay", bo.getCertDate());
            compensatoryMap.put("orderNo", bo.getOrderNo());
            compensatoryReq.setExtField(compensatoryMap);
            compensatoryReq.setInterfaceId(interfaceId);
            compensatoryReq.setSrcPath(bo.getCertApplyResult().getPath());
            FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(compensatoryReq);
            return fileGwTransferResp;
        } else if (BankEnum.JSCFC.name().equals(bo.getBank()) || BankEnum.KUNLUNBANK.name().equals(bo.getBank())) {
            //晋商消金放款和结清资方返回文件流,进行下载处理
            byte[] decodedBytes = Base64.getDecoder().decode(bo.getCertApplyResult().getBase64Stream());
            String path = VOUCHER_PATH + bo.getBank() + SLASH + bo.getStatusType().name() + SLASH + bo.getOrderNo() + "_" + bo.getStatusType().name() + PDF;
//            boolean uploadFlag = s3FileTransferService.uploadStrings(path, null, new String(decodedBytes));
//            InputStream fileIs = new ByteArrayInputStream(decodedBytes);
            try (InputStream fileIs = new ByteArrayInputStream(decodedBytes)) {
                boolean uploadFlag = s3Service.uploadFile(bucketName, path, fileIs, null);
                if (!uploadFlag) {
                    log.info(bo.getOrderNo() + "订单的凭证下载失败!");
                    return null;
                } else {
                    FileGwTransferResp fileGwTransferResp = new FileGwTransferResp();
                    fileGwTransferResp.setCode("2000");
                    fileGwTransferResp.setDstPath(path);
                    return fileGwTransferResp;
                }
            } catch (IOException e) {
                log.warn("文件上传过程中发生错误: ", e);
                return null;
            }
        }
        return null;
    }

    /**
     * 判断是否将接口路径上传到OSS
     *
     * @param bo 证书申请网关传输对象
     * @return 如果根据配置和状态类型确定接口路径应该上传到OSS，则返回true；否则返回false
     */
    private boolean isInterFacePath2oss(CertApplyGwTransBo bo) {
        // 根据资方获取数据配置
        CertExternalData certExternalData = configs.getCertExternalDataMap().get(bo.getBank());
        // 检查是否存在该资方的配置且配置了使用的接口路径
        if (certExternalData != null && CollectionUtils.isNotEmpty(certExternalData.getUseInterfacePath())) {
            // 检查当前状态类型是否在配置的接口路径中
            return certExternalData.getUseInterfacePath().contains(bo.getStatusType().name());
        }
        // 如果没有配置或者配置为空，则根据SFTP模式决定是否上传到OSS
        return BooleanUtils.isTrue(bo.getSftpModel());
    }
}
