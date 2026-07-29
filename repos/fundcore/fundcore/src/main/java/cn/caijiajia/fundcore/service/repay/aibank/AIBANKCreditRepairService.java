package cn.caijiajia.fundcore.service.repay.aibank;

import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.job.AIBANKCreditRepairBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 百信征信修复service
 *
 * @author huchen
 * @date 2025/06/18
 */
@Service
@Slf4j
public class AIBANKCreditRepairService {


    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private SequenceUtil sequenceUtil;

    /**
     * 执行征信修复
     *
     * @param creditRepairBos creditRepairBos
     */
    public void doCreditRepair(List<AIBANKCreditRepairBo> creditRepairBos) {
        creditRepairBos.forEach(creditRepairBo -> {
            try {
                String param = buildParam(creditRepairBo);
                RepayResult repayResult = fundGatewayAdaptor.sendMsg(BankEnum.AIBANK.name(),
                        TransCodeEnum.REPAY_APPLY, param, RepayResult.class);
                if (repayResult == null || !repayResult.getStatus().equals(StatusEnum.PROCESS)) {
                    log.info("百信征信修复失败！订单号：{}", creditRepairBo.getStageOrderNo());
                }
            } catch (Exception e) {
                log.warn("百信征信修复异常！", e);
            }
        });
    }

    /**
     * 构建网关请求参数
     *
     * @param creditRepairBo 信用修复bo
     * @return {@link String }
     */
    private String buildParam(AIBANKCreditRepairBo creditRepairBo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(creditRepairBo.getStageOrderNo());
        CardVo cardInfo = obtainCardService.getCardInfo(order.getLendCardNo());
        JSONObject param = new JSONObject();
        JSONObject data = new JSONObject();
        data.put(GwParamKeyConstant.REPAY_CARD_INFO, cardInfo);
        data.put(GwParamKeyConstant.STAGE_ORDER, order);
        param.put(GwParamKeyConstant.ORDER_NO, creditRepairBo.getStageOrderNo());
        param.put(GwParamKeyConstant.ASSET_ID, order.getAssetId());
        param.put(GwParamKeyConstant.REPAY_APPLY_NO, sequenceUtil.getSeqNo(BankEnum.AIBANK.name(), BizSupportEnum.REPAY));
        param.put(GwParamKeyConstant.REPAY_TRIAL_RESP, RepayTrialResp.builder().trialAmount(creditRepairBo.getAmount()).build());
        param.put(GwParamKeyConstant.STAGE_NO_LIST, creditRepairBo.getStageNoList());
        param.put(GwParamKeyConstant.BIZ_SERIAL, order.getBizSerial());
        param.put(GwParamKeyConstant.REPAY_CARD_INFO, cardInfo);
        param.put(GwParamKeyConstant.DATA_JSON, data);
        return param.toJSONString();
    }
}
