package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 锡商银行还款渠道
 *
 * @Author 胡彪
 * @Date 2020-05-27 14:05
 * @Version 1.0
 **/
@Service
public class XishbankRepayChannelCustom implements IRepayChannelCustom {

    @Autowired
    private Configs configs;

    @Autowired
    private StagePlanService stagePlanService;


    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        Integer integer = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(preRepayReq.getBank())).orElse(0);

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(preRepayReq.getStagePlans());

        long marginCount = stagePlans.stream().filter(stagePlan -> DateUtils.addDay(stagePlan.getRepayDate(), integer + 1).before(new Date())).count();
        //代偿的分期
        if (preRepayReq.getStagePlans().size() == marginCount) {
            return RepayChannelEnum.PAYMENT;
        }

        //对于单期还款金额少于应还金额的，payment扣款
        if (stagePlans.size() == 1 && stagePlans.get(0).getTotalAmount() > preRepayReq.getRepayTotal()) {
            return RepayChannelEnum.PAYMENT;
        }

        return RepayChannelEnum.XISHBANK;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.XISHBANK;
    }
}
