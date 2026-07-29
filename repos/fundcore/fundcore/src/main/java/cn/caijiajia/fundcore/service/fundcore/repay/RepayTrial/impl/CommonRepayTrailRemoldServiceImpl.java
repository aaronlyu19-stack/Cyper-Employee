package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundconfig.common.workshop.constant.RepayTrialSceneEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * /commonRepayTrial改造
 * 原有不调用commonRepayTrial的，此次改为by场景调用
 *
 * @author liuchenglong
 * @date 2024/06/06/17:51
 */

@Slf4j
@Service
@RequiredArgsConstructor
@SupportBank(value = BankEnum.XYXJ, supportBanks = {BankEnum.ZXXWDBANK})
public class CommonRepayTrailRemoldServiceImpl implements DefaultRepayTrialService {

    private final StageOrderService stageOrderService;
    private final StagePlanService stagePlanService;
    private final CommonRepayTrialService commonRepayTrialService;
    private final FundStandardCommonRepayTrialService fundStandardCommonRepayTrialService;

    private final FundGatewayAdaptor fundGatewayAdaptor;

    private final ObtainDataFlowService obtainDataFlowService;

    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        List<StagePlan> stagePlanList = stagePlanService
                .getStagePlansByOrderNoAndStageNo(commonRepayTrialReq.getStageNoList(),
                        commonRepayTrialReq.getOrderNo());
        Pair<Boolean, RepayTrialSceneEnum> invokeResult = commonRepayTrialService.needInvokeFundRepayTrial(stagePlanList);

        // 如果不需要调用资方试算，则直接返回stagePlanList的总金额
        if (!Objects.equals(invokeResult.getLeft(), Boolean.TRUE)) {
            Integer repayAmount = stagePlanList.stream().mapToInt(v -> v.getPrincipal() + v.getInterest()).sum();
            return CommonRepayTrialResp.builder()
                    .orderNo(commonRepayTrialReq.getOrderNo())
                    .repayAmount(repayAmount)
                    .bank(commonRepayTrialReq.getBank())
                    .balanceItemList(new ArrayList<>())
                    .build();
        }

        // 试算场景参数获取
        String bank = commonRepayTrialReq.getBank();
        String stageOrderNo = commonRepayTrialReq.getOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        // 请求的扩展参数
        Map<String, Object> ext = commonRepayTrialReq.getExt();
        // 是否提前结清
        boolean isSettle = ext != null && ext.containsKey("settle") ? (Boolean) ext.get("settle") : false;

        List<Integer> stageNoList = commonRepayTrialReq.getStageNoList();

        // 如果是结清，查所有未结清的分期
        if (isSettle) {
            stagePlanList = stagePlanService.getPlansByOrderNoAndFundStatus(stageOrderNo, StagePlanStatusEnum.LENDING.name());
            stageNoList = stagePlanList.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
            commonRepayTrialReq.setStageNoList(stageNoList);
        }
        Map<String, Integer> repayTypeMap = fundStandardCommonRepayTrialService.getRepayScene(stagePlanList, stageNoList, stageOrder);

        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(bank)
                .loanNo(stageOrder.getLoanReceiptNo())
                .amount(commonRepayTrialReq.getTrialAmount())
                .orderNo(stageOrder.getStageOrderNo())
                .uid(stageOrder.getUid())
                .resultMap(repayTypeMap)
                .stageNoList(stageNoList)
                .repayReq(RepayReq.builder()
                        .bank(bank)
                        .uid(stageOrder.getUid())
                        .orderNo(stageOrderNo)
                        .cardNo(stageOrder.getLendCardNo())
                        .build())
                .repayTrialSource("INTERFACE_CALL")
                .build();

        // 获取试算需要的参数
        JSONObject dataJson = obtainDataFlowService.obtainDate(bank, ObtainTypeEnum.REPAY_TRAIL, repayTransBo);

        repayTransBo.setDataJson(dataJson);

        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.REPAY_TRIAL,
                JSON.toJSONString(repayTransBo), RepayTrialResp.class);
        if (repayTrialResp == null || !StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
        }
        return CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .repayAmount(repayTrialResp.getTrialAmount().intValue())
                .bank(commonRepayTrialReq.getBank())
                .balanceItemList(new ArrayList<>())
                .build();
    }
}
