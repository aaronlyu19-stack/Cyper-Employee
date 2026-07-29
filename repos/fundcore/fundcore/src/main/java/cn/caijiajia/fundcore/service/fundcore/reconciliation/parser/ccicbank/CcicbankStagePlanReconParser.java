package cn.caijiajia.fundcore.service.fundcore.reconciliation.parser.ccicbank;

import cn.caijiajia.bankgateway.common.bo.ReconBo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.ParseReconReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.annotation.SupportReconType;
import cn.caijiajia.fundcore.bo.stageplan.ReconStagePlanBo;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.BatchJobStatus;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ReconTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BatchJobStatusService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.parser.AbstractReconFileParser;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.CcicbankSyncStagePlanAnalysisService;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 期供文件字符串解析
 *
 * @Author wangjingyuan
 * @Date 2019-08-29 13:51
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.CCICBANK)
@SupportReconType(value = ReconTypeEnum.REPAYPLAN)
public class CcicbankStagePlanReconParser extends AbstractReconFileParser {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private CcicbankSyncStagePlanAnalysisService ccicbankSyncStagePlanAnalysisService;

    private final String JOB_STATUS = "DONE";
    @Autowired
    private BatchJobStatusService batchJobStatusService;


    /**
     * 解析账文件内容
     *
     * @param req
     * @return
     */
    @Override
    public ReconBo parse(ParseReconReq req) {
        ReconStagePlanBo planBo = ccicbankSyncStagePlanAnalysisService.parseLine(req.getOriginDataLine()).toJavaObject(ReconStagePlanBo.class);
        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(planBo.getLoanNo());
        if (planBo.getStageNo() == 0) {
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
            List<Integer> minStageNo = stagePlanList.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.name())).map(StagePlan::getStageNo).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(minStageNo)) {
                planBo.setStageNo(minStageNo.stream().min(Integer::compareTo).get());
            } else {
                Integer ClamStageNo = stagePlanList.stream().filter(stagePlan -> "CLAIM".equals(stagePlan.getFundPreStatus())).map(StagePlan::getStageNo).findFirst().get();
                planBo.setStageNo(ClamStageNo);
            }
        }
        Date date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        List<BatchJobStatus> batchJobStatuses = batchJobStatusService.selectBatchLogByTypeAndStatusAndDate(ReconciliationConstant.TYPE_COMPENSATE, date, JOB_STATUS, "date desc");
        if (CollectionUtils.isNotEmpty(batchJobStatuses)) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlansWithBlobs(order.getStageOrderNo(), Lists.newArrayList(planBo.getStageNo()));
            if (CollectionUtils.isNotEmpty(stagePlans)) {
                StagePlan stagePlan = stagePlans.get(0);
                ReconStagePlanBo extra = JSONObject.parseObject(stagePlan.getExtraParam(), ReconStagePlanBo.class);
                List<BankStagePlanBo.BalanceItem> components = null;
                List<BankStagePlanBo.BalanceItem> realComponents = null;
                if (planBo.getIsClaim()) {
                    components = extra.getComponents();
                    realComponents = extra.getRealComponents();
                } else {
                    components = planBo.getComponents();
                    realComponents = planBo.getRealComponents();
                }
                return ReconBo.builder()
                        .orderId(order.getStageOrderNo())
                        .loanReceiptNo(planBo.getLoanNo())
                        .stage(planBo.getStageNo())
                        .status(planBo.getCurrentStatus().name())
                        .repayDate(planBo.getRepayDate())
                        .realRepayDate(planBo.getRealRepayDate())
                        .amount(stagePlan.getTotalAmount())
                        .oweAmount(planBo.getOweAmount())
                        .realAmount(planBo.getRealAmount())
                        .isClaim(planBo.getIsClaim())
                        .claimDate(planBo.getClaimDate())
                        .components(components)
                        .oweComponents(stagePlanService.calcPlanOweComponents(components, realComponents))
                        .realComponents(realComponents)
                        .build();
            }
        }
        return null;
    }
}
