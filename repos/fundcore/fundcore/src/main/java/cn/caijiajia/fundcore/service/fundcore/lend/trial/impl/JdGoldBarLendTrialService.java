package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.bankgateway.common.bo.StageOrderTrialInfoBo;
import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.LendTrialBo;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditChangeDto;
import cn.caijiajia.fundcore.bo.validate.StageOrderTrialValidationBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.InputItemReqResolverService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.ILendTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.AnnotationValidateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * 京东金条借款试算
 *
 * @Author wuhw
 * @Date 2021-11-10
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.JDGOLDBAR)
public class JdGoldBarLendTrialService implements ILendTrialService {

    @Autowired
    private Configs configs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private DockingProducer dockingProducer;
    @Autowired
    private CreditAccessService creditAccessService;
    @Resource
    private CreditInfoService creditInfoService;
    @Autowired
    private InputItemReqResolverService inputItemReqResolverService;
    @Autowired
    private LightAssetCreditService lightAssetCreditService;

    /**
     * 借款试算
     *
     * @param trialReq
     * @return
     */
    @Override
    public StageOrderTrialResp makeStageOrderTrial(StageOrderTrialReq trialReq) {
        log.info("借款试算请求参数:{}", JSON.toJSONString(trialReq));
        validateParam(trialReq);
        // 请求参数合规性校验
        // 查询授信前置信息表获取applyNo
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(trialReq.getUid(), trialReq.getBank(), TransType.LEND_ADMISSION.name());
        String bank = trialReq.getBank();
        LendTrialBo lendTrialBo = LendTrialBo.builder()
                .channel(configs.getChannel().get(bank))
                .uid(trialReq.getUid())
                .loanAmount(trialReq.getAmount())
                .stageNo(trialReq.getStage())
                .uid(trialReq.getUid())
                .assetId(trialReq.getAssetId())
                .trialReq(trialReq)
                .build();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.UID, trialReq.getUid());
        jsonObject.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
        jsonObject.put(GwParamKeyConstant.DATA, trialReq);

        String openId = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                .uid(trialReq.getUid())
                .bank(trialReq.getBank()).assetId(trialReq.getAssetId()).build());
        lendTrialBo.setBankAccountNo(openId);

        LendTrialResult resp = fundGatewayAdaptor.sendMsg(trialReq.getBank(), TransCodeEnum.LEND_TRIAL, JSONObject.toJSONString(jsonObject),
                LendTrialResult.class);
        if (resp == null || !StatusEnum.SUCCESS.equals(resp.getStatus())) {
            // 发送神策试算失败消息
            //sensorsDataService.sendLoanTrialFailedMsg(trialReq, resp);
            String retMsg = resp == null ? "" : resp.getRetMsg();
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, retMsg);
        } else {
            List<StageOrderTrialResp.StagePlan> stagePlans = resp.getStagePlans();
            Integer totalAmount = stagePlans.stream().map(StageOrderTrialResp.StagePlan::getAmount).reduce((p1, p2) -> p1 + p2).orElse(0);
            //记录loanTrialNo借款试算号
            if (StringUtils.isBlank(resp.getLoanTrialNo())) {
                throw new CjjClientException(ErrorResponse.UNKNOWN_ERROR_CODE, "未返回试算流水号");
            }
            creditAccessService.updateRecordById(creditPreInfo.getId(), resp.getLoanTrialNo());
            //发送借款试算消息
            dockingProducer.sendLendTrialSuccessInfo(StageOrderTrialInfoBo.builder()
                    .uid(trialReq.getUid()) //用户uid
                    .bank(trialReq.getBank()) //资金方
                    .assetId(trialReq.getAssetId()) //资产包
                    .amount(trialReq.getAmount()) //借款金额
                    .totalStage(trialReq.getStage()) //总期数
                    .repayAmount(stagePlans.get(0).getAmount()) //月还款额
                    .build());
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(trialReq.getUid()).bank(trialReq.getBank())
                    .assetId(trialReq.getAssetId()).build());
            if (creditInfo == null) {
                return null;
            }
            //记录利率
            BigDecimal loanRate = new BigDecimal(resp.getRatioYear());
            if (loanRate.compareTo(BigDecimal.ZERO) > 0) {
                inputItemReqResolverService.setCacheData(InputItemSupportEnum.LOAN_INTEREST_RATE.getInputName(), trialReq.getBank(), trialReq.getUid(), String.valueOf(loanRate), trialReq.getAssetId());
                CreditInfoWithBLOBs req = new CreditInfoWithBLOBs();
                req.setId(creditInfo.getId());
                req.setFundInterestRate(loanRate);
                this.creditInfoService.updateCreditInfoById(req);

                saveRateLog(creditInfo.getUid(), req.getFundInterestRate());
            }
            return StageOrderTrialResp.builder()
                    .assetId(trialReq.getAssetId()) //业务类型
                    .repaymentTot(totalAmount) //应还总金额
                    .stageAmount(trialReq.getStage()) //期数
                    .stagePlans(stagePlans) //分期计划
                    .principal(trialReq.getAmount()) //总本金
                    .interest(totalAmount - trialReq.getAmount()) //总利息=总还款金额-总本金
                    .customerIRR(loanRate) // 年化利率
                    .build();
        }
    }

    /**
     * 记录利率操作日志
     *
     * @param uid
     * @param interestRate
     */
    private void saveRateLog(String uid, BigDecimal interestRate) {
        if (interestRate != null) {
            lightAssetCreditService.saveChangeRateLog(CreditChangeDto.builder().bizType(OperationLogBizTypeEnum.INTEREST_RATE).uid(uid).value(interestRate.toPlainString()).build());
        }
    }


    /**
     * 校验请求参数的合规性
     *
     * @param trialReq 试算申请
     */
    private void validateParam(StageOrderTrialReq trialReq) {
        // 用户ID
        String uid = trialReq.getUid();
        // 资方
        String bank = trialReq.getBank();
        // 试算金额
        Integer amount = trialReq.getAmount();
        // 试算期数
        Integer stage = trialReq.getStage();
        StageOrderTrialValidationBo validationBo = StageOrderTrialValidationBo.builder()
                .uid(uid)
                .bank(bank)
                .amount(amount)
                .stage(stage)
                .build();
        AnnotationValidateUtils.validate(validationBo);
    }
}
