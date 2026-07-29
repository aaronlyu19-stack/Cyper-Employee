package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.seed.CommonRecordService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * Created by wangzhiwei on 2019/9/6.
 */
@Component
public class FuqicebRepayTrialChannelCustom implements IRepayTrialService {
    @Resource
    private CommonRecordService commonRecordService;

    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;



    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = commonRecordService.getStageOrder(stageOrderNo);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .dataJson(JSONObject.parseObject(JSONObject.toJSONString(stageOrder)))
                .build();
        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
        return repayTrialResp.getTrialAmount().multiply(new BigDecimal(100)).setScale(0, BigDecimal.ROUND_DOWN).intValue();
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.FUQICEB;
    }
}
