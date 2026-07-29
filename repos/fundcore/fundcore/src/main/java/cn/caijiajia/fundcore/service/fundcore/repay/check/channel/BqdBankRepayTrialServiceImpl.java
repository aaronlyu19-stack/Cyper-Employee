package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 青岛银行新系统  提前结清试算接口实现类
 *
 * @author wangyue
 */
@Slf4j
@Component(value = "bqdBankRepayTrialService")
public class BqdBankRepayTrialServiceImpl implements IRepayTrialService {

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
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .loanNo(stageOrder.getLoanReceiptNo())
                .orderNo(stageOrderNo)
                //青岛银行传bizSerial来还款试算
                .bizSerial(stageOrder.getBizSerial())
                .uid(stageOrder.getUid()).build();
        log.info("资金方bank=[{}]还款试算入参repayTransBo=[{}]", stageOrder.getFund(), repayTransBo);

        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        log.info("资金方bank=[{}]还款试算结果repayTrialResp=[{}]", stageOrder.getFund(), JSONObject.toJSONString(repayTrialResp));
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        return null;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.BQDBANK;
    }
}
