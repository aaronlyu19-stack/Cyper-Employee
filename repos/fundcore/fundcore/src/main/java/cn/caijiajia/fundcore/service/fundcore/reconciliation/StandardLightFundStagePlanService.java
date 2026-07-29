package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2021-01-28.
 */
@Service
@Slf4j
public class StandardLightFundStagePlanService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private CommonService commonService;

    @Autowired
    private StageOrderService stageOrderService;


    public void run(Date date, String type) {
        // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append(type).append("/");
        fileNameBuilder.append(new DateTime(date).toString("yyyyMMdd"));
        // S3对账文件路径
        String fileName = fileNameBuilder.toString();
        if (s3Service.doesObjectExist(bucketName, fileName)) {
            analysisFile(fileName);
        } else {
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    private void analysisFile(String filePath) {
        String localPath = commonService.getLocalPath(filePath);
        try {
            boolean read2LocalSuc = downloadFile2Local(filePath, localPath);
            if (read2LocalSuc) {
                handleRepayPlanFile(localPath);
            }
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
        } finally {
            commonService.deleteTempFile(localPath);
        }
    }

    public boolean handleRepayPlanFile(String localPath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(localPath))) {
            String line = null;
            while ((line = reader.readLine()) != null) {
                updateStagePlanExtraParam(line);
            }
        } catch (Exception e) {
            log.warn("%s读取本地文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
        }
        return false;
    }

    /**
     * 从S3下载文件到本地
     *
     * @param filePath
     * @param localPath
     * @return
     */
    private boolean downloadFile2Local(String filePath, String localPath) {
        try (InputStream in = s3Service.downloadFile(bucketName, filePath); OutputStream out = new FileOutputStream(localPath)) {
            IOUtils.copy(in, out);
            return true;
        } catch (Exception e) {
            log.warn("%s下载还款计划文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
        }
        return false;
    }


    protected void updateStagePlanExtraParam(String line) {
        // 借据号|订单状态|当前期数|分期状态|应款日期|实际分期还清时间|逾期天数|应还总金额|应还本金|应还利息|应还手续费|应还服务费|应还罚息|应还保费|应还滞纳金|应还提现手续费|未还总金额|未还本金|未还利息|未还手续费|未还服务费|未还罚息|未还保费|未还滞纳金|未还提现手续费|已还总金额
        // loanNo|loanStatus|currTerm|termStatus|repayDate|repaidDate|exceedDays|shdPayTotalAmt|shdPayPrinciple|shdPayInterest|shdPayInstFee|shdPaySvcFee|shdPayPenaltyFee|shdPayWarrantyFee|shdPayLateFee|shdPayTxnFee|balanceTotalAmt|balancePrinciple|balanceInterest|balanceInstFee|balanceSvcFee|balancePenaltyFee|balanceWarrantyFee|balanceLateFee|balanceTxnFee|paidTotalAmt
        StagePlan stagePlan = new StagePlan();
        List<String> fileList = Splitter.on("|").splitToList(line);
        StagePlan plan = stagePlanService.getStagePlanWithBlobsByLoanNo(fileList.get(0), Integer.valueOf(fileList.get(2)));
        if (null != plan) {
            // 订单结清
            if ("P".equals(fileList.get(1))) {
                StageOrder order = new StageOrder();
                order.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                order.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                order.setFundRepayTime(DateUtils.stringToDate(fileList.get(5), DateStyle.YYYY_MM_DD));
                stageOrderService.updateOrderByOrderNo(order, plan.getStageOrderNo());
            }
            stagePlan.setTotalAmount(Integer.valueOf(fileList.get(7)));
            stagePlan.setActualAmount(Integer.valueOf(fileList.get(25)));
//            stagePlan.setInterest(Integer.valueOf(fileList.get(9)));
            stagePlan.setFee(Integer.valueOf(fileList.get(10)));
            // 分期结清
            if (StagePlanStatusEnum.PAY_OFF.name().equals(fileList.get(3))) {
                stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                if (plan.getHbRepaidTime() == null) {
                    stagePlan.setHbRepaidTime(DateUtils.stringToDate(fileList.get(5), DateStyle.YYYY_MM_DD));
                }
                stagePlan.setFundRepaidTime(DateUtils.stringToDate(fileList.get(5), DateStyle.YYYY_MM_DD));
            }
            stagePlan.setId(plan.getId());
            stagePlan.setExtraParam(buildExtraParam(fileList));
            stagePlanService.updateStagePlanSelective(stagePlan);
        } else {
            log.warn("找不到还款计划:{}", line);
        }
    }

    private String buildExtraParam(List<String> fileList) {


        Map<String, Integer> param = new HashMap<>();
        //实还本金
        param.put("principal", Integer.valueOf(fileList.get(26)));
        //应还罚息
        param.put("shdPayPenalty", Integer.valueOf(fileList.get(12)));
        param.put("realPayPenalty", Integer.valueOf(fileList.get(30)));
        //当期应还手续费
        param.put("shdPayProcedureFee", Integer.valueOf(fileList.get(10)));
        param.put("realPayProcedureFee", Integer.valueOf(fileList.get(28)));
        //当期实还利息
        param.put("realPayInterest", Integer.valueOf(fileList.get(27)));
        param.put("exceedDays", Integer.valueOf(fileList.get(6)));
        return JSON.toJSONString(param);
    }
}
