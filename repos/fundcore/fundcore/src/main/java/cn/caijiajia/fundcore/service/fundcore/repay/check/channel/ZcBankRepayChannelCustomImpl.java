package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.util.DateUtils.date2LocalDate;

/**
 * 稠州银行，扣款渠道配置
 *
 * @author liuchenglong
 * @date 2022/01/05 上午11:11
 */
@Service
public class ZcBankRepayChannelCustomImpl implements IRepayChannelCustom {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FundConfigService fundConfigService;


    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(preRepayReq.getStagePlans());

        StagePlan stagePlan = stagePlans.get(0);
        // 切扣天数
        int gracePeriod = Optional.ofNullable(fundConfigService.getGracePeriod(stagePlan.getFund(), stagePlan.getAssetId())).orElse(0);
        // 应还款日
        LocalDate repayDate = date2LocalDate(stagePlan.getRepayDate());
        // 还款时间+切扣天数，切扣当天过后，开始切换为数禾扣款
        LocalDateTime lastRepayDateTime = LocalDateTime.of(repayDate.plusDays(gracePeriod), LocalTime.MAX);
        if (Objects.equals(Boolean.TRUE, stagePlan.getIsMargin())
                || LocalDateTime.now().isAfter(lastRepayDateTime)) {
            return RepayChannelEnum.PAYMENT;
        }

        return RepayChannelEnum.CZBANK;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.CZBANK;
    }
}