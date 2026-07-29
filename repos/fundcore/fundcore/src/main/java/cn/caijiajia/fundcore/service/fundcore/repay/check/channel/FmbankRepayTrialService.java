package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_ERROR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.REPAY_ERROR_MSG;

@Slf4j
@Service
@SupportBank(value = BankEnum.FMBANK, supportBanks = {BankEnum.CYCFC,BankEnum.FMXWDBANK})
public class FmbankRepayTrialService implements IRepayTrialService {
    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private CommonRepayTrialService commonRepayTrialService;

    @Autowired
    private ValidationLogService validationLogService;

    /**
     * 通过资方接口试算提前结清的还款金额
     *
     * @param stageOrderNo 还呗订单号
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        ValidationLog validationLog = validationLogService.querySuccessValidationLog(stageOrder.getUid(), stageOrder.getLendCardNo());
        //富民和富民小微贷试算取ValidationLog逻辑增强
        if(validationLog == null && (BankEnum.FMBANK.name().equals(stageOrder.getFund()) || BankEnum.FMXWDBANK.name().equals(stageOrder.getFund())) ){
            List<ValidationLog> validationLogList=validationLogService.queryValidationLogList(stageOrder.getUid(), stageOrder.getFund());
            Optional<ValidationLog> validationLogOptional=validationLogList.stream()
                    .filter(v -> v.getThirdPartyChannel() != null && StatusEnum.SUCCESS.name().equals(v.getStatus()))
                    .findAny();
            if(validationLogOptional.isPresent()) {
                validationLog = validationLogOptional.get();
            }
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.STAGE_ORDER, stageOrder);
        dataJson.put(GwParamKeyConstant.VALIDATION_LOG, validationLog);
        dataJson.put("repayType", "ADVANCE");
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .loanNo(stageOrder.getLoanReceiptNo())//资方订单号
                .orderNo(stageOrderNo)//还呗订单号
                .settle(true)
                .uid(stageOrder.getUid())
                .dataJson(dataJson).build();//授信信息
        log.info("资金方还款试算入参bank=[{}],repayTransBo=[{}]", stageOrder.getFund(), repayTransBo);
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        log.info("资金方还款试算结果bank=[{}],repayTrialResp=[{}]", stageOrder.getFund(), JSON.toJSONString(repayTrialResp));
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        String errorMessage = repayTrialResp != null && StringUtils.isNotBlank(repayTrialResp.getRetMsg())
                ? repayTrialResp.getRetMsg() : REPAY_ERROR_MSG;
        throw new CjjClientException(REPAY_ERROR_CODE, errorMessage);
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.FMBANK;
    }
}
