package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.AssetIdMap;
import static java.util.stream.Collectors.toList;

/**
 * 自定义中信消金扣款渠道
 *
 * @Author wangjingyuan
 * @Date 2020/11/24 11:27 上午
 * @Version 1.0
 **/
@Service
public class CiticcfcRepayChannelCustom implements IRepayChannelCustom {

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> checkResult) {
        List<String> orderNos = preRepayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStageOrderNo).collect(toList());
        String orderNo = orderNos.get(0);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        // CITICCFC_ZSPH资产包且未回购订单则执行资方扣款
        if (AssetIdMap.containsKey(stageOrder.getAssetId())//stageOrder.getAssetId().equalsIgnoreCase("CITICCFC_ZSPH")
                && !checkResult.containsKey(RepayCheckEnum.OVERDUE.toString())) {
            return RepayChannelEnum.CITICCFC;
        } else {
            return null;
        }
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.CITICCFC;
    }
}
