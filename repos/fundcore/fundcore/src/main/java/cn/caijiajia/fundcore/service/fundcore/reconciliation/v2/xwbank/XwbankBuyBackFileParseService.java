package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xwbank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.reconciliation.XwyhExcelPropertyIndexModel;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CompensatoryReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import com.alibaba.excel.ExcelReader;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.Sheet;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.BANK_DATA;

/**
 * 新网银回购文件转换Service
 */
@Slf4j
@Service
public class XwbankBuyBackFileParseService extends CompensatoryReconService {
    public static final String TMP_DIR = "/tmp/bankgateway/xwbank/";

    private static final String TMP_FILE_NAME = "compensatory.xlsx";

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankgatewayBucket;


    private File file;

    private File tmpFile;

    @Override
    public void begin(Date orderDate, String type) {
        try {
            readFile(orderDate, getFileName(orderDate, type));
        } catch (Exception e) {
            log.warn("新网银行代偿数据下载异常", e);
        } finally {
            if (file != null) {
                file.deleteOnExit();
            }
            if (tmpFile != null) {
                tmpFile.deleteOnExit();
            }
        }
    }

    private String getFileName(Date orderDate, String type) {
        String dateStr = DateUtils.dateToString(orderDate, DateStyle.YYYYMMDD);
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        // S3对账文件路径
        return String.format(ReconciliationConstant.RECONCILIATION_PATH, bank) + "/" +
                type + "/" +
                dateStr +
                ".xlsx";
    }


    public void readFile(Date orderDate, String fileName) throws Exception {
        if (s3Service.doesObjectExist(bankgatewayBucket, fileName)) {
            downCompensatoryFromS3ToTmpFile(orderDate, fileName);
            try (FileInputStream in = new FileInputStream(file)) {
                AnalysisEventListener listener = new XwbankBuyBackExcelListener(this,s3Service, bankgatewayBucket);
                ExcelReader reader = new ExcelReader(in, ExcelTypeEnum.XLSX, orderDate, listener);
                reader.read(new Sheet(1, 2, XwyhExcelPropertyIndexModel.class));
            } catch (Exception e) {
                log.warn("新网代偿对账文件处理异常", e);
                throw new CjjClientException(e);
            }
        } else {
            log.warn("新网代偿对账文件不存在, fileName:{}", fileName);
        }
    }

    private void downCompensatoryFromS3ToTmpFile(Date orderDate, String fileName) throws IOException {
        String dateStr = DateUtils.dateToString(orderDate, DateStyle.YYYYMMDD);
        createCompensatoryXlsxTempFile(dateStr);
        createCompensatoryTxtTempFile(dateStr);
        try (FileOutputStream fos = new FileOutputStream(file);
             InputStream inputStream = s3Service.downloadFile(bankgatewayBucket, fileName)) {
            byte[] b = new byte[1024];
            int length;
            while ((length = inputStream.read(b)) != -1) {
                fos.write(b, 0, length);
            }
        }
    }

    private void createCompensatoryXlsxTempFile(String dateStr) throws IOException {
        file = new File(TMP_DIR + dateStr + File.separator + TMP_FILE_NAME);
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            if (!file.createNewFile()) {
                log.warn("新网银行回购对账,创建新的xlsx临时文件失败, filePath:{}", file.getAbsolutePath());
                throw new IOException("新网银行回购对账,创建新的xlsx临时文件失败, filePath:" + file.getAbsolutePath());
            }
        }
    }

    private void createCompensatoryTxtTempFile(String dateStr) throws IOException {
        tmpFile = new File(TMP_DIR + dateStr + File.separator + dateStr);
        if (!tmpFile.exists()) {
            tmpFile.getParentFile().mkdirs();
            if (!tmpFile.createNewFile()) {
                log.warn("新网银行回购对账,创建新的txt临时文件失败, filePath:{}", tmpFile.getAbsolutePath());
                throw new IOException("新网银行回购对账,创建新的txt临时文件失败, filePath:" + tmpFile.getAbsolutePath());
            }
        }
    }
}
