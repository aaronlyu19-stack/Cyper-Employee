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
 * 新网银回购处理Service
 */
@Slf4j
@Service
public class XwbankCompensatoryService extends CompensatoryReconService {
    public static final String TMP_DIR = "/tmp/bankgateway/xwbank/";

    private static final String TMP_FILE_NAME = "compensatory.xlsx";

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankgatewayBucket;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private BankDockingProducer bankDockingProducer;

    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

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

    @Override
    protected void reconciliation(List<JSONObject> list, Date orderDate) {
        super.reconciliation(list, orderDate);
    }

    public void readFile(Date orderDate, String fileName) throws Exception {
        if (s3Service.doesObjectExist(bankgatewayBucket, fileName)) {
            downCompensatoryFromS3ToTmpFile(orderDate, fileName);
            try (FileInputStream in = new FileInputStream(file)) {
                AnalysisEventListener listener = new XwbankExcelListener(this,
                        stagePlanService, stageOrderService,
                        s3Service, bankgatewayBucket, bankDockingProducer, clearingRepayReconAgentAdapter);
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

    @Override
    protected BankEnum getBank() {
        return BankEnum.XWBANK;
    }

    @Override
    protected Integer getFreeFeeDays() {
        return 3;
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        // 获取宽限期
        Integer gracePeriod = getFreeFeeDays();

        JSONObject object = (JSONObject) map.get(BANK_DATA);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
        Date externalData = object.getDate("externalData");
        Date endDate = stagePlan.getRepayDate();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(externalData);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH) - gracePeriod);
        Date ac = calendar.getTime();
        super.insertRepayTcCode(map, TradeTypeEnum.COMPENSATE);
        // 如果代偿时间未超过宽限期
        if (endDate.after(ac)) {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.WRONG_DEBIT);
            JSONObject json = new JSONObject();
            json.put("failReason", "未到扣保证金时间");
            map.put(ReconConstants.DIF_DATA, json.toJSONString());
            reconCounts.getCompensatoryDifCount().getAndIncrement();
            return false;
        }
        reconCounts.getCompensatorySuccessCount().getAndIncrement();
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.toString());
        return true;
    }

    @Override
    protected Date getRepaidTime(String dateStr) {
        try {
            return DateUtils.stringToDate(dateStr, DateStyle.YYYY_MM_DD);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        Date repayDate = new DateTime(orderDate).plusDays(-getFreeFeeDays()).toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andRepayDateLessThanOrEqualTo(repayDate).andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andReconStateEqualTo(ReconResultStatus.UNRECON.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
        updateBankDropped(reconCounts, orderDate, stagePlans);
    }
}
