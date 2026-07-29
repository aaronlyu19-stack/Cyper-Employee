package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.creditfront.common.enums.ThirdGwEnum;
import cn.caijiajia.creditfront.common.req.FrontReq;
import cn.caijiajia.creditfront.common.resp.FrontResp;
import cn.caijiajia.creditfront.feign.CreditFrontFeignClient;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.cutline.pdfundcore.ApplyCreditReq;
import cn.caijiajia.fundcore.bo.cutline.pdfundcore.ApplyCreditResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.cutline.ApplyCreditStatusEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineResponseCode;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.QihuOperatorDataBaseService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static cn.caijiajia.fundcore.constant.cutline.CutLineConstant.CUT_LINE_MODE;

/**
 * 授信推送补充信息
 */
@Slf4j
@Component
public class CreditSuppleProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditFrontFeignClient creditFrontFeignClient;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private QihuOperatorDataBaseService qihuOperatorDataBaseService;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        // 海尔消金断直连
        if (Objects.equals(lendForm.getFundLendMode(), CUT_LINE_MODE)) {
            // 订单打标
            setCutLineFlag(lendForm.getStageOrderNo(), lendTransBo.getLendProcess().getApplyNo());
            return cutLine(processContext, lendTransBo);
        }
        if (BankEnum.QHJT.name().equals(lendForm.getBank())) {
            lendTransBo.getDataJson().putIfAbsent("imageUrl", qihuOperatorDataBaseService.genImageUrls(uid));
        }
        CreditApplyResult result;
        try {
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.LEND_FORM, lendTransBo.getLendForm());
            dataJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getLendProcess().getCreditApplyNo());
            dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
            // 通过网关进行授信申请
            result = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CREDIT_SUPPLE,
                    JSONObject.toJSONString(dataJson), CreditApplyResult.class);
            if (Objects.nonNull(result) && Objects.equals(result.getStatus(), StatusEnum.SUCCESS)) {
                lendTransBo.getLendProcess().setCreditResult(result);
                return next();
            }
            if (Objects.nonNull(result) && Objects.equals(result.getStatus(), StatusEnum.FAIL)) {
                String retMsg = StringUtils.isBlank(result.getReason()) ? result.getRetMsg() : result.getReason();
                processContext.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
                QuotaHandleResult quotaHandleResult = QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(retMsg)
                        .build();
                lendTransBo.getLendProcess().setLendResult(quotaHandleResult);
                return next();
            }
        } catch (CjjClientException ex) {
            log.warn(String.format("用户%s授信补推信息异常", lendTransBo.getLendForm().getUid()), ex);
            return pause();
        } catch (Exception e) {
            log.warn(String.format("用户%s授信补推信息异常", lendTransBo.getLendForm().getUid()), e);
            return pause();
        }
        return pause();
    }

    private ProcessResult cutLine(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        ApplyCreditReq applyCreditReq = buildApplyCreditReq(lendTransBo);
        LendForm lendForm = lendTransBo.getLendForm();
        FrontReq frontReq = buildCreditFrontReq(lendForm.getUid(), lendTransBo.getLendProcess().getApplyNo(), applyCreditReq);
        // 风险资信前置系统放款审核
        FrontResp frontResp = creditFrontFeignClient.fundCredit(frontReq);
        if (Objects.nonNull(frontResp) && CutLineResponseCode.CODE_000000.getCode().equals(frontResp.getResponseCode())) {
            ApplyCreditResp applyCreditResp = JSON.parseObject(JSON.toJSONString(frontResp.getOuts()), ApplyCreditResp.class);
            applyCreditResp = Objects.isNull(applyCreditResp) ? new ApplyCreditResp() : applyCreditResp;
            // 申请成功，通过
            if (Objects.equals(applyCreditResp.getCreditStatus(), ApplyCreditStatusEnum.ACCEPTED.name())) {
                CreditApplyResult result = new CreditApplyResult();
                result.setStatus(StatusEnum.SUCCESS);
                result.setApplyNo(applyCreditResp.getApplyNo());
                result.setRespJson(applyCreditResp.getRespJson());
                lendTransBo.getLendProcess().setCreditResult(result);
                return next();
            }
            // =========== 支付信息同步失败,直接放款失败 =============
            if (Objects.equals(applyCreditResp.getCreditStatus(), ApplyCreditStatusEnum.FAILED.name())) {
                processContext.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
                QuotaHandleResult result = QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(applyCreditResp.getReason())
                        .build();
                lendTransBo.getLendProcess().setLendResult(result);
                return next();
            }
        }
        log.warn(String.format("朴道用户%s授信补推信息异常", lendTransBo.getLendForm().getUid()));
        return pause();
    }

    private ApplyCreditReq buildApplyCreditReq(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        return ApplyCreditReq.builder()
                .fund(lendTransBo.getBank())
                .assetId(lendTransBo.getAssetId())
                .applyNo(lendTransBo.getLendProcess().getApplyNo())
                .uid(lendForm.getUid())
                .stageOrderNo(lendForm.getStageOrderNo())
                .bizSerial(lendForm.getBizSerial())
                .totalStage(lendForm.getTotalStage())
                .amount(lendForm.getAmount())
                .annualFeeRate(lendForm.getAnnualFeeRate())
                .loanUse(lendForm.getComUseType())
                .extField(lendForm.getExtField())
                .obtainData(lendTransBo.getDataJson())
                .build();
    }

    /**
     * 构建征信前置贷中二审req
     *
     * @param uid         用户id
     * @param bizSerialNo 业务流水号
     * @param object      需要透传的对象
     * @return 构建征信前置贷中二审req
     */
    private FrontReq buildCreditFrontReq(String uid, String bizSerialNo, Object object) {
        FrontReq frontReq = new FrontReq();
        // 业务序列号 订单号
        frontReq.setBizSerialNo(bizSerialNo);
        // 请求序列号
        frontReq.setReqSerialNo(UUID.randomUUID().toString());
        frontReq.setUid(uid);
        // 业务类型 由征信前置提供
        frontReq.setBusinessCode(CutLineConstant.CF_FC003);
        frontReq.setThirdGwCode(ThirdGwEnum.PD);
        // 透传的参数
        frontReq.setFacts(JSONObject.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
        }));
        return frontReq;
    }

    private void setCutLineFlag(String stageOrderNo, String applyNo) {
        if (StringUtils.isBlank(stageOrderNo)) {
            return;
        }
        // 订单设置申请号
        StageOrder updateStageOrder = new StageOrder();
        updateStageOrder.setTransSerial(applyNo);
        stageOrderService.updateOrderByOrderNo(updateStageOrder, stageOrderNo);
    }
}
