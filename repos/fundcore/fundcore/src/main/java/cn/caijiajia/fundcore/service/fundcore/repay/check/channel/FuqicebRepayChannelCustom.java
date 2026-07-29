package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.fundcore.service.pipeline.seed.CommonRecordService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Strings;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 福琪光大还款渠道判断
 *
 * @Author wangjingyuan
 * @Date 2019-09-24 14:05
 * @Version 1.0
 **/
@Service
public class FuqicebRepayChannelCustom implements IRepayChannelCustom {

    @Resource
    private CommonRecordService commonRecordService;

    /**
     * 判断获取福琪光大的支付渠道
     *
     * @param preRepayReq
     * @param resultMap
     * @return
     */
    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        String orderNo = preRepayReq.getStagePlans().get(0).getStageOrderNo();
        StageOrder stageOrder = commonRecordService.getStageOrder(orderNo);
        // 如果已回购则通过payment扣款
        if (!Strings.isNullOrEmpty(stageOrder.getLoanOrg())) {
            return RepayChannelEnum.PAYMENT;
        }
        return RepayChannelEnum.FUQILIANLIAN;
    }

    /**
     * 资方-福琪光大
     *
     * @return
     */
    @Override
    public BankEnum getBank() {
        return BankEnum.FUQICEB;
    }
}
