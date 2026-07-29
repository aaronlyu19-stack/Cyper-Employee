package cn.caijiajia.fundcore.service.fundcore.credit.handler;

import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;

/**
 * 授信失败处理类
 * <p>
 * Created by huangshimin on 2024/1/31.
 */
@Slf4j
@Component
public class CreditSuccessHandler extends AbstractCreditInfoHandler {


    @Override
    public void handler(CreditContext context) {
        String lockKey = lockKey(context.getFund(), context.getUid());
        try {

            distributedLock.lock(lockKey);

            LendTransBo lendTransBo = context.getLendTransBo();
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(lendTransBo.getUid()).bank(lendTransBo.getBank())
                    .assetId(lendTransBo.getAssetId())
                    .shareGroup(lendTransBo.getShareGroup()).build());

            if (support(getCreditHandlerType(), creditInfo.getChannel(), creditInfo.getUid(), context.getAssetId())) {
                updateCreditToSuccess(creditInfo, lendTransBo.getLendProcess().getCreditResult());
            } else {
                creditInfoService.updateCreditInfoSuccess(lendTransBo.getLendProcess().getCreditResult(), lendTransBo);
            }

            try {
                insertCreditInfoSnapshot(creditInfo, context.getAssetId());
            } catch (Exception e) {
                log.warn("{}授信快照表处理失败", lendTransBo.getBizSerial(), e);
            }

        } catch (Exception e) {
            log.warn("授信成功处理器异常，等待重新处理", e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    private void updateCreditToSuccess(CreditInfo creditInfo, CreditApplyResult creditResultInfo) {
        if (!CreditStatusEnum.SUCCESS.toString().equals(creditInfo.getCreditStatus())) {
            CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
            updateInfo.setId(creditInfo.getId());
            updateInfo.setCreditStatus(CreditStatusEnum.SUCCESS.toString());
            updateInfo.setCreditNo(creditResultInfo.getCreditNo());

            if (BankEnum.FENQILEFUND.name().equals(creditInfo.getChannel())) {
                updateInfo.setCreditAt(new Date());
            }

            Optional.ofNullable(creditResultInfo.getAgent()).ifPresent(updateInfo::setUserType);
            Optional.ofNullable(creditResultInfo.getCertNo()).ifPresent(updateInfo::setCertNo);
            Optional.ofNullable(creditResultInfo.getInterestRate()).ifPresent(updateInfo::setFundInterestRate);
            updateInfo.setResponseInfo(JSONObject.toJSONString(creditResultInfo));
            updateInfo.setCreditAt(creditResultInfo.getCreditDate() == null ? new Date() : creditResultInfo.getCreditDate());
            // 授信授信账户张泰都设置默认正常
            updateInfo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());
            updateInfo.setCreditLimit(creditResultInfo.getLimitAmt());
            updateInfo.setCreditAvailableLimit(creditResultInfo.getLimitAmt());

            // 厦门国际会返剩余可用额度
            if (creditResultInfo.getAvailLimitAmt() != null && creditResultInfo.getAvailLimitAmt() > 0) {
                updateInfo.setCreditAvailableLimit(creditResultInfo.getAvailLimitAmt());
            }

            updateInfo.setRsv1(creditResultInfo.getApplyNo());
            updateInfo.setRsv2(creditResultInfo.getCreditEndDt() == null ? configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()) != null ?
                    DateUtils.dateToString(DateUtils.addDay(new Date(), configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()).intValue()), DateStyle.YYYY_MM_DD)
                    : null :
                    DateUtils.dateToString(creditResultInfo.getCreditEndDt(), DateStyle.YYYY_MM_DD));


            creditInfoService.updateByPrimaryKeySelective(updateInfo);

            saveCreditChangeLog(NotifyCreditChangeDto.builder()
                    .operationLogBizTypeEnum(OperationLogBizTypeEnum.CREDIT_APPLY)
                    .uid(creditInfo.getUid())
                    .bizSerial(creditInfo.getRsv3())
                    .creditStatus(creditInfo.getCreditStatus())
                    .bank(creditInfo.getChannel())
                    .id(creditInfo.getId())
                    .oldCreditInfo(creditInfo)
                    .build());
        }
    }


    @Override
    public String getCreditHandlerType() {
        return CreditHandlerType.CREDIT_SUCCESS.name();
    }
}
