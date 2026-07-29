package cn.caijiajia.fundcore.job.esign;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.lpr.aibank.AIBankExcelPropertyIndexMode;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.excel.support.ExcelTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@JobInfo(jobName = "commonESignRechargeSignJob")
public class CommonESignRechargeSignJob extends FundcoreJobExecutor {

    @Autowired
    private CommonESignRechargeSignService commonESignRechargeSignService;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    public void executeInternal(String externalData) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        if(StringUtils.isNotBlank(externalData) && externalData.contains("ORDER")){
            List<String> orderList = Arrays.asList(externalData.substring(externalData.indexOf(",") + 1).split(","));
            commonESignRechargeSignService.genAndTransferByOrderList(orderList,bank,FileGenTypeEnum.CONTRACTRECHARGE);
        } else if(StringUtils.isNotBlank(externalData) && externalData.contains("OSS")){
            List<String> paramList = Arrays.asList(externalData.split(","));
            if (paramList.size() > 1 && "OSS".equals(paramList.get(0))) {
                List<String> orderList = readOssFile(paramList.get(1));
                commonESignRechargeSignService.genAndTransferByOrderList(orderList,bank,FileGenTypeEnum.CONTRACTRECHARGE);
            }
        }else{
            List<Date> handleDate = DateUtils.covertHandleDateList(externalData);
            if (BankEnum.LANZHOUBANK.name().equals(bank)) {
                handleDate.clear();
                handleDate.add(DateTime.now().withTimeAtStartOfDay().toDate());
            }

            handleDate.forEach(startDt -> commonESignRechargeSignService.genAndTransfer(startDt, bank, FileGenTypeEnum.CONTRACTRECHARGE));
        }
    }

    private List<String> readOssFile(String filePath) {
        boolean isExist = s3Service.doesObjectExist(bucketName, filePath);
        log.info("读取文件是否存在，文件{}, {}", filePath, isExist);
        if (isExist) {
            InputStream inputStream = s3Service.downloadFile(bucketName, filePath);
            List<Object> objectList = EasyExcelUtil.readExcelWithModel(inputStream, AIBankExcelPropertyIndexMode.class, ExcelTypeEnum.XLSX);
            List<AIBankExcelPropertyIndexMode> aiBankFileExcelList = (List) objectList;
            return aiBankFileExcelList.stream().map(AIBankExcelPropertyIndexMode::getOuterOrderId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

}
