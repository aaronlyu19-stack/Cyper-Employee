package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.bo.reconciliation.XwyhPostLoanStatusBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.List;

/**
 * Created by zhanghao on 2019/8/28.
 */
@Slf4j
@Service
public class XwyhCommonHandleFileService extends AbstractLimitQueryService {
    private static final String TMP_DIR = "/tmp/bankgateway/xwyh/";

    public static final String SUFFIX = ".dat";

    public static final String OK_SUFFIX = ".ok";

    public static final String S3_DIR = "xwyh/";

    public static final String STR = new String(new byte[]{0x01});

    @Autowired
    protected S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    protected String bankgatewayBucket;

    @Autowired
    protected Configs configs;

    private File file = null;

    // 创建文件
    public void createFile(String dateStr, String fileStr, String suffix) throws IOException {
        String filePath = TMP_DIR + dateStr + File.separator + fileStr + dateStr + suffix;
        file = new File(filePath);
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            if (!file.createNewFile()) {
                throw new IOException("创建新的文件失败, fileName:" + file.getName());
            }
        }
    }

    protected void writeDataToTmpFile(List<XwyhPostLoanStatusBo> xwyhPostLoanStatusBos, String filePath, boolean append) {
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(filePath, append), "UTF-8"))) {
            for (XwyhPostLoanStatusBo postLoanStatusBo : xwyhPostLoanStatusBos) {
                writer.write(appendPostLoanStatusBoString(postLoanStatusBo));
                writer.write(System.getProperty("line.separator"));
                writer.flush();
            }
        } catch (Exception e) {
            log.warn("bank:XWYH,file:{},将文件写入到临时文件异常", file.getName(), e);
        }
    }

    private String appendPostLoanStatusBoString(XwyhPostLoanStatusBo postLoanStatusBo) {
        StringBuilder sbTmp = new StringBuilder();
        sbTmp.append(postLoanStatusBo.getParOrderNo()).append(STR);
        sbTmp.append(postLoanStatusBo.getXwOrderNo()).append(STR);
        sbTmp.append(postLoanStatusBo.getTotalStage()).append(STR);
        sbTmp.append(postLoanStatusBo.getCurrentStage()).append(STR);
        sbTmp.append(postLoanStatusBo.getDuePrin()).append(STR);
        sbTmp.append(postLoanStatusBo.getDueInt()).append(STR);
        sbTmp.append(postLoanStatusBo.getDueFee()).append(STR);
        sbTmp.append(postLoanStatusBo.getRepayPrin()).append(STR);
        sbTmp.append(postLoanStatusBo.getRepayInt()).append(STR);
        sbTmp.append(postLoanStatusBo.getRepayFee()).append(STR);
        sbTmp.append(postLoanStatusBo.getUndrawnPrin()).append(STR);
        sbTmp.append(postLoanStatusBo.getOverdueDays()).append(STR);
        sbTmp.append(postLoanStatusBo.getOverduePrin()).append(STR);
        sbTmp.append(postLoanStatusBo.getOverdueInt()).append(STR);
        sbTmp.append(postLoanStatusBo.getOverdueFee()).append(STR);
        sbTmp.append(postLoanStatusBo.getStatus()).append(STR);
        sbTmp.append(postLoanStatusBo.getReportDate());
        return sbTmp.toString();
    }

    // 本地临时文件上传到S3
    public void uploadFileToS3(String dateStr) {
        s3Service.uploadFile(bankgatewayBucket, S3_DIR + dateStr, file);
    }

    public void uploadOkFileToS3(String dateStr, String fileStr, Integer size) throws IOException {
        createFile(dateStr, fileStr, OK_SUFFIX);
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(getFilePath(dateStr, fileStr, OK_SUFFIX)), "UTF-8"))){
            writer.write(fileStr + dateStr + SUFFIX + "=" + size);
            writer.flush();
        }
        File file = new File(getFilePath(dateStr, fileStr, OK_SUFFIX));
        s3Service.uploadFile(bankgatewayBucket, S3_DIR + dateStr, file);
    }

    // 删除文件
    public void deleteFile() {
        if (file != null) {
            file.deleteOnExit();
        }
    }

    // 删除ok文件
    public void deleteOkFile(String dateStr, String fileStr) {
        File okFile = new File(TMP_DIR + dateStr + File.separator + fileStr + dateStr + OK_SUFFIX);
        okFile.deleteOnExit();
    }

    public String getPartFileName(String partFileName) {
        return "xw_" + configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal()).get("xwyh_channelNo").toString() + partFileName;
    }

    public String getFilePath(String dateStr, String fileStr, String suffix) {
        return TMP_DIR + dateStr + File.separator + fileStr + dateStr + suffix;
    }

    @Override
    public Integer limit() {
        return 500;
    }
}
