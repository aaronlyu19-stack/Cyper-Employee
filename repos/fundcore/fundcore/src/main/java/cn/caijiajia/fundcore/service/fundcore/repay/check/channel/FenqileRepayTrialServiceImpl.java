package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 分期乐提前结算的还款试算接口实现
 *
 * @author wangyue
 */
@Slf4j
@Component(value = "fenqileRepayTrialService")
public class FenqileRepayTrialServiceImpl implements IRepayTrialService {

    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private CommonRepayTrialService commonRepayTrialService;

    @Resource
    private StagePlanService stagePlanService;

    /**
     * 通过资方接口试算提前结清的还款金额
     *
     * @param stageOrderNo 还呗订单号
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        String openId = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId()).build());

        // 计算剩余多少期数，用来结清试算使用    如果已经全部还款，则直接返回null
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        long stageNum = 0;
        if(CollectionUtils.isNotEmpty(stagePlanList)){
            stageNum = stagePlanList.stream().filter((e)-> StagePlanStatusEnum.LENDING.name().equals(e.getFundStatus())).count();
        }
        if(stageNum == 0){
            return null;
        }

        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .loanNo(stageOrder.getLoanReceiptNo())
                .orderNo(stageOrderNo)
                .bankAccountNo(openId)
                .totalStage(Integer.parseInt(Long.toString(stageNum)))
                .settle(true)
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
        return BankEnum.FENQILEFUND;
    }
}
