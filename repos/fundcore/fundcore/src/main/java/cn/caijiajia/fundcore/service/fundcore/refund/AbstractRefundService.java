package cn.caijiajia.fundcore.service.fundcore.refund;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.refund.RefundTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.repay.income.AbstractRepayService;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.text.ParseException;
import java.util.List;

@Slf4j
public abstract class AbstractRefundService extends AbstractRepayService implements RefundService {

    public void refund(IncomeNotify incomeNotify, RefundTransBo refundTransBo) {
        try {
            //更新还款计划表
            updateStagePlan(incomeNotify, refundTransBo);

            //退货入账
            recordRefundInfo(incomeNotify, refundTransBo);

            if (!refundTransBo.isHold()) {
                JSONObject dataJson = new JSONObject();
                dataJson.fluentPut("refundTransBo", refundTransBo);
                createRepayBizFlowTask(incomeNotify.getBank(), getStagePlans(incomeNotify, refundTransBo), getStageOrder(incomeNotify), incomeNotify.getBizSerial(), refundTransBo.isRefundAll(), dataJson);
            }
        } catch (Exception e) {
            log.warn("入账异常，{}", JSON.toJSONString(incomeNotify), e);
        }
    }

    @Override
    public void refund(IncomeNotify incomeNotify) {
        try {
            List<StagePlan> stagePlans = this.stagePlanService.getStagePlanByStageOrderNo(incomeNotify.getStageOrderNo());
            refund(incomeNotify, buildRefundTransBo(incomeNotify, stagePlans));
        } catch (Exception e) {
            log.warn("入账异常，{}", JSON.toJSONString(incomeNotify), e);
        }
    }


    protected StageOrder getStageOrder(IncomeNotify req) {
        return this.stageOrderService.getStageOrderByStageOrderNo(req.getStageOrderNo());
    }

    protected boolean isRefund(IncomeNotify req) {
        return TransType.REFUND.name().equals(req.getType());
    }


    /**
     * @param req
     * @return
     */
    protected boolean isRefundAll(IncomeNotify req) {
        JSONObject ext = JSONObject.parseObject(req.getExt());
        return isRefund(req) && null != ext && TransType.REFUND_ALL.name().equals(ext.getString("refundType"));
    }

    private RefundTransBo buildRefundTransBo(IncomeNotify req, List<StagePlan> stagePlans) throws ParseException {

        return RefundTransBo.builder()
                .stageOrderNo(req.getStageOrderNo())
                .isRefundAll(isRefundAll(req))
                .isHold(!isRefundAll(req))
                .holdDate(DateUtils.parseDate(JSONObject.parseObject(req.getExt()).getString("expectHoldTime")))
                .refundTime(DateUtils.parseDate(JSONObject.parseObject(req.getExt()).getString("refundTime")))
                .stagesOfPasteTag(getStageOfPasteTag(req, stagePlans, isRefundAll(req)))
                .build();
    }

    public abstract List<Integer> getStageOfPasteTag(IncomeNotify req, List<StagePlan> stagePlans, boolean isRefundAll);

    /**
     * 还款请求时修改分期计划
     * 退货请求只有以下一种情况修改，其余不修改，只记录translog，后续job拉起
     * ===划重点===
     * 部分退货，还款日发起退货，且当期资金状态为lending,客户账状态为payoff
     *
     * @param
     * @return
     */
    protected abstract void updateStagePlan(IncomeNotify incomeNotify, RefundTransBo refundTransBo);

    /**
     * 获取退货申请，发起业务流时需要结清的分期列表
     *
     * @param incomeNotify
     * @param refundTransBo
     * @return
     */
    protected abstract List<StagePlan> getStagePlans(IncomeNotify incomeNotify, RefundTransBo refundTransBo);


    /**
     * 记录退货的translog信息
     *
     * @param incomeNotify
     */
    protected abstract void recordRefundInfo(IncomeNotify incomeNotify, RefundTransBo refundTransBo);


}
