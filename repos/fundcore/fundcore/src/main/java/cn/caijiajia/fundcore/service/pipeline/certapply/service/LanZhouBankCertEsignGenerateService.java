package cn.caijiajia.fundcore.service.pipeline.certapply.service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotRequest;
import cn.caijiajia.esign.common.bo.CreateSnapshotReq;
import cn.caijiajia.esign.common.bo.UserInfoBo;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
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

/**
 * 兰州银行代偿凭证生成
 *
 * @author wanweiying
 * @className LanZhouBankCertEsignGenerateService
 * @date 2025/9/11 20:04
 */
@Slf4j
@Service
@SupportBank(BankEnum.LANZHOUBANK)
public class LanZhouBankCertEsignGenerateService implements ICertEsignGenerateService{

    @Autowired
    private RepayPlanService repayPlanService;

    @Override
    public BatchCreateSnapshotRequest buildSnapshotRequest(FundCertApplyBo fundCertApplyBo, ProcessContext processContext) {
        if(Objects.isNull(fundCertApplyBo)){
            log.warn("CommonCertEsignGenerateService[协议生成申请入参异常]");
            return null;
        }
        if(Objects.isNull(fundCertApplyBo.getFundGwRequest())){
            log.warn("CommonCertEsignGenerateService[协议生成申请取数异常]");
            return null;
        }
        StageOrder stageOrder = fundCertApplyBo.getStageOrder();
        List<RepayPlan> repayPlans = repayPlanService.selectRepayPlanByParams(
                fundCertApplyBo.getBank(),fundCertApplyBo.getOrderNo(),fundCertApplyBo.getApplyFundCertReq().getStageNo());

        List<CreateSnapshotReq> createSnapshotReqList = new ArrayList<>();
        for(RepayPlan repayPlan : repayPlans){
            CreateSnapshotReq createSnapshotReq = CreateSnapshotReq.builder()
                    .param(convertParams(repayPlan,stageOrder,fundCertApplyBo)).bizSerial(repayPlan.getStagePlanNo())
                    .borrowerUid(stageOrder.getUid())
                    .templateCode(StringUtils.join(fundCertApplyBo.getTemplateCodeList(),","))
                    .signTime(repayPlan.getFundRepaidTime())
                    .build();
            createSnapshotReqList.add(createSnapshotReq);
        }
        UserInfoBo userInfoBo = convertUserInfoBo(fundCertApplyBo);
        return BatchCreateSnapshotRequest.builder().userBo(userInfoBo).createSnapshotReqList(createSnapshotReqList).build();
    }

    private UserInfoBo convertUserInfoBo(FundCertApplyBo fundCertApplyBo){
        JSONObject data = fundCertApplyBo.getFundGwRequest();
        UserApplyInfoResp userApplyInfoResp = JSONObject.parseObject(data.getJSONObject("userApplyInfoResp").toJSONString(),UserApplyInfoResp.class);
        return UserInfoBo.builder().uid(userApplyInfoResp.getUid())
                .name(userApplyInfoResp.getName())
                .mobile(userApplyInfoResp.getMobile())
                .identificationNo(userApplyInfoResp.getIdentificationNo())
                .build();
    }

    /**
     * 兰州代偿凭证协议生成参数
     * @param repayPlan
     * @param stageOrder
     * @param fundCertApplyBo
     * @return
     */
    private Map<String,String> convertParams(RepayPlan repayPlan, StageOrder stageOrder, FundCertApplyBo fundCertApplyBo){
        JSONObject data = fundCertApplyBo.getFundGwRequest();
        UserApplyInfoResp userApplyInfoResp = JSONObject.parseObject(data.getJSONObject("userApplyInfoResp").toJSONString(),UserApplyInfoResp.class);

        Map<String,String> paramMap = new HashMap<>();
        //姓名
        paramMap.put("userName",userApplyInfoResp.getName());
        //身份证号
        paramMap.put("userIdNo",userApplyInfoResp.getIdentificationNo());
        //贷款合同编号
        paramMap.put("contractNoNew",stageOrder.getTransSerial());
        //放款日期
        paramMap.put("loanStartDate", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD_CN));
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
