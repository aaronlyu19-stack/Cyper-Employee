package cn.caijiajia.fundcore.service.fundcore.clearing;


import cn.caijiajia.bankgateway.common.req.SparklingRepayPlanSyncReq;
import cn.caijiajia.bankgateway.common.resp.SparklingRepayPlanSyncResp;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.constant.CommonRespCode;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.queryplan.ClearingFetchRepayPlanFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.queryplan.ClearingFetchRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.queryplan.FetchLocalRepayPlanHandler;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.SparklingRepayPlanFactory;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/27
 * @desc 二清 通用服务
 **/
@Slf4j
@Service
public class ClearingCommonService {
    @Autowired
    protected ClearingFetchRepayPlanFactory fetchRepayPlanFactory;

    @Autowired
    private SparklingRepayPlanFactory sparklingRepayPlanFactory;

    /**
     * 获取资方的还款计划
     *
     * @param context
     * @return
     */
    public List<RepayPlanStoreResult.RepayPlan> listAssetPlan(ClearingQueryAssetPlanContext context) {
        StageOrder stageOrder = context.getStageOrder();
        ClearingFetchRepayPlanService repayPlanService = fetchRepayPlanFactory.getHandler(context.getBank(), stageOrder == null ? null : stageOrder.getAssetId());
        RepayPlanStoreResult planStoreResult = null;
        try {
            planStoreResult = repayPlanService.queryAssetRepayPlan(context);
        } catch (Exception e) {
            log.warn("二清还款成功，获取还款计划异常:{}", JSON.toJSONString(context), e);
        }
        if (planStoreResult == null || CollectionUtils.isEmpty(planStoreResult.getPlans())) {
            return null;
        }
        return planStoreResult.getPlans();
    }

    public RepayPlanStoreResult getRepayPlan2Fund(ClearingQueryAssetPlanContext context) {
        StageOrder stageOrder = context.getStageOrder();
        ClearingFetchRepayPlanService repayPlanService = fetchRepayPlanFactory.getHandler(context.getBank(), stageOrder == null ? null : stageOrder.getAssetId());
        RepayPlanStoreResult planStoreResult = null;
        try {
            planStoreResult = repayPlanService.queryAssetRepayPlan(context);
        } catch (Exception e) {
            log.warn("二清还款成功，获取还款计划异常:{}", JSON.toJSONString(context), e);
        }
        return planStoreResult;
    }

    /**
     * fundwall 还款计划同步
     *
     * @param req
     * @return
     */
    public SparklingRepayPlanSyncResp syncSparklingRepayPlan(SparklingRepayPlanSyncReq req) {
        SparklingRepayPlanDto sparklingRepayPlanDto = SparklingRepayPlanDto.builder()
                .bank(req.getBank())
                .assetId(req.getAssetId())
                .stageOrderNo(req.getStageOrderNo())
                .build();
        BeanUtils.copyProperties(req, sparklingRepayPlanDto);
        List<SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo> amountItemBos = req.getAmountItemBos().stream().map(repayPlanAmountItemBo -> {
            SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo itemBo = new SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo();
            BeanUtils.copyProperties(repayPlanAmountItemBo, itemBo);
            return itemBo;
        }).collect(Collectors.toList());
        sparklingRepayPlanDto.setAmountItemBos(amountItemBos);

        sparklingRepayPlanFactory.getService(req.getClearType()).saveRepayPlan(sparklingRepayPlanDto);
        return SparklingRepayPlanSyncResp.builder().code(CommonRespCode.SUCCESS.getCode()).message(CommonRespCode.SUCCESS.getMsg()).build();
    }
}
