package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.fundcore.service.pipeline.seed.CommonRecordService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

import static cn.caijiajia.fundcore.service.fundcore.repay.pre.impl.CommonPreRepayService.CLAIM_MARK;

/**
 * Created by wangzhiwei on 2019/8/29.
 */
@Component
public class FuqiRepayChannelCustom implements IRepayChannelCustom {

    @Resource
    private CommonRecordService commonRecordService;


    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        String orderNo = preRepayReq.getStagePlans().get(0).getStageOrderNo();
        StageOrder stageOrder = commonRecordService.getStageOrder(orderNo);
        if (CLAIM_MARK.equals(stageOrder.getLoanOrg())) {
            return RepayChannelEnum.PAYMENT;
        }
        return RepayChannelEnum.FUQILIANLIAN;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.FUQICBHB;
    }
}
