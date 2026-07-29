package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 西安银行，扣款渠道配置
 * Created by huangshimin on 2020-09-04.
 */
@Component
public class XianbankRepayChannelCustom implements IRepayChannelCustom {

    @Autowired
    private Configs configs;

    @Autowired
    private StagePlanService stagePlanService;


    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        // 获取宽限期
        Integer integer = configs.getFundcoreRepayGracePeriod().get(preRepayReq.getBank());

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(preRepayReq.getStagePlans());

        StagePlan stagePlan = stagePlans.get(0);
        // 应还款日
        Date repayDate = stagePlan.getRepayDate();
        // 宽限期最后一天
        Date lastRepayDate = new DateTime(repayDate).plusDays(integer).toDate();
        DateTime now = DateTime.now();

        // 切换扣款时间配置
        Integer switchChannelTime = (Integer)configs.getBankProperties().get(preRepayReq.getBank()).get("switchChannelTime");

        // 当前时间是宽限期的最后一天，并且当时时间在0点之后，切换为数禾扣款
        boolean flag = DateUtils.compareDate(new Date(), lastRepayDate) == 0 && now.getHourOfDay() >= switchChannelTime;

        if ((stagePlan.getIsMargin() != null && stagePlan.getIsMargin()) || flag || DateUtils.compareDate(new Date(), lastRepayDate) > 0) {
            return RepayChannelEnum.PAYMENT;
        }

        return RepayChannelEnum.XIANBANK;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.XIANBANK;
    }
}
