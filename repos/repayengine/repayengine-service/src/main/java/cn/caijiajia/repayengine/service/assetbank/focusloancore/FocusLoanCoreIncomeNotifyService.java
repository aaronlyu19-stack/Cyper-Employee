package cn.caijiajia.repayengine.service.assetbank.focusloancore;

import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.client.feign.FocusLoanCoreClient;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillUtils;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.*;
import cn.sunline.cls.param.enums.FocusDeductSourceEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/11/23
 */
@Service
public class FocusLoanCoreIncomeNotifyService {

    @Autowired
    private FocusLoanCoreClient focusLoanCoreClient;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private ConfigFunctions configFunctions;

    public void incomeNotifyFocusLoanCore(List<DeductBill> deductBillList, RepayApplyBo repayApplyBo, List<StagePlanItem> stagePlanItemList) {
        DeductBillUtils.arrangeDeductSeqNo(deductBillList);
        Map<String, StagePlanItem> stagePlanItemMap = stagePlanItemList.stream()
                .filter(plan -> configFunctions.focusLoanCore(plan.getAssetBank(), plan.getAssetId()))
                .collect(Collectors.toMap(StagePlanItem::getStagePlanNo, Function.identity()));
        if (MapUtils.isEmpty(stagePlanItemMap)) {
            return;
        }

        FocusRepayIncomeReq incomeReq = new FocusRepayIncomeReq();
        incomeReq.setUid(repayApplyBo.getUid());
        incomeReq.setBizSerial(deductBillList.get(0).getRepaymentBillNo());
        incomeReq.setRepayDate(DateUtil.toDate(repayApplyBo.getRepayApplyDate()));
        incomeReq.setRepayInterfaceType("REPAY");

        incomeReq.setRepayFocusIncomeBos(deductBillList.stream()
                .map(deductBill -> buildFocusIncomeBo(deductBill, stagePlanItemMap))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(incomeReq.getRepayFocusIncomeBos())) {
            return;
        }
        focusLoanCoreClient.incomeNotify(incomeReq);
    }

    private Optional<FocusIncomeBo> buildFocusIncomeBo(DeductBill deductBill, Map<String, StagePlanItem> stagePlanItemMap) {
        List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList = deductBill.fetchExtInfo().getRepayDetailList();
        if (CollectionUtils.isEmpty(repayDetailPlanList)) {
            return Optional.empty();
        }
        repayDetailPlanList = repayDetailPlanList.stream()
                .filter(plan -> stagePlanItemMap.containsKey(plan.getStagePlanNo()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repayDetailPlanList)) {
            return Optional.empty();
        }
        FocusIncomeBo focusIncomeBo = new FocusIncomeBo();
        focusIncomeBo.setFocusDeductSource(calcFocusDeductSource(deductBill));
        focusIncomeBo.setExtBizOrderId(deductBill.getIncomeSerialNo());
        focusIncomeBo.setTotalAmount(deductBill.getRealDeductAmount());
        focusIncomeBo.setIncomeOrder(deductBill.getDeductSeqNo());
        focusIncomeBo.setChannel(PayType.isWechatPay(deductBill.getPayType())
                ? deductBill.fetchExtInfo().getWeChatSubAppPayChannel()
                : deductBill.fetchExtInfo().getRepayChannel());

        focusIncomeBo.setIncomeOrderTrialList(repayDetailPlanList.stream()
                .map(plan -> buildIncomeTermBo(plan, stagePlanItemMap.get(plan.getStagePlanNo())))
                .collect(Collectors.toList()));
        return Optional.of(focusIncomeBo);
    }

    private FocusDeductSourceEnum calcFocusDeductSource(DeductBill deductBill) {
        if (deductBill.getPayChannel() == PayChannel.DOCKING) {
            return FocusDeductSourceEnum.DOCKING;
        }
        return FocusDeductSourceEnum.SELF;
    }

    private IncomeTermBo buildIncomeTermBo(RepayDetailBo.RepayDetailPlan repayDetailPlan, StagePlanItem stagePlanItem) {
        return IncomeTermBo.builder()
                .bank(stagePlanItem.getAssetBank().name())
                .assetId(stagePlanItem.getAssetId())
                .billNo(stagePlanItem.getStageOrderNo())
                .termId(stagePlanItem.getStagePlanNo())
                .repayAmount(repayDetailPlan.getRealRepayAmount())
                .payOffFlag(StageOrderStatus.PAY_OFF.name().equals(stagePlanItem.getLendStatus()) ? "Y" : "N")
                .orderPayOffFlag(StageOrderStatus.PAY_OFF.name().equals(stagePlanItem.getOrderStatus()) ? "Y" : "N")
                .build();


    }


    /**
     * 通知小贷特殊资方入账
     * @param deductBillList
     * @param repayApplyBo
     * @param stagePlanItemList
     */
    public void incomeNotify4FocusLoanCore(List<DeductBill> deductBillList, RepayApplyBo repayApplyBo, List<StagePlanItem> stagePlanItemList) {
        DeductBillUtils.arrangeDeductSeqNo(deductBillList);
        Map<String, StagePlanItem> stagePlanItemMap = stagePlanItemList.stream()
                .filter(plan -> configFunctions.focusLoanCore(plan.getAssetBank(), plan.getAssetId()))
                .collect(Collectors.toMap(StagePlanItem::getStagePlanNo, Function.identity()));
        if (MapUtils.isEmpty(stagePlanItemMap)) {
            return;
        }

        FocusRepayIncomeReq incomeReq = new FocusRepayIncomeReq();
        incomeReq.setUid(repayApplyBo.getUid());
        incomeReq.setBizSerial(deductBillList.get(0).getRepaymentBillNo());
        incomeReq.setRepayDate(DateUtil.toDate(repayApplyBo.getRepayApplyDate()));
        incomeReq.setRepayInterfaceType("REPAY");

        incomeReq.setRepayFocusIncomeBos(deductBillList.stream()
                .map(deductBill -> buildFocusIncomeBoList(deductBill, stagePlanItemMap,repayApplyBo.getInComeComponentList()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(incomeReq.getRepayFocusIncomeBos())) {
            return;
        }
        focusLoanCoreClient.incomeNotify(incomeReq);
    }

    private Optional<FocusIncomeBo> buildFocusIncomeBoList(DeductBill deductBill, Map<String, StagePlanItem> stagePlanItemMap,List<StagePlanRepayComponent> inComeComponentList) {
        if (CollectionUtils.isEmpty(inComeComponentList)) {
            return Optional.empty();
        }
        List<StagePlanRepayComponent> currentInComeComponentList = inComeComponentList.stream().filter(item -> deductBill.getDeductBillNo().equals(item.getDeductBillNo())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(currentInComeComponentList)) {
            return Optional.empty();
        }
        currentInComeComponentList = currentInComeComponentList.stream()
                .filter(plan -> stagePlanItemMap.containsKey(plan.getStagePlanNo()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(currentInComeComponentList)) {
            return Optional.empty();
        }
        FocusIncomeBo focusIncomeBo = new FocusIncomeBo();
        focusIncomeBo.setFocusDeductSource(calcFocusDeductSource(deductBill));
        focusIncomeBo.setExtBizOrderId(deductBill.getIncomeSerialNo());
        focusIncomeBo.setTotalAmount(deductBill.getRealDeductAmount());
        focusIncomeBo.setIncomeOrder(deductBill.getDeductSeqNo());
        focusIncomeBo.setChannel(PayType.isWechatPay(deductBill.getPayType())
                ? deductBill.fetchExtInfo().getWeChatSubAppPayChannel()
                : deductBill.fetchExtInfo().getRepayChannel());

        focusIncomeBo.setIncomeOrderTrialList(currentInComeComponentList.stream()
                .map(componentItem -> buildIncomeTermBo(componentItem, stagePlanItemMap.get(componentItem.getStagePlanNo())))
                .collect(Collectors.toList()));
        focusIncomeBo.setIncomeOrderTrialNewList(buildIncomeOrderInfo(inComeComponentList.stream().filter(item -> deductBill.getDeductBillNo().equals(item.getDeductBillNo())).collect(Collectors.toList()),stagePlanItemMap));
        return Optional.of(focusIncomeBo);
    }

    private List<FocusIncomeOrderTrialBo>  buildIncomeOrderInfo(List<StagePlanRepayComponent> currentInComeComponentList, Map<String, StagePlanItem> stagePlanItemMap) {
        Map<String, List<StagePlanItem>> orderItemByorderNoMap = stagePlanItemMap.values().stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        currentInComeComponentList = currentInComeComponentList.stream()
                .filter(plan -> orderItemByorderNoMap.containsKey(plan.getStageOrderNo()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(currentInComeComponentList)) {
            return Collections.emptyList();
        }
        Map<String, List<StagePlanRepayComponent>> inComeComponentByOrderNoMap = currentInComeComponentList.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo));
        List<FocusIncomeOrderTrialBo> incomeOrderTrialList = Lists.newArrayList();
        inComeComponentByOrderNoMap.forEach((orderNo,inComeComponentList) -> {
            StagePlanItem stagePlanItem = orderItemByorderNoMap.get(inComeComponentList.get(0).getStageOrderNo()).get(0);
            incomeOrderTrialList.add(FocusIncomeOrderTrialBo.builder()
                    .bank(stagePlanItem.getAssetBank().name())
                    .assetId(stagePlanItem.getAssetId())
                    .billNo(orderNo)
                    .stmtNo(stagePlanItem.getBillCycle())
                    .repayAmount(inComeComponentList.stream().map(StagePlanRepayComponent::getRepayComponentInfoList).flatMap(Collection::stream).mapToInt(RepayComponentInfo::getRepayAmount).sum())
                    .incomePlanTrialList(inComeComponentList.stream().map(this::buildIncomePlanBo).collect(Collectors.toList()))
                    .build());
        });
        return incomeOrderTrialList;
    }

    private FocusIncomeOrderTrialBo.FocusIncomePlanTrial buildIncomePlanBo(StagePlanRepayComponent component) {
        return FocusIncomeOrderTrialBo.FocusIncomePlanTrial.builder()
                .termId(component.getStagePlanNo())
                .stmtNo(component.getBillNo())
                .repayAmount(component.getRepayComponentInfoList().stream().mapToInt(RepayComponentInfo::getRepayAmount).sum())
                .adjustAmountInfoMap(buildAdjustAmtMap(component.getAdjustAmountInfoMap()))
                .build();
    }

    private Map<String, AdjustAmountInfoBo> buildAdjustAmtMap(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap) {
        Map<String, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newHashMap();
        adjustAmountInfoMap.forEach((k,v) -> {
            AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
            modelMapper.map(v,adjustAmountInfoBo);
            adjustAmountInfoBoMap.put(k,adjustAmountInfoBo);
        });
        return adjustAmountInfoBoMap;
    }


    private IncomeTermBo buildIncomeTermBo(StagePlanRepayComponent componentInfo, StagePlanItem stagePlanItem) {
        return IncomeTermBo.builder()
                .bank(stagePlanItem.getAssetBank().name())
                .assetId(stagePlanItem.getAssetId())
                .billNo(stagePlanItem.getStageOrderNo())
                .termId(stagePlanItem.getStagePlanNo())
                .repayAmount(componentInfo.getRepayComponentInfoList().stream().mapToInt(RepayComponentInfo::getRepayAmount).sum())
                .payOffFlag(StageOrderStatus.PAY_OFF.name().equals(stagePlanItem.getLendStatus()) ? "Y" : "N")
                .orderPayOffFlag(StageOrderStatus.PAY_OFF.name().equals(stagePlanItem.getOrderStatus()) ? "Y" : "N")
                .build();


    }



}
