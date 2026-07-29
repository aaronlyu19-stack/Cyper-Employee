package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 通用调用资方试算金额
 *
 * @Author wangjingyuan
 * @Date 2019-12-02 16:57
 * @Version 1.0
 **/
@Slf4j
public abstract class CommonRepayTrialService implements IRepayTrialService {

    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 获取提前结清金额
     *
     * @param stageOrder
     * @return
     */
    protected Integer getTrialAmount(StageOrder stageOrder) {
        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
        // 不要添加settle参数
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .resultMap(resultMap)
                .uid(stageOrder.getUid())
                .repayReq(RepayReq.builder().uid(stageOrder.getUid()).orderNo(stageOrder.getStageOrderNo()).cardNo(stageOrder.getLendCardNo()).build())
                .orderNo(stageOrder.getStageOrderNo())
                .loanNo(stageOrder.getLoanReceiptNo())
                .transSerial(stageOrder.getTransSerial())
                .build();
        JSONObject obtainData = obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo);
        if (repayTransBo.getDataJson() != null) {
            repayTransBo.getDataJson().putAll(obtainData);
        } else {
            repayTransBo.setDataJson(obtainData);
        }
        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
        if (repayTrialResp == null || repayTrialResp.getStatus() != StatusEnum.SUCCESS) {
            return null;
        }
        return repayTrialResp.getTrialAmount().multiply(new BigDecimal(100)).setScale(0, BigDecimal.ROUND_DOWN).intValue();
    }
}
