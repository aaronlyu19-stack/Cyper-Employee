package cn.caijiajia.channelcore.difference.zhx.service;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.entity.mqdto.ZhxNotifOutDto;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayResultRequestV2;
import cn.caijiajia.channelcore.difference.zhx.enums.ZhxRepaySource;
import cn.caijiajia.channelcore.difference.zhx.enums.ZhxRepayStatus;
import cn.caijiajia.channelcore.difference.zhx.enums.ZhxRepayWay;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:11
 */
@Slf4j
@Service
public class ZhxRepayResultServiceImpl implements IRepayResultService {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private CommonService commonService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.RD_VIVO_ROUTENAME;
    }

    @Override
    public void repayResultNotify(RepayOrder repayOrder) {
        log.info("融担VIVO主动还款轮询 : {}", JSON.toJSON(repayOrder));
        //推送还款结果
        String channel = repayOrder.getChannel();
        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), channel);
        if (lendOrder == null) {
            log.warn("{}非本渠道入账订单，忽略", repayOrder.getOrderNo());
            return;
        }
        //根据订单号获取还款计划信息
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
        if (orderInfoResp != null) {
            //结清更新为结清状态
            if (orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name()) &&
                    !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                lendBasicService.payOffByOrderNo(repayOrder.getOrderNo(), repayOrder.getUpdatedAt());
            }
        }

        //拼写返回的消息
        //获取用户信息
        UserInfo userInfo = userService.queryByCuidAndChannel(repayOrder.getCuid(), channel);
        ZhxRepayResultRequestV2 zhxRepayResultRequestV2 = new ZhxRepayResultRequestV2();
        //组装出参
        generateZHXRepayResponseNew(zhxRepayResultRequestV2, userInfo, repayOrder, channel, lendOrder, orderInfoResp);
        log.info("融担VIVO主动还款通知回调前置统一消息 : {}", JSON.toJSON(zhxRepayResultRequestV2));
        //发送消息
        ZhxNotifOutDto notifOut = commonService.egressPost(ZhxSystemConstant.ROUTENAME_CODE_VIVO,
                "fgRepayResultNotify", zhxRepayResultRequestV2, ZhxNotifOutDto.class);
        String bizContent = notifOut.getBizContent();
        if (StringUtils.isBlank(bizContent)) {
            log.warn("通知融担前置主动还款结果返回数据异常 fgRepayResultNotify , 请检查相关参数");
            throw new ServiceException(new RuntimeException("通知融担前置主动还款结果返回数据异常"));
        }
        String result = JSON.parseObject(bizContent).getString("result");
        String reasonMsg = JSON.parseObject(bizContent).getString("reasonMsg");
        if ("S".equals(result)) {
            log.info("通知融担前置主动还款结果消息已发送--融担前置返回正常");
        }else{
            if (StringUtils.isBlank(reasonMsg)) reasonMsg = "未知异常";
            throw new ServiceException(new RuntimeException(reasonMsg));
        }
    }

    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {

    }

    private void generateZHXRepayResponseNew(ZhxRepayResultRequestV2 zhxRepayResultRequestV2, UserInfo userInfo, RepayOrder repayOrder,
                                             String channel, LendOrder lendOrder, OrderInfoResp orderInfoResp) {
        // 顶层还款主表组装
        zhxRepayResultRequestV2.setUserId(repayOrder.getCuid());
        zhxRepayResultRequestV2.setChannel(repayOrder.getChannel());
        zhxRepayResultRequestV2.setSetlRepayId(repayOrder.getInnerSerial());
        //主动还款存在还款流水号及卡号
        zhxRepayResultRequestV2.setRepaymentId(repayOrder.getSerial());
        //获取卡信息
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(repayOrder.getCuid(), channel, userInfo.getDefaultRepayCard());
        if (bindCard != null) {
            ZhxRepayResultRequestV2.CardInfoBO cardInfoBO = new ZhxRepayResultRequestV2.CardInfoBO();
            cardInfoBO.setCardNo(bindCard.getBankCardNo());
            cardInfoBO.setCardType("DebitCard");
            zhxRepayResultRequestV2.setCardInfoBO(cardInfoBO);
        }
        zhxRepayResultRequestV2.setRepaySource(ZhxRepaySource.CHANNEL_MANUAL.name());
        zhxRepayResultRequestV2.setRepayWay(ZhxRepayWay.MANUAL_REPAY.name());
        zhxRepayResultRequestV2.setResultTime(repayOrder.getUpdatedAt().getTime());
        if (RepayOrderStatusEnum.REPAY_SUCCESS.name().equals(repayOrder.getStatus())) {
            zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.REPAY_SUCCESS.name());
        }else if (RepayOrderStatusEnum.REPAY_FAIL.name().equals(repayOrder.getStatus())) {
            zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.REPAY_FAIL.name());
        }else if (RepayOrderStatusEnum.SUBMIT_FAIL.name().equals(repayOrder.getStatus())) {
            zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.SUBMIT_FAIL.name());
        }else if (RepayOrderStatusEnum.PROCESSING.name().equals(repayOrder.getStatus()) || RepayOrderStatusEnum.CREATED.name().equals(repayOrder.getStatus())) {
            zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.PROCESSING.name());
        }

        List<ZhxRepayResultRequestV2.RepayOrderBO> repayOrderBOList = new ArrayList<>();
        ZhxRepayResultRequestV2.RepayOrderBO repayOrderBO = new ZhxRepayResultRequestV2.RepayOrderBO();
        repayOrderBO.setThirdOrderNo(lendOrder.getSerial());
        repayOrderBO.setPeriodNos(JSONArray.parseArray(repayOrder.getStages(), Integer.class));
        // 还款结果明细组装
        Map<String, Integer> stageNoMap = Maps.newHashMap();
        if (orderInfoResp.getPlans() != null) {
            for (OrderPlanResp plan : orderInfoResp.getPlans()) {
                stageNoMap.put(plan.getStagePlanNo(), plan.getStageNo());
            }
        }
        if (StringUtils.isNotBlank(repayOrder.getResultInfo())) {
            RepayApplyResultResp repayApplyResultResp = JSONObject.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);
            //根据还款详情，处理部分成功状态
            if(RepayStatus.PART_SUCCESS.equals(repayApplyResultResp.getStatus())){
                zhxRepayResultRequestV2.setRepayStatus(ZhxRepayStatus.PART_SUCCESS.name());
            }
            zhxRepayResultRequestV2.setMessage(repayApplyResultResp.getMessage());
            repayOrderBO.setSuccessAmount(repayApplyResultResp.getSuccessAmount());


            Integer successPrincipal = 0;
            Integer successFee = 0;
            Integer successWarrantyFee = 0;
            Integer successInterest = 0;
            Integer successLateFee = 0;
            Integer successPrepaymentFee = 0;
            List<ZhxRepayResultRequestV2.RepayCreditedDetailBO> repayDetailList = Lists.newArrayList();
            if (org.apache.commons.collections.CollectionUtils.isNotEmpty(repayApplyResultResp.getRepayDetailList())) {
                for (StagePlanVo stagePlanVo : repayApplyResultResp.getRepayDetailList()) {
                    if (DeductStatus.DEDUCT_SUCCESS.equals(stagePlanVo.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(stagePlanVo.getDeductStatus())) {
                        successPrincipal += stagePlanVo.getPrinciple();
                        successFee += stagePlanVo.getFee();
                        successWarrantyFee += stagePlanVo.getWarrantyFee();
                        successInterest += stagePlanVo.getInterest();
                        successLateFee += stagePlanVo.getLateFee();
                        successPrepaymentFee += stagePlanVo.getEarlySettleFee();

                        repayDetailList.add(ZhxRepayResultRequestV2.RepayCreditedDetailBO.builder()
                                .stage(stageNoMap.get(stagePlanVo.getStagePlanNo()))
                                .repayAmount(stagePlanVo.getRepayAmount())
                                .principle(stagePlanVo.getPrinciple())
                                .fee(stagePlanVo.getFee())
                                .lateFee(stagePlanVo.getLateFee())
                                .interest(stagePlanVo.getInterest())
                                .warrantyFee(stagePlanVo.getWarrantyFee())
                                .earlySettleFee(stagePlanVo.getEarlySettleFee())
                                .resultTime(repayOrder.getUpdatedAt().getTime())
                                .build());
                    }
                }
            }
            repayOrderBO.setRepayCreditedDetailBO(repayDetailList);
            repayOrderBO.setSuccessPrincipal(successPrincipal);
            repayOrderBO.setSuccessFee(successFee);
            repayOrderBO.setSuccessWarrantyFee(successWarrantyFee);
            repayOrderBO.setSuccessInterest(successInterest);
            repayOrderBO.setSuccessLateFee(successLateFee);
            repayOrderBO.setSuccessPrepaymentFee(successPrepaymentFee);

            //还款成功
            if (RepayStatus.SUCCESS.equals(repayApplyResultResp.getStatus()) || RepayStatus.PART_SUCCESS.equals(repayApplyResultResp.getStatus())) {
                 //获取还款计划
                JSONArray stages = JSONArray.parseArray(repayOrder.getStages());
                List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                        .stream()
                        .filter(plan -> stages.contains(plan.getStageNo())).collect(Collectors.toList());
                String logJsonStr = JSON.toJSONString(planRespList);
                log.info("本次还款包含的分期为：{}", logJsonStr);

                //遍历还款的具体期数，累加计算本次还款的金额数据
                if (org.apache.commons.collections.CollectionUtils.isNotEmpty(planRespList)) {
                    int amount = 0;
                    int principal = 0;
                    int fee = 0;
                    int warrantyFee = 0;
                    int interest = 0;
                    int lateFee = 0;
                    int prepaymentFee = 0;
                    for (OrderPlanResp plan : planRespList) {
                        amount += plan.getAmount();
                        principal += plan.getPrincipal();
                        fee += plan.getFee();
                        warrantyFee += plan.getWarrantyFee();
                        interest += plan.getInterest();
                        lateFee += plan.getLateFee();
                        prepaymentFee += plan.getPrepaymentFee();
                    }
                    repayOrderBO.setAmount(amount);
                    repayOrderBO.setPrincipal(principal);
                    repayOrderBO.setFee(fee);
                    repayOrderBO.setWarrantyFee(warrantyFee);
                    repayOrderBO.setInterest(interest);
                    repayOrderBO.setLateFee(lateFee);
                    repayOrderBO.setPrepaymentFee(prepaymentFee);
                }
            }
        }
        repayOrderBOList.add(repayOrderBO);
        zhxRepayResultRequestV2.setRepayOrderBO(repayOrderBOList);

    }


}
