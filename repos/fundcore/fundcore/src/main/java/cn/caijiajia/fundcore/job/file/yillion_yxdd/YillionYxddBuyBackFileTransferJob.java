package cn.caijiajia.fundcore.job.file.yillion_yxdd;

import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.CommonConstant.LINE_SEPERATOR;

/**
 * yillion yxdd真实还款流水文件
 *
 * @author huchen
 * @date 2024/11/05
 */
@JobInfo(jobName = "yillionYxddBuyBackFileTransferJob")
@Slf4j
public class YillionYxddBuyBackFileTransferJob extends FundcoreJobExecutor {

    @Autowired
    private YillionYxddBuyBackFileAnalysisService yillionYxddBuyBackFileAnalysisService;

    @Autowired
    private S3FileTransferService s3FileTransferService;

    private static final String SEPARATOR = "#";

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        Date startDate;
        Date endDate;
        if (externalData.contains(SEPARATOR)) {
            List<String> dateList = Splitter.on(SEPARATOR).splitToList(externalData);
            startDate = DateUtils.stringToDate(dateList.get(0), DateStyle.YYYYMMDD);
            endDate = DateUtils.stringToDate(dateList.get(1), DateStyle.YYYYMMDD);
            while (startDate.before(endDate)) {
                run(startDate);
                startDate = DateUtils.addDay(startDate, 1);
            }
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
            run(date);
        }
    }

    private void run(Date date) {
        try {
            List<String> sourceData = yillionYxddBuyBackFileAnalysisService.getSourceData(DbKeyThreadlocalStore.getBankThreadLocal(), date);
            if (CollectionUtils.isNotEmpty(sourceData)) {
                String fileContent = String.join(LINE_SEPERATOR, sourceData);
                String resultContent = "TOTAL_COUNT|" +
                        sourceData.size() +
                        CommonConstant.LINE_SEPERATOR +
                        fileContent;
                updatePlanFile(resultContent, DateUtils.dateToString(date, "yyyyMMdd"), FileGenTypeEnum.BUYBACKFILE);
            }
        } catch (Exception e) {
            log.warn("亿联有限兜底获取元数据失败！-{}", e);
        }
    }

    private void updatePlanFile(String content, String date, FileGenTypeEnum fileGenType) {
        try {
            StringBuilder fileNameBuilder = new StringBuilder();
            fileNameBuilder.append("YILLION_YXDD").append("/").append(fileGenType.name()).append("/").append(date).append(".txt");
            // 上传文件流
            if (!s3FileTransferService.uploadStrings(fileNameBuilder.toString(),
                    ".txt", content)) {
                log.warn("上传S3失败");
            }
            log.info("亿联有限兜底文件{}上传成功！文件内容-{}", fileGenType.name(), content);
        } catch (Exception e) {
            log.warn("文件写入失败", e);
        }
    }
}
