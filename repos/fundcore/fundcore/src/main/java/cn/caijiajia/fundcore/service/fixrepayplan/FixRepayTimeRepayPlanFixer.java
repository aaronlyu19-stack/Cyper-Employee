package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FindRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FixRepayPlanReq;
import cn.caijiajia.bankgateway.common.resp.FindRepayPlanResp;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingDataFixService;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Optional;

/**
 * @desc ：修复还款渠道
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixRepayTimeRepayPlanFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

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
            String defaultStyle = DateStyle.YYYY_MM_DD_HH_MM_SS.getValue();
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
            if (StringUtils.isNotBlank(split[0])) {
                req.setFundRepaidTime(split[0]);
            }
            req.setActualLabel(Optional.ofNullable(getData(split, 1)).orElse(req.getActualLabel()));
            req.setDeductChannel(Optional.ofNullable(getData(split, 2)).orElse(req.getDeductChannel()));
            req.setBankAmount(Optional.ofNullable(getIntData(split, 3)).orElse(req.getBankAmount()));
            req.setShuheAmount(Optional.ofNullable(getIntData(split, 4)).orElse(req.getShuheAmount()));
            if (req.getFundStatus() != null && ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == req.getFundStatus().byteValue()) {
                req.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == req.getHbStatus() ? (int) ClearingRepayPlanStatusEnum.PART_REPAY.getCode() : req.getHbStatus());
            }
            if (StringUtils.isNotBlank(findRepayPlanBo.getFundRepaidTime()) && ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == req.getFundStatus().byteValue()) {
                if (DateUtils.stringToDate(findRepayPlanBo.getFundRepaidTime(), defaultStyle).after(DateUtils.stringToDate(req.getFundRepaidTime(),defaultStyle))) {
                    req.setFundRepaidTime(findRepayPlanBo.getFundRepaidTime());

                }
            }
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
        return FixRepayPlanScene.FIX_REPAY_TIME.equals(context.getFixRepayPlanScene());
    }
}
