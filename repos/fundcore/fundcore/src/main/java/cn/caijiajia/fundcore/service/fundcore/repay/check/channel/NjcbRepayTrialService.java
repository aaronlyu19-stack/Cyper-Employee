package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.seed.CommonRecordService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用还款试算入口
 *
 * @author wangjingyuan
 * @date 2020-05-27 16:53
 */
@Slf4j
@Component
public class NjcbRepayTrialService {

    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Resource
    private CommonRecordService commonRecordService;
    @Resource
    private StagePlanService stagePlanService;
    @Resource
    private ObtainUserInfoService obtainUserInfoService;

    public Integer getRepayTrial(String stageOrderNo) {
        try {
            //查询订单号
            StageOrder stageOrder = commonRecordService.getStageOrder(stageOrderNo);
            return getTrialAmount(stageOrder);
        } catch (Exception e) {
            log.warn("FundStandOutCommRepayTrialService，试算异常:{}", stageOrderNo, e);
            throw null;
        }
    }


    /**
     * 获取提前结清金额
     *
     * @param stageOrder
     * @return
     */
    protected Integer getTrialAmount(StageOrder stageOrder) {
        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
        List<StagePlan> stagePlanList = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
        // 不要添加settle参数
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .resultMap(resultMap)
                .uid(stageOrder.getUid())
                .repayReq(RepayReq.builder().uid(stageOrder.getUid()).orderNo(stageOrder.getStageOrderNo()).cardNo(stageOrder.getLendCardNo()).build())
                .orderNo(stageOrder.getStageOrderNo())
                .loanNo(stageOrder.getLoanReceiptNo())
                .transSerial(stageOrder.getTransSerial())
                .stagePlans(stagePlanList)
                .settle(true)
                .build();
        JSONObject obtainData = obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo);
        obtainData = obtainData == null ? new JSONObject() : obtainData;
        obtainData.put(GwParamKeyConstant.STAGE_ORDER, stageOrder);
        if (repayTransBo.getDataJson() != null) {
            repayTransBo.getDataJson().putAll(obtainData);
        } else {
            repayTransBo.setDataJson(obtainData);
        }
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        repayTransBo.getDataJson().put("userApplyInfoResp", userApplyInfoResp);

        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
        if (repayTrialResp == null || repayTrialResp.getStatus() != StatusEnum.SUCCESS) {
            return null;
        }
        return repayTrialResp.getTrialAmount().intValue();
    }

}
