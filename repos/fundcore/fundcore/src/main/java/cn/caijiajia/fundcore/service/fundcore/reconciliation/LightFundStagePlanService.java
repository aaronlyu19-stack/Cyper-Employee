package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.repayengine.RepayEngineFeignClient;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2021-01-28.
 */
@Service
@Slf4j
public class LightFundStagePlanService {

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

    @Autowired
    private RepayEngineFeignClient repayEngineFeignClient;

    public void run(Date date, String type) {
        // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append(type).append("/");
        fileNameBuilder.append(new DateTime(date).toString("yyyyMMdd"));
        // S3对账文件路径
        String fileName = fileNameBuilder.toString();
        log.info("文件路径:{}",fileName);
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
            log.warn("{},读取本地文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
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
            log.warn("{},下载还款计划文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
        }
        return false;
    }


    protected void updateStagePlanExtraParam(String line) {
        // 借据号|分期|实还本金|实还利息|应还罚息|实还罚息|应还服务费|实还服务费|逾期天数
        // loanNo|stageNo|realPrincipal|realInterest|shdPayPenalty|realPayPenalty|shdPayProcedureFee|realPayProcedureFee|exceedDays|orderStatus|termStatus|repaidDate|actualAmount|realWarrantyFee|shdWarrantyFee
        StagePlan stagePlan = new StagePlan();
        List<String> fileList = Splitter.on("|").splitToList(line);
        StagePlan plan = stagePlanService.getStagePlanWithBlobsByLoanNo(fileList.get(0), Integer.valueOf(fileList.get(1)));
        if (null != plan) {
            // 订单结清
            if (StagePlanStatusEnum.PAY_OFF.name().equals(fileList.get(9))) {
                StageOrder order = new StageOrder();
                order.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                order.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                order.setFundRepayTime(DateUtils.stringToDate(fileList.get(11), DateStyle.YYYYMMDD));
                stageOrderService.updateOrderByOrderNo(order, plan.getStageOrderNo());
            }

            // 分期结清
            if (StagePlanStatusEnum.PAY_OFF.name().equals(fileList.get(10))) {
                stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                stagePlan.setFundRepaidTime(DateUtils.stringToDate(fileList.get(11), DateStyle.YYYYMMDD) == null ? DateUtils.stringToDate(fileList.get(11), DateStyle.YYYY_MM_DD) : DateUtils.stringToDate(fileList.get(11), DateStyle.YYYYMMDD));
                stagePlan.setHbRepaidTime(stagePlan.getFundRepaidTime());
                stagePlan.setActualAmount(Integer.valueOf(fileList.get(12)));
            }
            stagePlan.setId(plan.getId());
            stagePlan.setExtraParam(buildExtraParam(plan, fileList));
            stagePlanService.updateStagePlanSelective(stagePlan);
        } else {
            log.warn("找不到还款计划:{}", line);
        }
    }

    private String buildExtraParam(StagePlan plan, List<String> fileList) {
        String extraParam = plan.getExtraParam();
        log.info("extraParam=[{}],fileList=[{}]", extraParam, JSON.toJSONString(fileList));
        BankStagePlanBo bankStagePlanBo = new BankStagePlanBo();
        if (StringUtils.isNotBlank(extraParam) && extraParam.startsWith("20")) {
            bankStagePlanBo.setRepayDateChangeLog(extraParam);
        } else if (StringUtils.isNotBlank(extraParam)) {
            bankStagePlanBo = JSONObject.parseObject(plan.getExtraParam(), BankStagePlanBo.class);
        }

        bankStagePlanBo.setPrincipal(Integer.valueOf(fileList.get(2)));
        bankStagePlanBo.setInterest(Integer.valueOf(fileList.get(3)));
        bankStagePlanBo.setShdPayPenalty(Integer.valueOf(fileList.get(4)));
        bankStagePlanBo.setRealPayPenalty(Integer.valueOf(fileList.get(5)));
        bankStagePlanBo.setShdPayProcedureFee(Integer.parseInt(fileList.get(6)) + Integer.parseInt(fileList.get(14)));
        bankStagePlanBo.setRealPayProcedureFee(Integer.parseInt(fileList.get(7)) + Integer.parseInt(fileList.get(13)));
        bankStagePlanBo.setExceedDays(StringUtils.isBlank(fileList.get(8)) || StringUtils.equals("null", fileList.get(8)) ? 0 : Integer.parseInt(fileList.get(8)));

        return JSONObject.toJSONString(bankStagePlanBo);
    }

    /**
     * 同步批扣对账文件至Re
     * @param applySubmitReq
     * @return
     */
    public RepayApplySubmitResp sendRepayMsgToRe(RepayApplySubmitReq applySubmitReq){
        RepayApplySubmitResp repayApplySubmitResp = null;
        try {
            repayApplySubmitResp = repayEngineFeignClient.repayApply(applySubmitReq);
        } catch (Exception e) {
            log.warn("tcqzc-csendRepayMsgToRe轻资产调用RE入账异常", e);
        }
        return repayApplySubmitResp;
    }
}
