package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
@SupportBank(value = BankEnum.LANHAIBANK)
public class LanHaiBankRepayTrialService implements IRepayTrialService {
    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private CommonRepayTrialService commonRepayTrialService;

    /**
     * 通过资方接口试算提前结清的还款金额
     *
     * @param stageOrderNo 还呗订单号
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.STAGE_ORDER, stageOrder);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .loanNo(stageOrder.getLoanReceiptNo())//资方订单号
                .orderNo(stageOrderNo)//还呗订单号
                .settle(true)
                .uid(stageOrder.getUid())
                .dataJson(dataJson).build();
        log.info("资金方还款试算入参bank=[{}],repayTransBo=[{}]", stageOrder.getFund(), repayTransBo);
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        log.info("资金方还款试算结果bank=[{}],repayTrialResp=[{}]", stageOrder.getFund(), JSON.toJSONString(repayTrialResp));
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        return null;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.LANHAIBANK;
    }
}
