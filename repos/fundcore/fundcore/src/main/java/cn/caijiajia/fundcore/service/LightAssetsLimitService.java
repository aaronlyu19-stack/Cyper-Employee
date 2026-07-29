package cn.caijiajia.fundcore.service;


import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.FunctionGraySwitchKeyEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.BankCreditLimitQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FunctionGraySwitchUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 轻资产额度恢复
 */
@Slf4j
@Service
public class LightAssetsLimitService {


    @Autowired
    private LightAssetCreditService lightAssetCreditService;

    @Autowired
    @Lazy
    private CreditInfoService creditInfoService;

    @Autowired
    protected Configs configs;

    @Autowired
    private BankCreditLimitQueryService bankCreditLimitQueryService;

    /**
     * 额度写入
     */
    public void limitSubmit(StageOrder stageOrder) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        if (creditInfo == null || !CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            return;
        }

        // 支持的资方配置开关，配置了就走下面，默认false
        if (FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.LIGHT_ASSET_SYNC_FUND_CREDIT_LIMIT, stageOrder.getFund(), configs.getFunGrayConfig())) {
            AccountInfoResp accountInfoResp = bankCreditLimitQueryService.getAccountInfo(creditInfo);
            if (Objects.nonNull(accountInfoResp)) {
                CreditInfoWithBLOBs creditInfoWithBLOBs = new CreditInfoWithBLOBs();
                creditInfoWithBLOBs.setId(creditInfo.getId());
                creditInfoWithBLOBs.setCreditLimit(accountInfoResp.getApproveAmount());
                creditInfoWithBLOBs.setCreditAvailableLimit(accountInfoResp.getAvailAmount());
                creditInfoWithBLOBs.setAccountStatus(accountInfoResp.getAccountStatus());
                creditInfoWithBLOBs.setRsv2(accountInfoResp.getCreditEndDate());
                creditInfoWithBLOBs.setFundInterestRate(accountInfoResp.getFundInterestRate());
                // 钱小乐授信额度超上限时盖帽处理
                if (BankEnum.BRQXL.name().equals(creditInfo.getChannel()) || BankEnum.BRFUND.name().equals(creditInfo.getChannel())) {
                    CreditInfoWithBLOBs originCreditInfo = creditInfoService.queryCreditInfoByIdWithBLOBs(creditInfo.getId());
                    String updatedResponseInfo = creditInfoService.updateCreditLimitBeforeCapToResponseInfo(
                            creditInfo.getUid(),
                            creditInfo.getChannel(),
                            originCreditInfo.getResponseInfo(),
                            accountInfoResp.getCreditLimitBeforeCap(),
                            accountInfoResp.getCreditAvailableLimitBeforeCap()
                    );
                    creditInfoWithBLOBs.setResponseInfo(updatedResponseInfo);
                }

                creditInfoService.updateCreditInfoByBo(creditInfoWithBLOBs);

                try {
                    //年化利率有更新，记录操作日志
                    lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder().uid(creditInfo.getUid())
                            .bank(stageOrder.getFund())
                            .limit(creditInfoWithBLOBs.getCreditLimit())
                            .availableLimit(creditInfoWithBLOBs.getCreditAvailableLimit())
                            .accountStatus(creditInfo.getAccountStatus().equals(creditInfoWithBLOBs.getAccountStatus()) ? null : AccountStatusEnum.accountStatus2Enum(creditInfoWithBLOBs.getAccountStatus()))
                            .fundInterestRate(accountInfoResp.getFundInterestRate() == null || creditInfo.getFundInterestRate().compareTo(accountInfoResp.getFundInterestRate()) == 0 ? null : accountInfoResp.getFundInterestRate())
                            .shareGroup(creditInfo.getShareGroup())
                            .expireDate(DateUtils.stringToDate(creditInfoWithBLOBs.getRsv2(), DateStyle.YYYY_MM_DD)).build());
                } catch (Exception e) {
                    log.warn("{}更新年化利率异常", stageOrder.getUid(), e);
                }

            }
        } else {
            lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder().uid(creditInfo.getUid()).bank(stageOrder.getFund()).limit(creditInfo.getCreditLimit()).availableLimit(creditInfo.getCreditAvailableLimit()).build());
        }

    }

}
