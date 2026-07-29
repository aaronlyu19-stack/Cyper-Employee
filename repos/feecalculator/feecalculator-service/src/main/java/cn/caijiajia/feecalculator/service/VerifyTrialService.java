package cn.caijiajia.feecalculator.service;

import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderCalculateReq;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderV1Req;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.domain.bo.context.VerifyTrialBo;
import cn.caijiajia.feecalculator.service.adjust.order.AdjustOrderCalculateService;
import cn.caijiajia.feecalculator.service.adjust.order.AdjustOrderV1Factory;
import cn.caijiajia.feecalculator.service.adjust.order.AdjustOrderV1Service;
import cn.caijiajia.feecalculator.service.rtngoodstrial.IRtnGoodsTrialService;
import cn.caijiajia.feecalculator.service.rtngoodstrial.RtnGoodsTrailInput;
import cn.caijiajia.feecalculator.service.v2.repaytrial.RepaymentTrialService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class VerifyTrialService {

    @Autowired
    private RepaymentTrialService repaymentTrialService;
    @Autowired
    private AdjustOrderCalculateService adjustOrderCalculateService;
    @Autowired
    private AdjustOrderV1Factory adjustOrderV1Factory;
    @Autowired
    private IRtnGoodsTrialService rtnGoodsTrialService;

    public void verify(VerifyTrialBo verifyTrialBo) {
        List<Object> respList = Lists.newArrayList();
        switch (verifyTrialBo.getTrialType()) {
            case SETTLE_REFUND_TRIAL:
                respList = verifyTrialBo.getParams().stream().map(e-> repaymentTrialService.refundTrial(
                    JSONObject.parseObject(e.toString(),RefundTrialReqV2.class))).collect(Collectors.toList());
                break;
            case ADJUST_RESERVE_TRIAL:
                respList = verifyTrialBo.getParams().stream().map(e -> {
                    AdjustOrderV1Req adjustOrderV1Req = JSONObject.parseObject(e.toString(), AdjustOrderV1Req.class);
                    AdjustOrderV1Service adjustOrderV1Service = adjustOrderV1Factory.getAdjustOrderV1Service(adjustOrderV1Req.getDirection());
                    return adjustOrderV1Service.adjust(
                            JSONObject.parseObject(e.toString(), AdjustOrderV1Req.class));
                }).collect(Collectors.toList());
                break;
            case ADJUST_ORDER_TRIAL:
                respList = verifyTrialBo.getParams().stream().map(e -> adjustOrderCalculateService.adjustOrderCalculate(
                        JSONObject.parseObject(e.toString(), AdjustOrderCalculateReq.class))).collect(Collectors.toList());
                break;
            case RTN_GOODS_TRIAL:
                respList = verifyTrialBo.getParams().stream().map(e-> rtnGoodsTrialService.rtnGoodsTrial(
                        JSONObject.parseObject(e.toString(),RtnGoodsTrailInput.class))).collect(Collectors.toList());
                break;
            default:
        }
        log.info("job验证响应：{}", JSONObject.toJSONString(respList));
    }

}
