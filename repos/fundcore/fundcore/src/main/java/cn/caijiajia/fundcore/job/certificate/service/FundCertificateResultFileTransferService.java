package cn.caijiajia.fundcore.job.certificate.service;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.certdeal.data.CertDataInfoService;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.concurrent.*;

@Slf4j
@Service
public class FundCertificateResultFileTransferService {

    private static final BlockingDeque<Runnable> BLOCKING_DEQUE = new LinkedBlockingDeque<>();

    private static final Executor EXECUTOR = new ThreadPoolExecutor(10, 10, 1, TimeUnit.MINUTES, BLOCKING_DEQUE, new ThreadFactoryBuilder().setNameFormat("cert-file-%d").build());

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Resource
    private S3Service s3Service;

    @Resource
    private CertDataInfoService certDataInfoService;

    /**
     * 根据银行编码,日期范围转移文件,异步处理
     * @author bazhandao
     * @date 2023-06-07
     * @param bank
     * @param startDate
     * @param endDate
     */
    public void doTransfer(String bank, String startDate, String endDate) {
        if (BLOCKING_DEQUE.size() > 20000) {
            log.warn("队列中未处理完的转存记录超过20000条,请稍后再试!bank={},startDate={},endDate={}", bank, startDate, endDate);
            return;
        }
        List<CertDataInfo> list = certDataInfoService.findUnTransferedByBankAndBankFileDate(bank, startDate, endDate, 10000);
        for (CertDataInfo info : list) {
            EXECUTOR.execute(() -> {
                try {
                    DbKeyThreadlocalStore.setBankThreadLocal(info.getBankCode());
                    String path = info.getSourceOssIndex();
                    String newFile;
                    if ("LOAN".equals(info.getCertType())) {
                        newFile = info.getBankCode() + "/" + info.getCertType().toLowerCase() + "/" + info.getOrderNo() + "_fkzm.pdf";
                    } else if ("SETTLE".equals(info.getCertType())) {
                        newFile = info.getBankCode() + "/" + info.getCertType().toLowerCase() + "/" + info.getOrderNo() + "_jqzm.pdf";
                    } else if ("COMPENSATION".equals(info.getCertType())) {
                        newFile = info.getBankCode() + "/" + info.getCertType().toLowerCase() + "/" + info.getOrderNo() + "_dczm.pdf";
                    } else {
                        newFile = info.getBankCode() + "/" + info.getCertType().toLowerCase() + "/" + info.getOrderNo() + ".pdf";
                    }
                    log.info("S3凭证证明文件转存:bucket={}, path={}, newPath={}", bucketName, path, newFile);
                    if (s3Service.doesObjectExist(bucketName, path) && !s3Service.doesObjectExist(bucketName, newFile)) {
                        s3Service.copyObject(bucketName, path, bucketName, newFile);
                    }
                    CertDataInfo tmp = new CertDataInfo();
                    tmp.setId(info.getId());
                    tmp.setTargetOssIndex(newFile);
                    tmp.setUpdatedAt(new Date());
                    certDataInfoService.update(tmp);
                } catch (Exception e) {
                    log.error("转存S3文件出错,backet={},certDataId={}, path={}", bucketName, info.getId(), info.getSourceOssIndex(), e);
                } finally {
                    DbKeyThreadlocalStore.clearBankThreadLocal();
                }
            });
        }

    }

}
