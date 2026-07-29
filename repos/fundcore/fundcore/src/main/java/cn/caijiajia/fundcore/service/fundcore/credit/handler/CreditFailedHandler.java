package cn.caijiajia.fundcore.service.fundcore.credit.handler;

import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;

/**
 * 授信失败处理类
 *
 * Created by huangshimin on 2024/1/31.
 */
@Slf4j
@Component
public class CreditFailedHandler extends AbstractCreditInfoHandler {


    @Override
    public void handler(CreditContext context) {
        String lockKey = lockKey(context.getFund(), context.getUid());
        try {

            distributedLock.lock(lockKey);

            LendTransBo lendTransBo = context.getLendTransBo();

            if (StringUtils.isBlank(lendTransBo.getRejectPhase())) {
                lendTransBo.setRejectPhase(RejectPhaseEnum.CREDIT_FAILED_IN.name());
            }

            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(lendTransBo.getUid()).bank(lendTransBo.getBank())
                    .assetId(lendTransBo.getAssetId())
                    .shareGroup(lendTransBo.getShareGroup()).build());

            if (support(getCreditHandlerType(), context.getFund(), context.getUid(), context.getAssetId())) {
                updateCreditInfoToFail(creditInfo, lendTransBo.getLendProcess().getCreditResult(), lendTransBo);

            } else {
                creditInfoService.updateCreditInfoToFail(creditInfo, lendTransBo.getLendProcess().getCreditResult(), lendTransBo);
            }

            try {
                // 原始记录不是授信失败的，再落快照表
                if (creditInfo != null && !CreditStatusEnum.DENIED.toString().equals(creditInfo.getCreditStatus())) {
                    insertCreditInfoSnapshot(creditInfo, context.getAssetId());
                }
            } catch (Exception e) {
                log.warn("{}授信快照表处理失败", lendTransBo.getBizSerial(), e);
            }
        } catch (Exception e) {
            log.warn("授信失败处理器异常，等待重新处理", e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    public void updateCreditInfoToFail(CreditInfo creditInfo, CreditApplyResult result, LendTransBo lendTransBo) {
        if (creditInfo != null && !CreditStatusEnum.DENIED.toString().equals(creditInfo.getCreditStatus())) {
            updateCreditToFail(creditInfo, result, lendTransBo.getInsideReject(), lendTransBo.getRejectPhase());
        }
    }

    private void updateCreditToFail(CreditInfo creditInfo, CreditApplyResult result, boolean insideReject, String rejectPhase) {
        String failReason = StringUtils.isNotEmpty(result.getReason()) ? result.getReason() : result.getRetMsg();
        CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
        updateInfo.setId(creditInfo.getId());
        // isInsideReject为true为撞库拒绝，否则是资方拒绝
        updateInfo.setResponseInfo(commonService.buildReason(failReason, insideReject ? null : creditInfo.getChannel()));
        updateInfo.setCreditStatus(CreditStatusEnum.DENIED.toString());
        updateInfo.setCreditAt(new Date());
        updateInfo.setRejectPhase(rejectPhase);
        Optional.ofNullable(result.getAgent()).ifPresent(updateInfo::setUserType);
        Optional.ofNullable(result.getCreditNo()).ifPresent(updateInfo::setCreditNo);
        creditInfoService.updateByPrimaryKeySelective(updateInfo);

        saveCreditChangeLog(NotifyCreditChangeDto.builder()
                .operationLogBizTypeEnum(OperationLogBizTypeEnum.CREDIT_APPLY)
                .uid(creditInfo.getUid())
                .bizSerial(creditInfo.getRsv3())
                .creditStatus(CreditStatusEnum.DENIED.name())
                .bank(creditInfo.getChannel())
                .id(creditInfo.getId())
                .oldCreditInfo(creditInfo)
                .build());
    }



    @Override
    public String getCreditHandlerType() {
        return CreditHandlerType.CREDIT_FAILED.name();
    }
}
