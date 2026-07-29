package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.CreditAccountResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.domain.ValidationLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.mapper.ValidationLogMapper;
import cn.caijiajia.fundcore.service.FirstLoanTagService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

/**
 * Created by zhanghao on 2019/10/29.
 */
@Service
public class SmyFundOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private ValidationLogMapper validationLogMapper;

    @Resource
    private RedisSerivce redisSerivce;

    @Autowired
    private FirstLoanTagService firstLoanTagService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public String getBank() {
        return BankEnum.SMYFUND.name();
    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getCreditResult).ifPresent(result -> {
            if (StatusEnum.SUCCESS == result.getStatus()) {
                CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                if (creditInfo != null) {
                    CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
                    updateInfo.setId(creditInfo.getId());
                    Optional.ofNullable(lendTransBo.getDataJson().get("idNo")).ifPresent(idNo -> updateInfo.setCertNo(idNo.toString()));
                    updateInfo.setCreditLimit(result.getLimitAmt());
                    updateInfo.setCreditAvailableLimit(result.getLimitAmt());
                    updateInfo.setCreditAt(result.getCreditDate());
                    updateInfo.setUserType(result.getAgent());
                    updateInfo.setFundInterestRate(result.getInterestRate());
                    updateInfo.setAccountStatus(result.getAccountStatus());
                    updateInfo.setChannel(getBank());
                    creditInfoService.updateByPrimaryKeySelective(updateInfo);
                }
            }
        });
    }

    /**
     * 绑卡成功后，将该卡设置为默认卡
     *
     * @param context
     */
    @Override
    public void doAfterBindCardSuccess(ProcessContext context) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        if (ValidationLogStatus.SUCCESS.toString().equals(vLog.getStatus())) {
            List<ValidationLog> otherSuccessCards = validationLogService.queryOtherSuccessCard(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
            if (CollectionUtils.isNotEmpty(otherSuccessCards)) {
                List<Long> ids = Lists.transform(otherSuccessCards, ValidationLog::getId);
                ValidationLogExample validationLogExample = new ValidationLogExample();
                validationLogExample.createCriteria().andIdIn(ids);
                ValidationLog updateLog = new ValidationLog();
                updateLog.setStatusOriginal("");
                validationLogMapper.updateByExampleSelective(updateLog, validationLogExample);
            }
        }
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        if (lendTransBo != null && lendTransBo.getLendForm() != null && StringUtils.isNotBlank(lendTransBo.getLendForm().getUid()) && StringUtils.isNotBlank(lendTransBo.getLendForm().getBank())) {
            LendForm lendForm = lendTransBo.getLendForm();
            String redisKey = lendForm.getUid() + "_" + lendForm.getBank();
            redisSerivce.delete(new String[]{redisKey});
            this.firstLoanTagService.pasteFirstLoanTag(lendForm.getBank(), lendForm.getUid(), lendForm.getStageOrderNo());
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, lendTransBo.getUid());
        dataJson.put(GwParamKeyConstant.CREDIT_NO, creditInfo.getRsv1());
        CreditAccountResult resp = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(dataJson), CreditAccountResult.class);
        if (resp != null && StatusEnum.SUCCESS == resp.getStatus()) {
            CreditInfoWithBLOBs creditInfoWithBLOBs = new CreditInfoWithBLOBs();
            creditInfoWithBLOBs.setCreditAvailableLimit(resp.getCreditAvailableAmount());
            creditInfoWithBLOBs.setCreditLimit(resp.getCreditLimitAmount());
            creditInfoWithBLOBs.setId(creditInfo.getId());
            creditInfoService.updateCreditInfoById(creditInfoWithBLOBs);
        }
    }
}
