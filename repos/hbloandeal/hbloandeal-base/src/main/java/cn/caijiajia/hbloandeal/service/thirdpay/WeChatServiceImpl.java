package cn.caijiajia.hbloandeal.service.thirdpay;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.repay.TransDetailBo;
import cn.caijiajia.hbloandeal.common.bo.PreRepaySubmitBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.req.PrePayReq;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.PendingRepaymentService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.repay.EarlySettleService;
import cn.caijiajia.hbloandeal.service.repay.RepayAnyService;
import cn.caijiajia.hbloandeal.service.repay.WeChatRepayService;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.LoanProductConstants;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Created by qmac on 17/4/9.
 * SELECT count(1)
 * FROM loan.stage_plan
 * WHERE order_no = #{orderNo} AND stage_no < #{maxNo} AND stage_plan.status != 'PAY_OFF';
 */
@Service
@Slf4j
public class WeChatServiceImpl implements IThirdPayService {

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private RepayAnyService repayAnyService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private WeChatRepayService weChatRepayService;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Override
    public Map<String, Object> getPayParam(PrePayReq prePayReq) {
        if (StringUtils.isEmpty(prePayReq.getStageOrderIdList())) {
            throw new CjjClientException(ErrorResponseConstants.STAGE_ORDER_ID_LIST_NOT_NULL_CODE, ErrorResponseConstants.STAGE_ORDER_ID_LIST_NOT_NULL_MSG);
        }
        String uid = prePayReq.getUid();
        List<String> stagePlanNoList = Splitter.on(",").splitToList(prePayReq.getStageOrderIdList());
        String lockSerial = UUID.randomUUID().toString();
        Map<String, String> passbackParams = new HashMap<>();
        passbackParams.put("uid", uid);
        passbackParams.put("stagePlanList", prePayReq.getStageOrderIdList());
        passbackParams.put("bizCode", LoanProductConstants.WECHATPAY_BIZ_CODE);
        passbackParams.put("lockSerial", lockSerial);

        QueryPlanListReq queryPlanListDto = QueryPlanListReq.builder()
                .planNoList(stagePlanNoList)
                .uid(uid)
                .build();
        List<StagePlanResp> stagePlanDtoList = loanOrderFeignClient.getPlanInfo(queryPlanListDto);
        if (CollectionUtils.isEmpty(stagePlanDtoList)) {
            throw new CjjClientException(ErrorResponseConstants.CANT_FIND_STAGE_ORDER_CODE, ErrorResponseConstants.CANT_FIND_STAGE_ORDER_MSG);

        }
        StagePlanResp stagePlan = loanOrderFeignClient.getRepayInfoStagePlan(stagePlanNoList.get(0));
        String bank = stagePlan.getBank();

        List<TransDetailBo> transDetailBos = Lists.newArrayList();
        Map<String, Object> orderDetailMap = Maps.newHashMap();

        PreRepaySubmitBo weChatPreRepaySubmitBo = weChatRepayService.getActualRepayAmount(uid, stagePlanNoList);
        if (earlySettleService.earlySettleSubmitSupported(uid, stagePlanNoList, PendingRepaymentTypeEnum.THIRTY_DAY.name())) {
            weChatRepayService.buildTransAndOrderDetailBySubmitBo(weChatPreRepaySubmitBo, transDetailBos, orderDetailMap, false);
        } else {
            buildTransAndOrderDetail(uid, stagePlanDtoList, transDetailBos, orderDetailMap);
        }

        Map<String, Object> resultMap = Maps.newHashMap();
        resultMap.put(PARAM_KEY_PRINCIPAL, weChatPreRepaySubmitBo.getActualRepayAmount());
        resultMap.put(PARAM_KEY_PASS_BACK_PARAM, passbackParams);
        resultMap.put(PARAM_KEY_BODY, "还呗-还款");
        resultMap.put(PARAM_CLIENT_IP, prePayReq.getClientIp());
        resultMap.put(PARAM_BIZ_CODE, bank);
        resultMap.put(TRANS_DETAIL, transDetailBos);
        resultMap.put(PARAM_ORDER_DETAIL, orderDetailMap);
        resultMap.put("pack", false);
        return resultMap;
    }

    private void buildTransAndOrderDetail(String uid, List<StagePlanResp> stagePlanDtoList, List<TransDetailBo> transDetailBos, Map<String, Object> orderDetailMap) {
        if (CollectionUtils.isEmpty(stagePlanDtoList)) {
            return;
        }
        String orderNo = stagePlanDtoList.get(0).getOrderNo();
        String stagePlanNo = stagePlanDtoList.get(0).getStagePlanNo();
        StagePlanResp stagePlan = loanOrderFeignClient.getRepayInfoStagePlan(stagePlanNo);
        String bank = stagePlan.getBank();

        boolean isRepayAny = BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo));
        Integer stage = pendingRepaymentService.getTotalStage(bank, orderNo);
        boolean isContainLastPlan = stagePlanDtoList.stream().anyMatch(stagePlanDto -> stage.equals(stagePlanDto.getStageNo()));
        //随借随还且结清
        if (isRepayAny && isContainLastPlan) {
            List<String> stagePlanNoList = stagePlanDtoList.stream().map(StagePlanResp::getStagePlanNo).collect(Collectors.toList());
            RepayTrialCalculationResp trialCalculationResp = repayAnyService.repayTrial(uid, stagePlanNoList);
            if (trialCalculationResp != null && org.apache.commons.collections4.CollectionUtils.isNotEmpty(trialCalculationResp.getPlanRepayTrialList())) {
                Map<Integer, Integer> planRepayMap = trialCalculationResp.getPlanRepayTrialList().stream().collect(Collectors.toMap(RepayTrialCalculationResp.PlanRepayTrial::getStageNo, RepayTrialCalculationResp.PlanRepayTrial::getAmount));
                for (StagePlanResp stagePlanDto : stagePlanDtoList) {
                    Integer stageRepayAmount = planRepayMap.get(stagePlanDto.getStageNo());
                    orderDetailMap.put(stagePlanDto.getStagePlanNo(), stageRepayAmount);
                    transDetailBos.add(TransDetailBo.builder()
                            .bizCode(bank)
                            .packed(false)
                            .stagePlanNo(stagePlanDto.getStagePlanNo())
                            .amount(stageRepayAmount)
                            .build());
                }
            }
        } else if (commonService.isSeamless(bank)) {
            //轻资产处理
            BankStageOrderBo bankGatewayOrder = pendingRepaymentService.getStageOrderFromBankGateway(bank, orderNo);
            for (StagePlanResp stagePlanDto : stagePlanDtoList) {
                BankStagePlanBo stagePlanBo = pendingRepaymentService.getSamePlanByStageNo(stagePlanDto.getStageNo(), bankGatewayOrder.getStagePlans());
                orderDetailMap.put(stagePlanDto.getStagePlanNo(), stagePlanBo.getTotalAmount());
                transDetailBos.add(TransDetailBo.builder()
                        .bizCode(bank)
                        .packed(false)
                        .stagePlanNo(stagePlanDto.getStagePlanNo())
                        .amount(stagePlanBo.getTotalAmount())
                        .build());
            }
        } else {
            //普通分期
            for (StagePlanResp stagePlanDto : stagePlanDtoList) {
                orderDetailMap.put(stagePlanDto.getStagePlanNo(), stagePlanDto.getLeftAmount());
                transDetailBos.add(TransDetailBo.builder()
                        .bizCode(bank)
                        .packed(false)
                        .stagePlanNo(stagePlanDto.getStagePlanNo())
                        .amount(stagePlanDto.getLeftAmount())
                        .build());
            }
        }
    }
}
