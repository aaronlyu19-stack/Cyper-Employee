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
public class XmgjbankRepayChannelCustom implements IRepayChannelCustom {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;
    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        Integer integer = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(preRepayReq.getBank())).orElse(0);
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(preRepayReq.getStagePlans());
        // 切换扣款渠道时间配置
        Integer switchChannelTime = (Integer)configs.getBankProperties().get(preRepayReq.getBank()).get("switchChannelTime");
        long marginCount = stagePlans.stream().filter(stagePlan ->
                DateUtils.addHour(DateUtils.addDay(stagePlan.getRepayDate(), integer), switchChannelTime).before(new Date())).count();
        //代偿后走payment
        if (preRepayReq.getStagePlans().size() == marginCount) {
            return RepayChannelEnum.PAYMENT;
        }
        //代偿前走XMGJBANK
        return RepayChannelEnum.XMGJBANK;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.XMGJBANK;
    }
}
