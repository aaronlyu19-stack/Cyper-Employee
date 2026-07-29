package cn.caijiajia.fundcore.job.file.yillion_yxdd;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.yillion.YillionYxddRepayFileResolveService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.yillion.YillionYxddRepayDetailFileResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_1;
import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;
import static java.util.stream.Collectors.toList;


/**
 * 亿联银行还款文件生成（有限兜底）
 *
 * @Version 1.0
 **/
@Slf4j
@JobInfo(jobName = "yillionYxddRepayFileTransferJob")
public class YillionYxddRepayFileTransferJob extends FundcoreJobExecutor {


    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private S3Service s3Service;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private YillionYxddRepayFileResolveService yillionYxddRepayFileResolveService;
    @Autowired
    private YillionYxddRepayDetailFileResolveService yillionYxddRepayDetailFileResolveService;
    @Autowired
    private FileAnalysisServiceFactory fileAnalysisServiceFactory;
    @Autowired
    private StageOrderMapper  stageOrderMapper;

    private static final String SPLIT_SYMBOL = "#";


    @Override
    protected void executeInternal(String externalData) {
        //20220223,REPAY
        Date date;
        String[] split = externalData.split(",");
        FileGenTypeEnum fileGenType = FileGenTypeEnum.getEnum(split[1]);
        if (StringUtils.isNotBlank(split[0])) {
            date = DateUtils.stringToDate(split[0], DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        run(date, fileGenType);

    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YLYXBANK.name());
        return externalData;
    }

    private void run(Date date, FileGenTypeEnum fileGenType) {
        IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory
                .getSupportService(fileGenType);
        String excDate = DateUtils.dateToString(date, DateStyle.YYYYMMDD);
        try {
            List<String> orderNos = new ArrayList<>();
            if (FileGenTypeEnum.REPAY == fileGenType) {
                List<StagePlan> stagePlans = yillionYxddRepayFileResolveService.getRepayPlans(date);
                orderNos = stagePlans.stream().map(stagePlan ->
                                new StringBuilder(stagePlan.getStageOrderNo()).append(SPLIT_SYMBOL).append(stagePlan.getStageNo()).toString())
                        .collect(toList());
            } else if (FileGenTypeEnum.REPAYDETAIL == fileGenType) {
                orderNos = yillionYxddRepayDetailFileResolveService.getStagePlans(date);
            }
            // 亿联有限兜底待上传的[订单号#期数]-[CH202304111000028|1#1-1#1]
            // 亿联有限兜底待上传的[订单号#期数]-[CH202302281000004|1#1]
            log.info("亿联有限兜底待上传的[订单号#期数]-{}", orderNos);
            StringBuilder fileContent = new StringBuilder();
            int i = 0;
            if (CollectionUtils.isNotEmpty(orderNos)) {
                for (String orderno : orderNos) {
                    List<String> stageOrderNos = Splitter.on(SPLIT_SYMBOL_1).splitToList(orderno);
                    String stageOrderWithStages = stageOrderNos.get(0);
                    List<String> orderNoAndStage = Splitter.on(SPLIT_SYMBOL_2).splitToList(stageOrderWithStages);
                    // 订单号
                    String orderNo = orderNoAndStage.get(0);
                    StageOrderExample stageOrderExample = new StageOrderExample();
                    // 确保找到唯一的订单数据
                    stageOrderExample.createCriteria().andStageOrderNoEqualTo(orderNo).andHbStatusIn(Arrays.asList("PAY_OFF","LENDING"));
                    StageOrder stageOrder = null;
                    List<StageOrder> stageOrders = stageOrderMapper.selectByExample(stageOrderExample);
                    if(CollectionUtils.isNotEmpty(stageOrders)){
                         stageOrder =  stageOrderMapper.selectByExample(stageOrderExample).get(0);
                    }else {
                        stageOrder = new StageOrder();
                    }
                    String analysis = fileAnalysisService.analysis(stageOrder.getFund(), orderno);
                    if (StringUtils.isNotBlank(analysis)) {
                        i += Splitter.on(CommonConstant.LINE_SEPERATOR).splitToList(analysis).size();
                        fileContent.append(analysis).append(CommonConstant.LINE_SEPERATOR);
                    }
                }
                fileContent = new StringBuilder().append("TOTAL_COUNT|").append(i).append(CommonConstant.LINE_SEPERATOR).append(fileContent);
            }
            updatePlanFile(fileContent.toString(), excDate, fileGenType);
        } catch (Exception e) {
            log.warn("文件生成失败！-{}", e);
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
            log.info("亿联有限兜底文件{}上传成功！文件内容-{}", fileGenType.name(),content);
        } catch (Exception e) {
            log.warn("文件写入失败", e);
        }
    }
}