package cn.caijiajia.fundcore.service.pipeline.proofapply.service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotRequest;
import cn.caijiajia.esign.common.bo.CreateSnapshotReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.domain.RepayPlan;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
@SupportBank(BankEnum.LANZHOUBANK)
public class LanZhouBankProofEsignGenerateService implements IProofEsignGenerateService{

    @Autowired
    private CommonProofEsignGenerateService commonProofEsignGenerateService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public BatchCreateSnapshotRequest buildSnapshotRequest(CertApplyGwTransBo certApplyGwTransBo, ProcessContext processContext) {

        BatchCreateSnapshotRequest batchCreateSnapshotRequest = commonProofEsignGenerateService.buildSnapshotRequest(certApplyGwTransBo,processContext);

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(certApplyGwTransBo.getOrderNo());

        List<RepayPlan> repayPlans = repayPlanService.selectRepayPlanByParams(
                certApplyGwTransBo.getBank(),certApplyGwTransBo.getOrderNo(),certApplyGwTransBo.getStageNo());

        List<CreateSnapshotReq> createSnapshotReqList = new ArrayList<>();
        for(RepayPlan repayPlan : repayPlans){
            CreateSnapshotReq createSnapshotReq = CreateSnapshotReq.builder()
                    .param(convertParams(repayPlan,stageOrder,certApplyGwTransBo)).bizSerial(repayPlan.getStagePlanNo())
                    .borrowerUid(stageOrder.getUid())
                    .templateCode(StringUtils.join(certApplyGwTransBo.getTemplateCodeList(),","))
                    .signTime(repayPlan.getFundRepaidTime())
                    .build();
            createSnapshotReqList.add(createSnapshotReq);
        }
        batchCreateSnapshotRequest.setCreateSnapshotReqList(createSnapshotReqList);

        return batchCreateSnapshotRequest;
    }

    /**
     * 兰州代偿凭证协议生成参数
     * @param repayPlan
     * @param stageOrder
     * @param certApplyGwTransBo
     * @return
     */
    private Map<String,String> convertParams(RepayPlan repayPlan,StageOrder stageOrder,CertApplyGwTransBo certApplyGwTransBo){
        JSONObject data = certApplyGwTransBo.getData();
        UserApplyInfoResp userApplyInfoResp = JSONObject.parseObject(data.getJSONObject("userApplyInfoResp").toJSONString(),UserApplyInfoResp.class);

        Map<String,String> paramMap = new HashMap<>();
        //姓名
        paramMap.put("userName",userApplyInfoResp.getName());
        //身份证号
        paramMap.put("userIdNo",userApplyInfoResp.getIdentificationNo());
        //贷款合同编号
        paramMap.put("contractNoNew",stageOrder.getTransSerial());
        //放款日期
        paramMap.put("loanStartDate",DateUtils.dateToString(stageOrder.getBizDate(),DateStyle.YYYY_MM_DD_CN));
        //贷款本金
        paramMap.put("principle",String.valueOf(new BigDecimal(stageOrder.getAmount()).divide(new BigDecimal(100))));
        //代偿期数
        paramMap.put("stageNo",String.valueOf(repayPlan.getStageNo()));
        //分期期数
        paramMap.put("stage",String.valueOf(stageOrder.getTotalStage()));
        //代偿本金
        paramMap.put("compensatoryPrincipal",String.valueOf(new BigDecimal(repayPlan.getActualRepaidPrincipal()).divide(new BigDecimal(100))));
        //代偿利息
        paramMap.put("compensatoryInterest",String.valueOf(new BigDecimal(repayPlan.getActualRepaidInterest()).divide(new BigDecimal(100))));
        //代偿罚息
        paramMap.put("compensatoryPenalty",String.valueOf(new BigDecimal(repayPlan.getActualRepaidPenalty()).divide(new BigDecimal(100))));
        //代偿总额
        paramMap.put("compensatoryTotalAmount",String.valueOf(new BigDecimal(repayPlan.getActualRepaidTotalAmount()).divide(new BigDecimal(100))));
        //代偿款支付日
        paramMap.put("compensatoryDay",DateUtils.dateToString(repayPlan.getFundRepaidTime(),DateStyle.YYYY_MM_DD_CN));
        //签约日期
        paramMap.put("signDay",DateUtils.dateToString(new Date(),DateStyle.YYYY_MM_DD_CN));
        return paramMap;
    }

}
