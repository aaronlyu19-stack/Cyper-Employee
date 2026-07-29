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

@Service
public class XishangRepayChannelCustom implements IRepayChannelCustom {

    @Autowired
    private Configs configs;

    @Autowired
    private StagePlanService stagePlanService;


    /**
     * 线下还款是否会调用preRepay，如果调用，如何区分线上线下扣款
     * ps：线下扣款渠道：payment
     * @param preRepayReq
     * @param resultMap
     * @return
     */
    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        Integer integer = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(preRepayReq.getBank())).orElse(0);

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(preRepayReq.getStagePlans());

        long marginCount = stagePlans.stream().filter(stagePlan -> DateUtils.addDay(stagePlan.getRepayDate(), integer ).before(new Date())).count();
        //代偿的分期
        if (preRepayReq.getStagePlans().size() == marginCount) {
            return RepayChannelEnum.PAYMENT;
        }

        return RepayChannelEnum.XISHANG;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.XISHANG;
    }
}
