package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.basis.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.basis.IBasisCheck;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static cn.caijiajia.fundcore.constant.CommonConstant.LEND_CARD_IS_REPAY_CARD;
import static cn.caijiajia.fundcore.enums.RepayCheckEnum.CHECK_DEFAULT_REPAY_CARD_NO;
import static cn.caijiajia.fundcore.enums.RepayCheckEnum.CHECK_REPAY_CARD_NO;
import static java.util.stream.Collectors.toList;

/**
 * @author huangshimin
 * @date 2024/3/22
 * <p>
 * 校验是否已经包含资方结清的期次
 * 放款卡需等于还款卡校验
 * 检验还款卡是否做过协议支付
 */
@Service
public class RepayCardCheck implements IBasisCheck {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private Configs configs;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ValidationLogService validationLogService;


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule) {

        // 放款卡需等于还款卡校验
        if (configs.getBankAssetidList().containsKey(LEND_CARD_IS_REPAY_CARD)
                && configs.getBankAssetidList().get(LEND_CARD_IS_REPAY_CARD).contains(repayTransBo.getBank())) {
            checkRepayCardIsLendCard(repayTransBo);
        }

        //  检验还款卡是否做过协议支付
        if (configs.getBankAssetidList().containsKey(CHECK_REPAY_CARD_NO.name())
                && configs.getBankAssetidList().get(CHECK_REPAY_CARD_NO.name()).contains(repayTransBo.getBank())) {
            checkRepayCardNo(repayTransBo.getRepayReq());
        }

        // 检验还款卡是否为默认还款卡
        if (configs.getBankAssetidList().containsKey(CHECK_DEFAULT_REPAY_CARD_NO.name())
                && configs.getBankAssetidList().get(CHECK_DEFAULT_REPAY_CARD_NO.name()).contains(repayTransBo.getBank())) {
            checkDefaultRepayCardNo(repayTransBo.getRepayReq());
        }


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

    /**
     * 检验还款卡是否做过协议签约
     *
     * @param repayReq
     */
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
     * 从validationLog获取默认还款卡
     *
     * @param uid
     * @return
     */
    private ValidationLog getDefaultCardInfo(String uid) {
        List<ValidationLog> validationLogs = validationLogService.getAllSuccessCardByUid(uid);
        if (CollectionUtils.isNotEmpty(validationLogs)) {
            return validationLogs.stream()
                    .filter(validationLog -> "DEFAULT".equals(validationLog.getStatusOriginal()))
                    .findFirst().orElse(validationLogs.get(0));
        }
        return null;
    }

    private boolean skipRepayCheck(RepayTransBo repayTransBo, RepayCheckContext context) {
        int minStage = repayTransBo.getStageNoList().stream().mapToInt(Integer::intValue).min().orElse(0);
        List<Integer> beforeStageNo = IntStream.range(1, minStage)
                .boxed()
                .collect(toList());
        // 存在小于当前还款期号的还款计划，且资方还款状态未PAY_OFF，认定为跳期还款
        return !beforeStageNo.isEmpty() && !stagePlanService.isStagePlanFundPayOff(context.getStageOrder().getStageOrderNo(), beforeStageNo);
    }

    private void checkRepayCardIsLendCard(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        String repayCardNo = repayReq.getCardNo();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());
        if (Objects.isNull(stageOrder) || !Objects.equals(repayCardNo, stageOrder.getLendCardNo())) {
            String errorMessage = String.format("卡%s不是放款卡，建议使用放款卡%s进行还款",
                    substringLast4(repayCardNo), substringLast4(stageOrder.getLendCardNo()));
            throw new CjjClientException(ErrorResponse.NOT_BIND_REPAY_CARD_CODE, errorMessage);
        }
    }

    private String substringLast4(String sourceString) {
        int subLength = 4;
        if (StringUtils.isBlank(sourceString) || sourceString.length() < subLength) {
            return sourceString;
        }
        return sourceString.substring(sourceString.length() - subLength);
    }

    @Override
    public BasisCheckType scene() {
        return BasisCheckType.REPAY_CARD_CHECK;
    }
}
