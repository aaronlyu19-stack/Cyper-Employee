package cn.caijiajia.feecalculator.service.adjust.order;

import cn.caijiajia.feecalculator.common.constant.AdjustDimensionEnum;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustComponentDetail;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderV1Req;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustSubComponentDetail;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderV1Resp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 * @date 2019-07-16 15:13
 */
public abstract class AdjustOrderV1Service {

  @Autowired
  public Configs configs;

  public AdjustOrderV1Resp adjust(AdjustOrderV1Req adjustOrderV1Req) {
    //参数校验
    validateParam(adjustOrderV1Req);

    AdjustOrderContext context = new AdjustOrderContext(adjustOrderV1Req.getAmount());
    AdjustOrderV1Resp v1Resp = new AdjustOrderV1Resp();
    v1Resp.setDirection(adjustOrderV1Req.getDirection());
    v1Resp.setAmount(adjustOrderV1Req.getAmount());
    v1Resp.setOrderInfoV1Res(Lists.newArrayList());

    //排序订单
    // TODO 待业务方确认批量调增逻辑
    sort(adjustOrderV1Req.getOrderInfoV1Req());
    //可调整成分
    List<ComponentsEnum> components = getComponents();
    //调整分配
    for (AdjustOrderV1Req.OrderInfoV1 infoV1 : adjustOrderV1Req.getOrderInfoV1Req()) {
      List<AdjustOrderV1Req.PlanInfoV1> planInfoV1s = infoV1.getPlanInfo();
      //排序分期
      planInfoV1s = sortPlanInfoList(planInfoV1s);

      List<PlanInfo> planInfoList;
      if (AdjustDimensionEnum.TRANSVERSE.name().equals(adjustOrderV1Req.getAdjustDimension())) {
        //横向调整，分期调整优先 成分第二
        planInfoList = adjustAndComponentsPriority(context, planInfoV1s, components);
      } else {
        //纵向调整，成分调整优先 分期第二
        planInfoList = adjustAndPlanPriority(context, planInfoV1s, components);
      }
      // 计算调账子成分
      Map<String, List<AdjustSubComponentDetail>> subAdjustDetailList = getSubComAdjustDetail(adjustOrderV1Req, planInfoList);
      planInfoList.forEach(e-> e.setAdjustSubComponentDetails(subAdjustDetailList.get(e.getStagePlanNo())));

      AdjustOrderV1Resp.OrderInfoV1Res orderInfoV1Res = new AdjustOrderV1Resp.OrderInfoV1Res();
      orderInfoV1Res.setOrderNo(infoV1.getOrderNo());
      orderInfoV1Res.setPlanInfo(planInfoList);
      v1Resp.getOrderInfoV1Res().add(orderInfoV1Res);
    }

    CjjClientPreconditions.checkArgument(context.getLeftAmount() == 0,
            String.format("计划调整金额不正确 计划:%s元 实际可调：%s元",
                    IntegerUtil.divide100(context.getAmount()), IntegerUtil.divide100(context.getActualAmount())));
    return v1Resp;
  }

  abstract void sort(List<AdjustOrderV1Req.OrderInfoV1> orderInfoV1s);

  Map<String, List<AdjustSubComponentDetail>> getSubComAdjustDetail(AdjustOrderV1Req adjustOrderV1Req, List<PlanInfo> planInfoList) {
    Map<String, AdjustOrderV1Req.PlanInfoV1> planInfoReqMap = Maps.newHashMap();
    adjustOrderV1Req.getOrderInfoV1Req().forEach(orderInfoV1 -> planInfoReqMap.putAll(
            orderInfoV1.getPlanInfo().stream().collect(
                    Collectors.toMap(AdjustOrderV1Req.PlanInfoV1::getStagePlanNo, Function.identity()))));

    return planInfoList.stream()
            .filter(planInfoResp -> planInfoReqMap.get(planInfoResp.getStagePlanNo()).getSubComponentsInfo() != null)
            .filter(ee -> ee.getAdjustComponentDetails().stream().anyMatch(e -> ComponentsEnum.WARRANTY_FEE == e.getComponents()))
            .collect(Collectors.toMap(PlanInfo::getStagePlanNo, planInfo -> getAdjustSubComponentDetails(planInfoReqMap, planInfo))
            );
  }

  List<AdjustSubComponentDetail> getAdjustSubComponentDetails(Map<String, AdjustOrderV1Req.PlanInfoV1> planInfoReqMap, PlanInfo planInfo) {
    List<AdjustComponentDetail> adjustComponentDetails = planInfo.getAdjustComponentDetails();
    AdjustComponentDetail adjustWarrantyFeeDetail = adjustComponentDetails.stream()
            .filter(component -> ComponentsEnum.WARRANTY_FEE == component.getComponents())
            .findFirst().orElseThrow(CjjClientException::new);
    AdjustOrderV1Req.PlanInfoV1 planInfoV1Req = planInfoReqMap.get(planInfo.getStagePlanNo());
    AdjustOrderV1Req.SubComponentsInfo subComponentsInfo = planInfoV1Req.getSubComponentsInfo();
    int adjustOutAmount = 0;
    int adjustInAmount = 0;
    switch (adjustWarrantyFeeDetail.getDirection()) {
      case DOWN:
        adjustOutAmount = Math.min(adjustWarrantyFeeDetail.getAmount(), subComponentsInfo.getSubWarrantyFeeOut());
        adjustInAmount = IntegerUtil.subtract(adjustOutAmount, adjustWarrantyFeeDetail.getAmount());
        break;
      case UP:
        adjustInAmount = Math.min(Math.abs(subComponentsInfo.getAdjustDownSubWarrantyFeeIn()), adjustWarrantyFeeDetail.getAmount());
        adjustOutAmount = IntegerUtil.subtract(adjustInAmount, adjustWarrantyFeeDetail.getAmount());
        break;
      default:
        CjjClientPreconditions.fail();
    }
    AdjustSubComponentDetail adjustSubWarrantyIn = new AdjustSubComponentDetail();
    adjustSubWarrantyIn.setDirection(adjustWarrantyFeeDetail.getDirection());
    adjustSubWarrantyIn.setAmount(adjustInAmount);
    adjustSubWarrantyIn.setSubComponents(SubComponentsEnum.WARRANTY_FEE_IN);

    AdjustSubComponentDetail adjustSubWarrantyOut = new AdjustSubComponentDetail();
    adjustSubWarrantyOut.setDirection(adjustWarrantyFeeDetail.getDirection());
    adjustSubWarrantyOut.setAmount(adjustOutAmount);
    adjustSubWarrantyOut.setSubComponents(SubComponentsEnum.WARRANTY_FEE_OUT);

    List<AdjustSubComponentDetail> adjustSubComponentDetails = new ArrayList<>();
    adjustSubComponentDetails.add(adjustSubWarrantyIn);
    adjustSubComponentDetails.add(adjustSubWarrantyOut);
    return adjustSubComponentDetails;
  }

  abstract DirectionEnum getDirectionEnum();

  /**
   * 参数校验
   * @param adjustOrderV1Req
   */
  abstract void validateParam(AdjustOrderV1Req adjustOrderV1Req);

  /**
   * 获取调整成分
   * @return
   */
  abstract List<ComponentsEnum> getComponents();

  /**
   * 分期排序，默认正序
   * @param planInfos
   */
  List<AdjustOrderV1Req.PlanInfoV1> sortPlanInfoList(List<AdjustOrderV1Req.PlanInfoV1> planInfos){
    return planInfos.stream()
            .sorted(Comparator.comparingInt(AdjustOrderV1Req.PlanInfoV1::getStageNo))
            .collect(Collectors.toList());
  }

  /**
   * TRANSVERSE，横向调整
   * @param context
   * @param planInfoV1s
   * @param components
   * @return
   */
  abstract List<PlanInfo> adjustAndComponentsPriority(AdjustOrderContext context, List<AdjustOrderV1Req.PlanInfoV1> planInfoV1s, List<ComponentsEnum> components);

  /**
   * LONGITUDINAL，纵向调整
   * @param context
   * @param planInfoV1s
   * @param components
   * @return
   */
  abstract List<PlanInfo> adjustAndPlanPriority(AdjustOrderContext context, List<AdjustOrderV1Req.PlanInfoV1> planInfoV1s, List<ComponentsEnum> components);



  public PlanInfo newPlan(String stagePlanNo) {
    PlanInfo planInfo = new PlanInfo();
    planInfo.setStagePlanNo(stagePlanNo);
    planInfo.setAdjustComponentDetails(Lists.newArrayList());
    return planInfo;
  }

  public void adjustPlan(AdjustOrderContext context,
                              PlanInfo planInfo,
                              ComponentsEnum component,
                              DirectionEnum direction,
                              Integer adjustAmt) {
    //增加调账成分
    AdjustComponentDetail detail = new AdjustComponentDetail();
    detail.setAmount(adjustAmt);
    detail.setComponents(component);
    detail.setDirection(direction);
    planInfo.getAdjustComponentDetails().add(detail);
    //控制总调整金额
    context.setLeftAmount(context.getLeftAmount() - adjustAmt);
    context.setActualAmount(context.getActualAmount() + adjustAmt);
  }

}
