package cn.caijiajia.fundcore.service.fundcore.clearing.query;

import cn.caijiajia.bankgateway.common.req.FindRepayPlanReq;
import cn.caijiajia.bankgateway.common.resp.FindRepayPlanResp;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.CommonRespCode;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import java.util.Date;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.LocalDate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2022/5/10
 * @desc 二清 查询服务
 **/
@Component
public class ClearingRepayQueryService {

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private StageOrderService stageOrderService;

    public FindRepayPlanResp findRepayPlan(FindRepayPlanReq req) {
        FindRepayPlanResp repayPlanResp = new FindRepayPlanResp();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getStageOrderNo());
        if (stageOrder == null) {
            repayPlanResp.setCode(CommonRespCode.NOT_EXIST.getCode());
            repayPlanResp.setMsg("该订单不存在");
            return repayPlanResp;
        }
        List<RepayPlanItemBo> repayPlanItemBoList = new ArrayList<>();
        if (req.getStageNo() == null) {
            repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        } else {
            repayPlanItemBoList.add(repayPlanService.getRepayPlan(stageOrder.getId().longValue(), req.getStageNo()));
        }
        if (CollectionUtils.isEmpty(repayPlanItemBoList)) {
            repayPlanResp.setCode(CommonRespCode.NOT_EXIST.getCode());
            repayPlanResp.setMsg("未获取对应的还款计划");
            return repayPlanResp;
        }
        repayPlanResp.setBank(stageOrder.getFund());
        repayPlanResp.setStageOrderNo(stageOrder.getStageOrderNo());
        repayPlanResp.setFindRepayPlanBoList(repayPlanItemBoList.stream().map(bo -> {
            FindRepayPlanResp.FindRepayPlanBo findRepayPlanBo = new FindRepayPlanResp.FindRepayPlanBo();
            BeanUtils.copyProperties(bo, findRepayPlanBo);
            ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(bo.getExtraComponent());
            findRepayPlanBo.setShuheAmount(clearingExtraComponentBo.getShuheAmount());
            findRepayPlanBo.setBankAmount(clearingExtraComponentBo.getBankAmount());
            findRepayPlanBo.setDeductChannel(clearingExtraComponentBo.getDeductChannel());
            findRepayPlanBo.setAgreedRepayDate(DateUtils.dateToString(bo.getAgreedRepayDate(), DateStyle.YYYY_MM_DD.getValue()));
            findRepayPlanBo.setHbStatus(bo.getHbStatus().intValue());
            findRepayPlanBo.setFundStatus(bo.getFundStatus().intValue());
            findRepayPlanBo.setAheadStatus(Optional.ofNullable(bo.getAheadStatus()).orElse(false) ? 1 : 0);
            findRepayPlanBo.setRepayMode(bo.getRepayMode());
            findRepayPlanBo.setHbRepaidTime(DateUtils.dateToString(bo.getHbRepaidTime(), DateStyle.YYYY_MM_DD_HH_MM_SS.getValue()));
            findRepayPlanBo.setFundRepaidTime(DateUtils.dateToString(bo.getFundRepaidTime(), DateStyle.YYYY_MM_DD_HH_MM_SS.getValue()));
            return findRepayPlanBo;
        }).collect(Collectors.toList()));
        return repayPlanResp;
    }

    public List<RepayPlanItemBo> listByPayOffByFundRepaidTime(Date generateDate) {
        LocalDate localDate = LocalDate.fromDateFields(generateDate);
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria()
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andUpdatedAtGreaterThanOrEqualTo(localDate.toDate())
                .andFundRepaidTimeBetween(localDate.toDate(),localDate.plusDays(1).toDate())
                .andHbStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                .andFundStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
        return repayPlanService.listBlobByExample(repayPlanExample);

    }
}
