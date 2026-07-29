package cn.caijiajia.fundcore.service.pipeline.v2.file.ccicbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.ccicbank.CcicbankSettleAndTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.htbank.HtbankbankPromoteAndTransferService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.UUID;


@Slf4j
@Service
public class CcicbankSettleFileProcess extends AutoNameProcess<FileTransferBo> {
    @Autowired
    private CcicbankSettleAndTransferService ccicbankSettleAndTransferService;
    @Autowired
    private HtbankbankPromoteAndTransferService htbankbankPromoteAndTransferService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    protected SequenceUtil sequenceUtil;

    private static final String S3_FILE_PATH = "Reconciliation_CcicBank/%s/settle";
    private static final String S3_HTBANK_FILE_PATH = "Reconciliation_Htbank/%s/promote";

    private static final String U_REPAY_FILE = "d.%s.reconcil.settle";

    private static final String U_HTBANK_REPAY_FILE = "d.%s.reconcil.promote";


    /**
     * 文件内容解析
     *
     * @param context
     * @param fileGenBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo fileGenBo) {
        try {
            switch (fileGenBo.getFileGenType()) {
                case PROMOTELIMIT:
                    fileGenBo.setFirst(createPromoteFile(fileGenBo));
                    break;
                case SETTLE:
                    fileGenBo.setFirst(createTransFile(fileGenBo));
                    break;
                default:
                    log.info("不支持当前类型");
                    break;
            }
        } catch (Exception e) {
            context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.YES);
            log.warn("文件写入失败", e);
            return createPausedProcessResult("文件写入失败");
        }
        context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.NO);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    public FileTransferNode createTransFile(FileTransferBo fileGenBo) {
        FileTransferNode finalNode = null;
        FileTransferNode transferNode = null;
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        FileGenTypeEnum fileGenType = fileGenBo.getFileGenType();
        String str = ccicbankSettleAndTransferService.getGenInfos(fileGenBo.getExecDate());
        //产品码_渠道码_PayDetail_yyyymmdd.txt
        String name = new StringBuilder().
                append("7017_").append("HUANBEI_").append("SettlementCert_").append(DateUtils.dateToString(fileGenBo.getExecDate(), DateStyle.YYYYMMDD)).append(".txt").toString();
        // 上传文件流
        if (!s3FileTransferService.uploadStrings(new StringBuilder().append(String.format(S3_FILE_PATH, DateUtils.dateToString(fileGenBo.getExecDate(), DateStyle.YYYYMMDD))).append("/").append(name).toString(),
                "txt", str.trim())) {
            log.warn("{}上传S3失败", fileGenType);
        }
        Map<String, Object> ext = Maps.newHashMap();
        ext.put("fileName", name);
        FileTransferNode tmpNode = FileTransferNode.builder()
                .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                .interfaceId(String.format(U_REPAY_FILE, bank.toLowerCase()))
                .fileName(new StringBuilder().append(String.format(S3_FILE_PATH, DateUtils.dateToString(fileGenBo.getExecDate(), DateStyle.YYYYMMDD))).append("/").append(name).toString())
                .ext(ext)
                .build();
        if (transferNode == null) {
            finalNode = tmpNode;
        } else {
            transferNode.setNext(tmpNode);
        }
        transferNode = tmpNode;
        if (transferNode == null) {
            log.warn("当前无信息上传");
        }
        return finalNode;
    }

    public FileTransferNode createPromoteFile(FileTransferBo fileGenBo) {
        FileTransferNode finalNode = null;
        FileTransferNode transferNode = null;
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        FileGenTypeEnum fileGenType = fileGenBo.getFileGenType();
        String str = htbankbankPromoteAndTransferService.getGenInfos(fileGenBo.getExt());
        //产品码_渠道码_PayDetail_yyyymmdd.txt
        String name = "promote.txt";
        // 上传文件流
        if (!s3FileTransferService.uploadStrings(new StringBuilder().append(String.format(S3_HTBANK_FILE_PATH, DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD))).append("/").append(name).toString(),
                "txt", str.trim())) {
            log.warn("{}上传S3失败", fileGenType);
        }
        Map<String, Object> ext = Maps.newHashMap();
        ext.put("fileName", name);
        FileTransferNode tmpNode = FileTransferNode.builder()
                .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                .interfaceId(String.format(U_HTBANK_REPAY_FILE, bank.toLowerCase()))
                .fileName(new StringBuilder().append(String.format(S3_HTBANK_FILE_PATH, DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD))).append("/").append(name).toString())
                .ext(ext)
                .build();
//        if (transferNode == null) {
//            finalNode = tmpNode;
//        } else {
//            transferNode.setNext(tmpNode);
//        }
        finalNode = tmpNode;
        transferNode = tmpNode;
        if (transferNode == null) {
            log.warn("当前无信息上传");
        }
        return finalNode;
    }
}
