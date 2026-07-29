package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.LabelOrderInfoReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.AccountFileResultBo;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.recon.MarginReconConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.RepaySparklingRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * @Description: 回购文件执行, 完成之后各资方执行的后续流程
 * @Author: zhanghua
 * @CreateDate: 2020/6/4 10:16 上午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2020/6/4 10:16 上午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
public abstract class AbstractBuyBackHandleService implements IBuyBackHandleService {

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    protected S3Service s3Service;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    protected ClearingRepayService clearingRepayService;

    @Autowired
    protected TransLogService transLogService;

    @Autowired
    protected RepaySparklingRepayPlanService repaySparklingRepayPlanService;

    @Autowired
    protected ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Override
    public void handleBuyBack(String fileBucket, String filePath) {

        List<AccountFileResultBo> fileContent = fileAnalysis(fileBucket, filePath);

        doBeforeBuyBack(fileContent);

        handle(fileContent);

        doAfterBuyBack(fileContent);
    }

    /**
     * 回购打标
     *
     * @param
     */
    public void handle(AccountFileResultBo accountFileResultBo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(accountFileResultBo.getOrderNo(), accountFileResultBo.getStage());
        log.info("修改当前数据{}", JSON.toJSONString(stagePlan));
        if (stagePlan != null) {
            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(stagePlan.getId());
            updatePlan.setIsMargin(true);
            updatePlan.setActualAmount(accountFileResultBo.getAmount().intValue());
            updatePlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(DateUtils.stringToDate(accountFileResultBo.getLabelAt()));
            stagePlanService.updateByPrimaryKeySelective(updatePlan);
        }
        // 查询所有分期状态，待所有分期结清时更新订单状态
        StagePlan unRepayPlan = stagePlanService.firstUnRepayPlan(accountFileResultBo.getOrderNo());
        if (unRepayPlan == null) {
            StageOrder recordStage = new StageOrder();
            recordStage.setFundStatus(StageOrderStatus.PAY_OFF.name());
            recordStage.setFundRepayTime(DateUtils.stringToDate(accountFileResultBo.getLabelAt()));
            stageOrderService.updateOrderByOrderNoAndFundStatus(recordStage, accountFileResultBo.getOrderNo(), StageOrderStatus.LENDING.name());
        }
    }

    /**
     * 资方如有特殊逻辑，子类重写该方法
     *
     * @param bucketName
     * @param filePath
     * @return
     */
    protected List<AccountFileResultBo> fileAnalysis(String bucketName, String filePath) {
        try (InputStream in = s3Service.downloadFile(bucketName, filePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(CommonConstant.LINE_SEPERATOR);
            }
            log.info("文件中的内容{}", sb);
            return fileAnalysis(sb.toString());
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
        }
    }

    protected List<AccountFileResultBo> fileAnalysis(String fileStr) {
        List<AccountFileResultBo> list = new ArrayList<>();
        if (StringUtils.isNotBlank(fileStr)) {
            try (Scanner scanner = new Scanner(fileStr)) {
                while (scanner.hasNextLine()) {
                    String str = scanner.nextLine();
                    if (StringUtils.isNotBlank(str)) {
                        String[] context = str.split("\\|");
                        // 借款金额元
                        BigDecimal amount = new BigDecimal(context[6]);
                        // 申请日
                        String applyDtr = DateUtils.stringToString(context[5], DateStyle.YYYY_MM_DD);
                        AccountFileResultBo accountFileResultBo = AccountFileResultBo.builder()
                                .amount(amount)
                                .labelAt(applyDtr)
                                .orderNo(context[2])
                                .stage(Integer.valueOf(context[3]))
                                .bank(context[0])
                                .label(context[4])
                                .build();
                        list.add(accountFileResultBo);
                    }
                }
            } catch (Exception e) {
                log.warn("文件解析失败", e);
                throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
            }
        }
        return list;
    }

    /**
     * 打标，处理订单
     *
     * @param fileContent
     */
    protected void handle(List<AccountFileResultBo> fileContent) {

        if (CollectionUtils.isEmpty(fileContent)) {
            return;
        }

        fileContent.forEach(content -> {

            doBeforeBuyBackItem(content);

            handle(content);

            doAfterBuyBackItem(content);

        });
    }

    /**
     * 列表单个打标前置处理,不同资方子类重写
     */
    protected void doBeforeBuyBackItem(AccountFileResultBo accountFileResultBo) {

    }

    /**
     * 列表单个打标后置处理,不同资方子类重写
     */
    protected void doAfterBuyBackItem(AccountFileResultBo accountFileResultBo) {

    }

    /**
     * 回购前置处理,不同资方子类重写
     */
    protected void doBeforeBuyBack(List<AccountFileResultBo> fileContent) {

    }

    /**
     * 回购后置处理,不同资方子类重写
     *
     * @param fileContent
     */
    protected void doAfterBuyBack(List<AccountFileResultBo> fileContent) {

    }

    @Override
    public void buyBackByLabel(LabelOrderInfoReq labelOrderInfoReq) {
        int buyBackCount = 0;
        if (StringUtils.isNotBlank(labelOrderInfoReq.getBizSerial())) {
            buyBackCount = transLogService.getTransLogListByBizSerial(labelOrderInfoReq.getBizSerial(), null);
        } else {
            List<TransLog> transLogListByBatchNo = transLogService.getTransLogListByBatchNo(labelOrderInfoReq.getBatchNo(), null);
            buyBackCount = CollectionUtils.isEmpty(transLogListByBatchNo) ? 0 : transLogListByBatchNo.size();
        }

        if (buyBackCount == 0) {
            handleBuyBackByLabel(labelOrderInfoReq);
        }
    }

    protected abstract void handleBuyBackByLabel(LabelOrderInfoReq labelOrderInfoReq);

    /**
     * 构建回购的记录日志
     *
     * @param labelPlan
     * @param count
     * @param labelOrderInfoReq
     * @return
     */
    protected TransLog buildBuyBackTransLog(LabelOrderInfoReq.LabelPlan labelPlan, int count, LabelOrderInfoReq labelOrderInfoReq) {
        TransLog transLog = new TransLog();
        String serial = String.join("_", labelOrderInfoReq.getBizSerial(), String.valueOf(count));
        transLog.setTransSerial(serial);
        transLog.setBizSerial(labelOrderInfoReq.getBizSerial());
        transLog.setStageOrderNo(labelPlan.getStageOrderNo());
        transLog.setBeginStage(labelPlan.getStageNo());
        transLog.setEndStage(labelPlan.getStageNo());
        transLog.setBatchNo(labelOrderInfoReq.getBatchNo());
        transLog.setResult(StatusEnum.SUCCESS.name());
        transLog.setAmount(labelPlan.getLabelAmount());
        transLog.setBank(labelOrderInfoReq.getBank());
        transLog.setAssetId(labelOrderInfoReq.getAssetId());
        transLog.setTransType(labelPlan.getLabelType().name());
        transLog.setSubTransType(String.join("_", labelOrderInfoReq.getBank(), labelPlan.getLabelType().name()));
        transLog.setUid(labelPlan.getUid());
        transLog.setMerchDate(labelPlan.getLabelDate());
        return transLog;
    }

    /**
     * 回购打标
     *
     * @param
     */
    public void updateBuyBackByLabel(LabelOrderInfoReq.LabelPlan plan,
                                     List<JSONObject> buyBackRepayReconList) {
        StagePlan stagePlan = stagePlanService.getStagePlan(plan.getStageOrderNo(), plan.getStageNo());
        if (stagePlan != null) {
            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(stagePlan.getId());
            updatePlan.setIsMargin(true);
            updatePlan.setActualAmount(plan.getLabelAmount());
            updatePlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(plan.getLabelDate());
            stagePlanService.updateByPrimaryKeySelective(updatePlan);

            buyBackRepayReconList.add(clearRepayReconPlan(plan, stagePlan));

            if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())) {
                StageOrder recordStage = new StageOrder();
                recordStage.setFundStatus(StageOrderStatus.PAY_OFF.name());
                recordStage.setFundRepayTime(plan.getLabelDate());
                stageOrderService.updateOrderByOrderNoAndFundStatus(recordStage, plan.getStageOrderNo(), StageOrderStatus.LENDING.name());
            }
        }
    }

    /**
     * 实标
     *
     * @param plan
     * @param stagePlan
     * @return
     */
    protected JSONObject clearRepayReconPlan(LabelOrderInfoReq.LabelPlan plan, StagePlan stagePlan) {

        JSONObject marginFile = new JSONObject();
        marginFile.put(MarginReconConstant.STAGE_NO, plan.getStageNo());
        marginFile.put(MarginReconConstant.MARGIN_DATE, DateUtils.dateToString(plan.getLabelDate(), DateStyle.YYYYMMDD));
        marginFile.put(MarginReconConstant.LOAN_NO, stagePlan.getLoanReceiptNo());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, plan.getLabelAmount() == 0 ? 0 : stagePlan.getPrincipal());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, plan.getLabelAmount() == 0 ? 0 : plan.getLabelAmount() - stagePlan.getPrincipal());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, 0);
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_FEE, 0);

        return marginFile;

    }
}
