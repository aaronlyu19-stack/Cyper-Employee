package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static cn.caijiajia.fundcore.util.DateUtils.date2LocalDate;

/**
 * 标准流程-提前还款hold账，重新推送信息流
 *
 * @author liuchenglong
 * @date 2022/01/04 下午3:13
 */
@Slf4j
@Service
public class FundStandardOfflineRepayService extends LimitQueryService {


    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private FundStandardRepayPushService fundStandardRepayPushService;

    @Override
    public Integer getCount(Date date) {
        return stagePlanService.countByExample(createStagePlanExample(date));
    }

    public void execute(Date date) {
        execute0(date);
    }


    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        stagePlanExample.setOrderByClause("id limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
        for (StagePlan stagePlan : stagePlans) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
            if (Objects.equals(StagePlanStatusEnum.PAY_OFF.toString(), stageOrder.getHbStatus())) {
                continue;
            }
            fundStandardRepayPushService.pushOfflineRepay(stagePlan, stageOrder);
        }
    }

    @Override
    public Integer limit() {
        return 500;
    }

    private StagePlanExample createStagePlanExample(Date date) {
        Date realDate = new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateEqualTo(realDate)
                .andHbRepaidTimeLessThan(realDate)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andHbPreStatusEqualTo(RepayCheckEnum.REPAY_ADVANCE.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private BankEnum getBankEnum(String bank) {
        for (BankEnum bankEnum : BankEnum.values()) {
            if (Objects.equals(bank, bankEnum.name())) {
                return bankEnum;
            }
        }
        throw new CjjClientException(ErrorResponse.NO_SUPPORT_CODE, "资方信息不明确");
    }


    private boolean isMarginNotToPush(StagePlan stagePlan) {
        if (Objects.equals(Boolean.TRUE, stagePlan.getIsMargin())) {
            // 已设置代偿，直接返回
            return true;
        }
        String bank = stagePlan.getFund();
        RepayRule repayRule = fundConfigService.getRepayRuleConfig(bank, bank);
        // 是否代偿
        boolean isMargin = Optional.ofNullable(repayRule).map(RepayRule::getCompensatory).orElse(false);
        if (!isMargin) {
            // 没有设置代偿，需要推送
            return false;
        }
        // 应还款日
        LocalDate repayDate = date2LocalDate(stagePlan.getRepayDate());
        // 获取切扣天数
        int gracePeriod = Optional.ofNullable(repayRule.getGracePeriod()).orElse(0);
        // 还款时间+切扣天数，切扣当天过后，开始切换为数禾扣款
        LocalDateTime lastRepayDateTime = LocalDateTime.of(repayDate.plusDays(gracePeriod), LocalTime.MAX);
        // 代偿，无需通知资方
        return LocalDateTime.now().isAfter(lastRepayDateTime);
    }


}
