package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FindRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FixRepayPlanReq;
import cn.caijiajia.bankgateway.common.resp.FindRepayPlanResp;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingDataFixService;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @desc ：修复还款渠道
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixActualAmountItemFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

    @Autowired
    private ClearingRepayQueryService clearingRepayQueryService;
    @Autowired
    private ClearingDataFixService clearingDataFixService;

    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {
        try {
            CommFixRepayPlanReq bizData = context.getBizData();

            FindRepayPlanReq findRepayPlanReq = new FindRepayPlanReq();
            findRepayPlanReq.setBank(bizData.getBank());
            findRepayPlanReq.setStageOrderNo(bizData.getStageOrderNo());
            findRepayPlanReq.setStageNo(Integer.parseInt(bizData.getStageNo()));
            FindRepayPlanResp repayPlanResp = clearingRepayQueryService.findRepayPlan(findRepayPlanReq);
            List<FindRepayPlanResp.FindRepayPlanBo> findRepayPlanBoList = repayPlanResp.getFindRepayPlanBoList();
            if (CollectionUtils.isEmpty(findRepayPlanBoList)) {
                log.info("FixRepayTimeRepayPlanFixer查询失败，bank:{}, stageOrderNo:{}, stageNo:{}", findRepayPlanReq.getBank(), findRepayPlanReq.getStageOrderNo(), findRepayPlanReq.getStageNo());
                return;
            }
            FindRepayPlanResp.FindRepayPlanBo findRepayPlanBo = findRepayPlanBoList.get(0);
            if (findRepayPlanBo.getActualRepaidPrincipal() == null) {
                log.warn("FixRepayTimeRepayPlanFixer,实还金额为空");
                return;
            }
            FixRepayPlanReq req = new FixRepayPlanReq();
            BeanUtils.copyProperties(findRepayPlanBo, req);

            req.setBank(findRepayPlanReq.getBank());
            req.setStageOrderNo(findRepayPlanReq.getStageOrderNo());

            String[] split = bizData.getExtraParams().split(",");
            Integer principal = getIntData(split, 0);
            Integer interest = getIntData(split, 1);

            req.setDuePrincipal(principal);
            req.setDueInterest(interest);
            req.setActualRepaidPrincipal(principal);
            req.setActualRepaidInterest(interest);
            clearingDataFixService.fixRepayPlan(req);
        } catch (Exception e) {
            log.warn("FixRepayTimeRepayPlanFixer错误", e);
        }

    }


    private static String getData(String[] dataStr, int index) {
        if (dataStr.length > index && !org.springframework.util.StringUtils.isEmpty(dataStr[index])) {
            return dataStr[index];
        }
        return null;
    }

    private static Integer getIntData(String[] dataStr, int index) {
        if (dataStr.length > index && !org.springframework.util.StringUtils.isEmpty(dataStr[index])) {
            return Integer.parseInt(dataStr[index]);
        }
        return null;
    }
    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_ACTUAL_AMOUNT_ITEM.equals(context.getFixRepayPlanScene());
    }
}
