package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.configuration.SrcBankConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 上海农商还款渠道配置
 *
 **/
@Service
public class SrcbankRepayChannelCustom implements IRepayChannelCustom {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private SrcBankConfigs srcBankConfigs;

    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        String stageOrderNo = preRepayReq.getStagePlans().get(0).getStageOrderNo();
        if (isOldOrder(stageOrderNo)) {
            return RepayChannelEnum.PAYMENT;
        }
        return RepayChannelEnum.SRCBANK;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.SRCBANK;
    }

    private boolean isOldOrder(String orderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        return srcBankConfigs.getOldAssetId().contains(order.getAssetId());
    }
}
