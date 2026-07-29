package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.enums.RepayCheckEnum.*;

/**
 * 检查还款卡是否在资方做过协议支付，若未做协议支付抛出异常
 */
@Slf4j
@Service
public class CheckBindRepayCardService implements ICommonRepayCheckServiceV2 {
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans,
                           List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        //富民改造,同步协议号,无需走资方绑卡
        if(BankEnum.FMBANK.name().equals(bank) || BankEnum.FMXWDBANK.name().equals(bank)){
            return;
        }
        checkCardNo(repayReq, checkItems);

        if (repayReq != null && checkItems.contains(RepayCheckEnum.IS_BIND_REPAY_CARD.toString())) {
            ValidationLog validationLog = validationLogService.querySuccessCardInfo(repayReq.getUid(), repayReq.getCardNo());
            if (validationLog == null) {
                log.info("uid:{},还款卡:{}, 未绑此还款卡！", repayReq.getUid(), repayReq.getCardNo());
                throw CommonExceptionFactory.NOT_BIND_REPAY_CARD_EXCEPTION;
            }
        }
    }

    private void checkCardNo(RepayReq repayReq, List<String> checkItems) {
        if (Objects.isNull(repayReq)) {
            return;
        }
        // 线下还款不校验还款卡，默认通过
        boolean isOffRepay = RepayTypeEnum.OFFLINE.equals(repayReq.getRepayTypeEnum());
        if (isOffRepay) {
            return;
        }
        if (CollectionUtils.isEmpty(checkItems)) {
            // 无还款卡检验配置，不做校验，默认通过
            return;
        }
        if (checkItems.contains(CHECK_REPAY_CARD_NO.name())) {
            // 检验还款卡是否做过协议支付
            checkRepayCardNo(repayReq);
        }
        if (checkItems.contains(CHECK_DEFAULT_REPAY_CARD_NO.name())) {
            // 检验还款卡是否为默认还款卡
            checkDefaultRepayCardNo(repayReq);
        }
        if (checkItems.contains(CHECK_REPAY_CARD_IS_LEND_CARD.name())) {
            // 检验还款卡是否为放款卡
            checkRepayCardIsLendCard(repayReq);
        }
    }

    private void checkRepayCardNo(RepayReq repayReq) {
        String repayCardNo = repayReq.getCardNo();
        String uid = repayReq.getUid();
        ValidationLog validationLog = validationLogService.querySuccessValidationLog(uid, repayCardNo);
        if (Objects.nonNull(validationLog)) {
            // 还款卡已绑定，校验通过
            return;
        }
        // 截取还款卡号后四位
        String errorMessage = String.format("卡%s未做过协议支付", substringLast4(repayCardNo));
        // 存在已绑定的还款卡，拼接建议信息
        ValidationLog defaultCardInfo = getDefaultCardInfo(uid);
        if (Objects.nonNull(defaultCardInfo) && StringUtils.isNotBlank(defaultCardInfo.getCardNo())) {
            errorMessage = errorMessage + String.format(",建议使用卡%s进行还款", substringLast4(defaultCardInfo.getCardNo()));
        }
        throw new CjjClientException(ErrorResponse.NOT_BIND_REPAY_CARD_CODE, errorMessage);
    }

    /**
     * 1.还款卡是默认卡，校验通过
     * 2.当前用户没有默认卡，还款卡是最新绑定的卡，校验通过
     * 3.其他，校验不通过
     *
     * @param repayReq 还款请求参数
     */
    private void checkDefaultRepayCardNo(RepayReq repayReq) {
        String repayCardNo = repayReq.getCardNo();
        List<ValidationLog> allSuccessfulLogs = validationLogService.getAllSuccessCardByUid(repayReq.getUid());
        // 更新时间 降序
        allSuccessfulLogs = allSuccessfulLogs.stream()
                .sorted(Comparator.comparing(ValidationLog::getUpdatedAt, Comparator.reverseOrder()))
                .collect(Collectors.toList());

        // ======================= 1.还款卡是默认卡，校验通过 =======================
        ValidationLog foundDefaultLog = allSuccessfulLogs.stream()
                .filter(v -> Objects.equals("DEFAULT", v.getStatusOriginal())
                        && Objects.equals(v.getCardNo(), repayCardNo))
                .findFirst().orElse(null);
        if (Objects.nonNull(foundDefaultLog)) {
            return;
        }
        // =========== 2.当前用户没有默认卡，还款卡是最新绑定的卡，校验通过 ==============
        ValidationLog oneDefaultLog = allSuccessfulLogs.stream()
                .filter(v -> Objects.equals("DEFAULT", v.getStatusOriginal()))
                .findFirst().orElse(null);
        ValidationLog lastValidationLog = CollectionUtils.isEmpty(allSuccessfulLogs) ? null : allSuccessfulLogs.get(0);
        if (Objects.isNull(oneDefaultLog) && Objects.nonNull(lastValidationLog)
                && Objects.equals(repayCardNo, lastValidationLog.getCardNo())) {
            return;
        }

        // ======================= 3.还款卡校验不通过 =================================
        // 当前还款卡是否绑定过
        boolean cardNoHasSuccessLog = allSuccessfulLogs.stream().anyMatch(v -> Objects.equals(v.getCardNo(), repayCardNo));
        String msgPrefix = cardNoHasSuccessLog ? "卡%s不是默认还款卡" : "卡%s未做过协议支付";
        // 截取还款卡号后四位
        String errorMessage = String.format(msgPrefix, substringLast4(repayCardNo));
        // 拼接建议信息，有默认卡拼接默认卡；没有默认卡，拼接最新一次绑定的卡
        ValidationLog usableLog = Objects.nonNull(oneDefaultLog) ? oneDefaultLog : lastValidationLog;
        if (Objects.nonNull(usableLog) && StringUtils.isNotBlank(usableLog.getCardNo())) {
            errorMessage = errorMessage + String.format(",建议使用卡%s进行还款", substringLast4(usableLog.getCardNo()));
        }
        throw new CjjClientException(ErrorResponse.NOT_BIND_REPAY_CARD_CODE, errorMessage);
    }

    private String substringLast4(String sourceString) {
        int subLength = 4;
        if (StringUtils.isBlank(sourceString) || sourceString.length() < subLength) {
            return sourceString;
        }
        return sourceString.substring(sourceString.length() - subLength);
    }

    private ValidationLog getDefaultCardInfo(String uid) {
        List<ValidationLog> validationLogs = validationLogService.getAllSuccessCardByUid(uid);
        if (CollectionUtils.isNotEmpty(validationLogs)) {
            return validationLogs.stream()
                    .filter(validationLog -> "DEFAULT".equals(validationLog.getStatusOriginal()))
                    .findFirst().orElse(validationLogs.get(0));
        }
        return null;
    }

    /**
     * 检验还款卡是否为放款卡
     *
     * @param repayReq 还款请求参数
     */
    private void checkRepayCardIsLendCard(RepayReq repayReq) {
        String repayCardNo = repayReq.getCardNo();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());
        if (Objects.isNull(stageOrder) || !Objects.equals(repayCardNo, stageOrder.getLendCardNo())) {
            String errorMessage = String.format("卡%s不是放款卡，建议使用放款卡%s进行还款",
                    substringLast4(repayCardNo), substringLast4(stageOrder.getLendCardNo()));
            throw new CjjClientException(ErrorResponse.NOT_BIND_REPAY_CARD_CODE, errorMessage);
        }
    }
}
