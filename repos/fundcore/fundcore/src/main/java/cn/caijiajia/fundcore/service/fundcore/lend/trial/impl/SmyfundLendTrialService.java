package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.bankgateway.common.bo.StageOrderTrialInfoBo;
import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.LendTrialBo;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.common.StandardErrorCodeBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditChangeDto;
import cn.caijiajia.fundcore.bo.lend.FundLendParamResp;
import cn.caijiajia.fundcore.bo.validate.StageOrderTrialValidationBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.service.configs.StandardErrorCodeService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.InputItemReqResolverService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.ILendTrialService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.sensorsdata.SensorsDataService;
import cn.caijiajia.fundcore.util.AnnotationValidateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 通用还款计划试算
 *
 * @Author wangjingyuan
 * @Date 2019-07-21 09:58
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.SMYFUND)
public class SmyfundLendTrialService implements ILendTrialService {

    private static final String AMOUNT_ERROR_CODE = "500";

    @Autowired
    private Configs configs;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private DockingProducer dockingProducer;
    @Autowired
    private IObtainDataService obtainDataService;
    @Resource
    private CreditInfoService creditInfoService;
    @Autowired
    private InputItemReqResolverService inputItemReqResolverService;
    @Autowired
    private LightAssetCreditService lightAssetCreditService;

    /**
     * 还款计划试算
     *
     * @param trialReq 还款计划试算请求报文
     * @return 还款计划试算响应报文
     */
    @Override
    public StageOrderTrialResp makeStageOrderTrial(StageOrderTrialReq trialReq) {
        // 请求参数合规性校验
        validateParam(trialReq);
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(trialReq.getUid());
        String bank = trialReq.getBank();
        JSONObject dataJson = obtainDataService.obtainDate(trialReq.getBank(), ObtainTypeEnum.LOAN_TRIAL, trialReq);
        LendTrialBo lendTrialBo = LendTrialBo.builder()
                .trialDate(new Date())
                .channel(configs.getChannel().get(bank))
                .idCardNo(userApplyInfoResp.getIdentificationNo())
                .uid(trialReq.getUid())
                .loanAmount(trialReq.getAmount())
                .stageNo(trialReq.getStage())
                .uid(trialReq.getUid())
                .data(dataJson)
                .assetId(trialReq.getAssetId())
                .trialReq(trialReq)
                .build();
        String openId = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                .uid(trialReq.getUid())
                .bank(trialReq.getBank()).assetId(trialReq.getAssetId()).build());
        lendTrialBo.setBankAccountNo(openId);

        LendTrialResult resp = fundGatewayAdaptor.sendMsg(trialReq.getBank(), TransCodeEnum.LEND_TRIAL, JSONObject.toJSONString(lendTrialBo),
                LendTrialResult.class);
        if (resp == null || !Objects.equals(StatusEnum.SUCCESS, resp.getStatus())) {
            //sensorsDataService.sendLoanTrialFailedMsg(trialReq, resp);
            String retMsg = resp == null ? "" : resp.getRetMsg();
            if (resp != null && StringUtils.isNotBlank(resp.getRetCode()) && AMOUNT_ERROR_CODE.equals(resp.getRetCode())) {
                throw new CjjClientException(ErrorResponse.LEND_AMOUNT_ERROR_CODE, retMsg);
            }
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, retMsg);
        } else {
            List<StageOrderTrialResp.StagePlan> stagePlans = resp.getStagePlans();
            Integer totalAmount = stagePlans.stream().map(StageOrderTrialResp.StagePlan::getAmount).reduce((p1, p2) -> p1 + p2).orElse(0);
            //发送借款试算消息
            dockingProducer.sendLendTrialSuccessInfo(StageOrderTrialInfoBo.builder()
                    .uid(trialReq.getUid()) //用户uid
                    .bank(trialReq.getBank()) //资金方
                    .assetId(trialReq.getAssetId()) //资产包
                    .amount(trialReq.getAmount()) //借款金额
                    .totalStage(trialReq.getStage()) //总期数
                    .repayAmount(stagePlans.get(0).getAmount()) //月还款额
                    .build());
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(trialReq.getUid()).bank(trialReq.getBank())
                    .assetId(trialReq.getAssetId()).build());
            if (creditInfo == null) {
                return null;
            }
            JSONObject rateDataJson = new JSONObject();
            rateDataJson.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
            rateDataJson.put("certNo", creditInfo.getCertNo());
            rateDataJson.put(GwParamKeyConstant.UID, trialReq.getUid());
            List<GetAvailableStagesResp> availableStagesRespList = getResp(trialReq.getBank(), rateDataJson, TransCodeEnum.LEND_PARAM_QUERY);
            BigDecimal loanRate = new BigDecimal(availableStagesRespList.stream().filter(s -> s.getKey().equals(trialReq.getStage().toString())).map(GetAvailableStagesResp::getText).findFirst().orElse("0"));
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

        // 试算金额限制校验
        checkTrialAmount(trialReq);
    }

    /**
     * 校验是否超出试算限制金额
     *
     * @param trialReq 还款计划试算请求报文
     */
    private void checkTrialAmount(StageOrderTrialReq trialReq) {
        //校验最小试算金额
        if (trialReq.getAmount() < configs.getLendMinAmount()) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    "试算金额不能小于" + configs.getLendMinAmount() / 100);
        }
    }

    private List<GetAvailableStagesResp> getResp(String bank, JSONObject data, TransCodeEnum transCodeEnum) {
        FundLendParamResp lendParamResp = fundGatewayAdaptor.sendMsg(bank, transCodeEnum,
                JSONObject.toJSONString(data), FundLendParamResp.class);
        log.info("{}请求资方可用分期返回：{}", transCodeEnum.name(), JSON.toJSONString(lendParamResp));
        if (lendParamResp == null || !StatusEnum.SUCCESS.equals(lendParamResp.getStatus())) {
            return new ArrayList<>();
        }
        return lendParamResp.getAvailableStagesRespList();
    }
}
