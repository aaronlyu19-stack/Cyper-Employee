package cn.caijiajia.repayengine.service.repaytrial.repository.impl;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.repository.dto.TRepayTrialBillWithBLOBs;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.*;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
public class RepayTrialBillUtils {

    private RepayTrialBillUtils() {
    }

    public static RepayTrialBill convert(TRepayTrialBillWithBLOBs recode, ModelMapper modelMapper) {
        RepayTrialBill repayTrialBill = modelMapper.map(recode, RepayTrialBill.class);

        repayTrialBill.setTrialRequest(JSON.parseObject(recode.getTrialRequest(), RepayTrialRequest.class));
        repayTrialBill.setTrialResultComponent(JSON.parseObject(recode.getTrialResultComponent(), RepayTrialResultComponent.class));
        repayTrialBill.setLoanTrialResult(JSON.parseObject(recode.getLoanTrialResult(), RepayTrialLoanResult.class));
        repayTrialBill.setBgwTrialResult(JSON.parseObject(recode.getBgwTrialResult(), RepayTrialBgwResult.class));
        repayTrialBill.setExtInfo(JSON.parseObject(recode.getExtInfo(), RepayTrialBillExtend.class));
        return repayTrialBill;
    }

    public static TRepayTrialBillWithBLOBs convert(RepayTrialBill repayTrialBill, ModelMapper modelMapper) {
        TRepayTrialBillWithBLOBs record = modelMapper.map(repayTrialBill, TRepayTrialBillWithBLOBs.class);

        record.setTrialRequest(JSON.toJSONString(repayTrialBill.getTrialRequest()));
        record.setTrialResultComponent(JSON.toJSONString(repayTrialBill.getTrialResultComponent()));
        record.setLoanTrialResult(JSON.toJSONString(repayTrialBill.getLoanTrialResult()));
        record.setBgwTrialResult(JSON.toJSONString(repayTrialBill.getBgwTrialResult()));
        record.setExtInfo(JSON.toJSONString(repayTrialBill.getExtInfo()));
        return record;
    }

    public static List<StageOrderWrapper> convert2StageOrderWrapperList(List<StagePlanItem> stagePlanItemList, RepayApplyBo repayApplyBo) {
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        Map<String, List<StagePlanItem>> stagePlanItemMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        stagePlanItemMap.forEach((stageOrderNoItem, stagePlanListItem) -> {
            StageOrderWrapper stageOrderWrapper = StageOrderWrapper.builder()
                    .uid(repayApplyBo.getUid())
                    .stageOrderNo(stageOrderNoItem)
                    .build();
            List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList();
            stagePlanListItem.forEach(stagePlanItem -> {
                OrdersInfo.PlanInfo planInfo = OrdersInfo.PlanInfo.builder().build();
                BeanUtils.copyProperties(stagePlanItem, planInfo);
                planInfo.setStageNo((int) stagePlanItem.getStageNo());
                planInfoList.add(planInfo);
            });
            stageOrderWrapper.setPlanInfoList(planInfoList);
            stageOrderWrapperList.add(stageOrderWrapper);
        });
        return stageOrderWrapperList;
    }
}
