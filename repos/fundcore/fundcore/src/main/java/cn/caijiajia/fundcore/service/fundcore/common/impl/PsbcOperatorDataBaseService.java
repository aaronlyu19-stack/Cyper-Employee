package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.credit.CreditChangeDto;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.domain.ValidationLogExample;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.mapper.ValidationLogMapper;
import cn.caijiajia.fundcore.service.FirstLoanTagService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Created by zhanghao on 2019/10/29.
 */
@Service
public class PsbcOperatorDataBaseService extends OperatorDataBaseAdapter {
    @Autowired
    private ValidationLogMapper validationLogMapper;

    @Resource
    private RedisSerivce redisSerivce;

    @Autowired
    private FirstLoanTagService firstLoanTagService;

    @Autowired
    private LightAssetCreditService lightAssetCreditService;

    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;

    @Override
    public String getBank() {
        return BankEnum.PSBCXJ.name();
    }

    @Override
    public void doAfterCheckImageFail(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        CreditApplyResult creditApplyResult = CreditApplyResult.builder().status(StatusEnum.FAIL).reason("用户的影像不存在").build();
        if (lendTransBo.getLendProcess() == null) {
            lendTransBo.setLendProcess(LendProcessParam.builder().creditResult(creditApplyResult).build());
        } else {
            lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
        }
        lendTransBo.setInsideReject(true);
        creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_FAILED).handler(CreditContext.builder()
                .fund(lendTransBo.getBank()).uid(lendTransBo.getUid()).assetId(lendTransBo.getAssetId()).lendTransBo(lendTransBo).build());
    }

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getCreditResult).ifPresent(result -> {
            if (StatusEnum.SUCCESS == result.getStatus()) {
                JSONObject respJson = result.getRespJson();
                CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                if (creditInfo != null) {
                    CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
                    updateInfo.setId(creditInfo.getId());
                    Optional.ofNullable(lendTransBo.getDataJson().get("idNo")).ifPresent(idNo -> updateInfo.setCertNo(idNo.toString()));
                    updateInfo.setBankAccountNo(respJson.get("openId").toString());
                    Optional.ofNullable(result.getLimitAmt()).ifPresent(creditLimit -> updateInfo.setCreditLimit(creditLimit));
                    Optional.ofNullable(result.getLimitAmt()).ifPresent(creditLimit -> updateInfo.setCreditAvailableLimit(creditLimit));
                    updateInfo.setResponseInfo(JSONObject.toJSONString(result));
                    Optional.ofNullable(result.getCreditEndDt()).ifPresent(creditEndDt ->
                            updateInfo.setRsv2(DateUtils.dateToString(creditEndDt, DateStyle.YYYY_MM_DD)));
                    Optional.ofNullable(result.getCreditDate()).ifPresent(creditDate -> updateInfo.setCreditAt(creditDate));
                    updateInfo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());
                    Optional.ofNullable(respJson.getJSONObject("rateList")).ifPresent(rateList -> updateInfo.setFundInterestRate(new BigDecimal(rateList.getString("12"))));
                    creditInfoService.updateByPrimaryKeySelective(updateInfo);

                    saveCreditChangeLog(updateInfo.getUid(), updateInfo.getCreditLimit(), AccountStatusEnum.NORMAL,updateInfo.getCreditAvailableLimit());

                    saveRateLog(updateInfo.getUid(), updateInfo.getFundInterestRate());
                }
            }
        });
    }

    /**
     * 记录操作日志
     *
     * @param uid
     * @param creditLimit
     */
    private void saveCreditChangeLog(String uid, Integer creditLimit, AccountStatusEnum accountStatus,Integer vaildLimit) {
        if (creditLimit != null) {
            lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder().uid(uid).accountStatus(accountStatus).limit(creditLimit).availableLimit(vaildLimit).build());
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
    }
}
