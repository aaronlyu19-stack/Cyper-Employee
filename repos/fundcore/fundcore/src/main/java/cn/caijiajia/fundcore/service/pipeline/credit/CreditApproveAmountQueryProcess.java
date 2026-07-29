package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.UserTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 查询用户可用额度
 */
@Component
@Slf4j
public class CreditApproveAmountQueryProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private LightAssetCreditService lightAssetCreditService;

    private static final String NEW_USER_TAG = "1146870";

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            //获取用户openId
            LendForm lendForm = lendTransBo.getLendForm();
            JSONObject dataJson = new JSONObject();

            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            log.info("查询用户额度，creditInfo = {}", JSON.toJSONString(creditInfo));
            dataJson.put(GwParamKeyConstant.CREDIT_INFO, JSON.toJSONString(creditInfo));

            AccountInfoResp accountInfoResp = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.LIMIT_QUERY,
                    JSON.toJSONString(dataJson), AccountInfoResp.class);

            CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
            updateInfo.setId(creditInfo.getId());
            if (accountInfoResp.getStatus() == StatusEnum.SUCCESS) {
                CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
                creditResult.setLimitAmt(accountInfoResp.getApproveAmount());
                creditResult.setAgent(creditResult.getAgent());
                lendTransBo.getLendProcess().setCreditResult(creditResult);
                //更新credit_info授信额度相关字段
                if (accountInfoResp.getAvailAmount() != null) {
                    updateInfo.setCreditAvailableLimit(accountInfoResp.getAvailAmount());
                    updateInfo.setCreditLimit(accountInfoResp.getApproveAmount());
                }
                Optional.ofNullable(accountInfoResp.getAccountStatus()).ifPresent(updateInfo::setAccountStatus);
                Optional.ofNullable(accountInfoResp.getFundInterestRate()).ifPresent(updateInfo::setFundInterestRate);
                Optional.ofNullable(accountInfoResp.getCreditEndDate()).ifPresent(creditEndDate -> {
                    try {
                        String date = DateUtils.dateToString(DateUtils.parseDate(creditEndDate), DateStyle.YYYY_MM_DD);
                        if (org.apache.commons.lang3.StringUtils.isNotEmpty(date)) {
                            updateInfo.setRsv2(date);
                        }
                    } catch (Exception e) {
                        log.warn("parse creditEndDate error", e);
                    }
                });
            }
            //更新agent字段
            Optional.ofNullable(accountInfoResp.getRespInfo()).ifPresent(respInfo -> updateInfo.setResponseInfo(respInfo));
            // 钱小乐授信额度超上限时盖帽处理
            if (BankEnum.BRQXL.name().equals(creditInfo.getChannel()) || BankEnum.BRFUND.name().equals(creditInfo.getChannel())) {
                String originResponseInfo = updateInfo.getResponseInfo();
                if (StringUtils.isBlank(originResponseInfo)) {
                    CreditInfoWithBLOBs originCreditInfo = creditInfoService.queryCreditInfoByIdWithBLOBs(creditInfo.getId());
                    originResponseInfo = originCreditInfo.getResponseInfo();
                }
                String updatedResponseInfo = creditInfoService.updateCreditLimitBeforeCapToResponseInfo(
                        creditInfo.getUid(),
                        creditInfo.getChannel(),
                        originResponseInfo,
                        accountInfoResp.getCreditLimitBeforeCap(),
                        accountInfoResp.getCreditAvailableLimitBeforeCap()
                );
                updateInfo.setResponseInfo(updatedResponseInfo);
            }

            updateInfo.setUserType(StringUtils.isNotBlank(accountInfoResp.getAgent()) && NEW_USER_TAG.equals(accountInfoResp.getAgent()) ? UserTypeEnum.OLD_USER.getCode() : UserTypeEnum.NEW_USER.getCode());
            creditInfoService.updateByPrimaryKeySelective(updateInfo);

            // 保存授信信息变更
            saveCreditChangeLog(
                    creditInfo.getUid(),
                    updateInfo.getCreditLimit(),
                    updateInfo.getCreditAvailableLimit(),
                    updateInfo.getAccountStatus(),
                    updateInfo.getFundInterestRate(),
                    updateInfo.getRsv2()
            );

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("查询用户额度异常", e);
        }
        return createPausedProcessResult("查询用户额度异常");
    }

    /**
     * 记录操作日志
     * @param uid 用户id
     * @param creditLimit 授信额度
     * @param availableCreditLimit 可用额度
     * @param accountStatus 账户状态
     * @param fundInterestRate 年利率
     * @param creditEffectiveDate 授信有效期
     */
    private void saveCreditChangeLog(String uid,
                                     Integer creditLimit,
                                     Integer availableCreditLimit,
                                     String accountStatus,
                                     BigDecimal fundInterestRate,
                                     String creditEffectiveDate
                                     ) {
        if (creditLimit != null) {
            lightAssetCreditService.saveLogAndNotify(
                    NotifyCreditChangeDto.builder()
                            .uid(uid)
                            .limit(creditLimit)
                            .availableLimit(availableCreditLimit)
                            .accountStatus(AccountStatusEnum.accountCode2Enum(accountStatus))
                            .fundInterestRate(fundInterestRate)
                            .creditEffectiveDate(creditEffectiveDate)
                            .build()
            );
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
