package cn.caijiajia.fundcore.job.margin;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.recon.MarginReconConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 大兴安岭每天跑当日为还款日并且资方未结清的所有订单，状态置payoff，打代偿标志。
 * Created by huangshimin on 2022-03-16.
 */
@Slf4j
@JobInfo
public class DxalBankCompensatoryJob extends FundcoreJobExecutor {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private BankDockingProducer bankDockingProducer;

    public static final String COMPENSATORY_PATH = "Reconciliation_DXALBANK/compensatory/%s";


    @Override
    protected void executeInternal(String externalData) {
        Date date = DateTime.now().withTimeAtStartOfDay().toDate();
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        }
        List<StagePlan> stagePlanList = getPlansByRepayDateAndFundStatus(date, StagePlanStatusEnum.LENDING.name());
        // 需要打代偿标志
        List<StagePlan> planList = new ArrayList<>();
        // 二清打代偿
        List<JSONObject> compensatoryJson = new ArrayList<>();
        // 推送S3文件
        StringBuilder fileContent = new StringBuilder();
        stagePlanList.forEach(plan -> {
            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(plan.getId());
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            updatePlan.setFundRepaidTime(plan.getRepayDate());
            updatePlan.setActualAmount(plan.getTotalAmount());
            updatePlan.setIsMargin(true);
            planList.add(updatePlan);
            JSONObject marginFile = new JSONObject();
            marginFile.put(MarginReconConstant.STAGE_NO, plan.getStageNo());
            marginFile.put(MarginReconConstant.MARGIN_DATE, DateUtils.dateToString(plan.getRepayDate(), DateStyle.YYYYMMDD));
            marginFile.put(MarginReconConstant.LOAN_NO, plan.getLoanReceiptNo());
            marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, plan.getPrincipal());
            marginFile.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, plan.getInterest());
            marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, 0);
            marginFile.put(ClearingReconConstant.ACTUAL_REPAID_FEE, 0);
            compensatoryJson.add(marginFile);
            fileContent.append(plan.getStageOrderNo()).append("|").append(plan.getStagePlanNo()).append("|")
                    .append(plan.getStageNo()).append(CommonConstant.LINE_SEPERATOR);
        });

        String filePath = String.format(COMPENSATORY_PATH, DateUtils.dateToString(date, DateStyle.YYYYMMDD));
        // 上传文件流
        boolean uploadFlag = s3FileTransferService.uploadStrings(filePath, null, fileContent.toString());
        if (!uploadFlag) {
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }

        compensatoryJson.forEach(json -> clearingRepayReconAgentAdapter.handleMargin(json, ClearingRepayLabelEnum.COMPENSATORY));

        planList.forEach(stagePlanService::updateByPrimaryKeySelective);

        bankDockingProducer.sendDxalBankCompensatoryFilePath(filePath);
    }

    /**
     * 设置动态数据源
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DXALBANK.name());
        return externalData;
    }

    /**
     * 根据应还日和资方状态查询所有分期订单
     *
     * @param repayDate
     * @param fundStatus
     * @return
     */
    public List<StagePlan> getPlansByRepayDateAndFundStatus(Date repayDate, String fundStatus) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateEqualTo(repayDate)
                .andFundStatusEqualTo(fundStatus).andFundEqualTo(BankEnum.DXALBANK.name());
        return stagePlanService.selectByExample(stagePlanExample);
    }
}
