package cn.caijiajia.fundcore.service.certdeal;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.job.compensationCert.certdeal
 * @BelongsProject: fundcore
 * @Description：对该类的描述（该类的功能）
 * @date 3/22/23 8:58 PM
 * @Version 1.0
 */
@Service
public class CommonCertDealImpl implements CertDealService {

    @Autowired
    private CertDealBaseService certDealBaseService;

    @Autowired
    private Configs configs;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private S3Service s3Service;


    @Override
    public void transferFile(CertExternalData certExternalData) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(certExternalData.getBank());
            certDealBaseService.certFileTransfer(certExternalData);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 文件转存 s3->s3
     *
     * @param source
     * @param target
     */
    public void transferFile(String uid, String type, CertExternalData certExternalData, String orderNo, String source, String target, String loanReceiptNo) {
        // 文件转存
        s3Service.copyObject(bucketName, source, bucketName, target);

        // 数据落表
        certDealBaseService.saveCertDataInfo(CertDataInfoBo.builder()
                .uid(uid)
                .bankFileDate(DateUtils.convertDate(certExternalData.getTargetDay(), DateStyle.YYYYMMDD.getValue()))
                .certType(type)
                .bankCode(certExternalData.getBank())
                .bankName(BankEnum.valueOf(certExternalData.getBank()).getBankName())
                .orderNo(orderNo)
                .sourceOssIndex(source)
                .targetOssIndex(target)
                .bucketName(bucketName)
                .loanReceiptNo(loanReceiptNo)
                .build(), StringUtils.EMPTY);
    }


    @Override
    public List<String> supportBanks() {
        return configs.getCertHandlerBanksBo().getCommonHandler();
    }
}
