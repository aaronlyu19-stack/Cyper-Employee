package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 青岛银行新系统还款渠道
 *
 * @author wangyue
 */
@Slf4j
@Service
public class BqdBankRepayChannelCustom implements IRepayChannelCustom {
    @Resource
    private Configs configs;

    @Resource
    private StagePlanService stagePlanService;

    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        log.info("BqdBankRepayChannelCustom#getRepayChannel#preRepayReq=[{}] resultMap=[{}]", JSONObject.toJSONString(preRepayReq), JSONObject.toJSONString(resultMap));
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(preRepayReq.getStagePlans());

        // 代偿订单，直接走payment
        Integer repayGracePeriod = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(preRepayReq.getBank())).orElse(0);
        long marginPlanCount = stagePlans.stream().filter(stagePlan -> DateUtils.addDay(stagePlan.getRepayDate(), repayGracePeriod + 1).before(new Date()) && Boolean.TRUE.equals(stagePlan.getIsMargin())).count();
        log.info("BqdBankRepayChannelCustom#getRepayChannel#stagePlans=[{}] repayGracePeriod=[{}] marginPlanCount=[{}]", JSONObject.toJSONString(stagePlans), repayGracePeriod, marginPlanCount);
        if (preRepayReq.getStagePlans().size() == marginPlanCount) {
            return RepayChannelEnum.PAYMENT;
        }
        return RepayChannelEnum.BQDBANK;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.BQDBANK;
    }
}
