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
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.common.BankTokenService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 紫金农商还款试算
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.ZJRCBANK)
public class ZjrcbankRepayTrialServiceImpl implements DefaultRepayTrialService {

    private static final String REPAY_MODE = "repayMode";

    @Autowired
    private  StageOrderService stageOrderService;

    @Autowired
    private  StagePlanService stagePlanService;

    @Autowired
    private  CommonRepayTrialService commonRepayTrialService;

    @Autowired
    private  FundStandardCommonRepayTrialService fundStandardCommonRepayTrialService;

    @Autowired
    private  FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private  ObtainDataFlowService obtainDataFlowService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private Configs configs;

    @Autowired
    private BankTokenService bankTokenService;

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
                .isMargin(Boolean.FALSE)
                .bizSupport(BizSupportEnum.REPAY)
                .resultMap(repayTypeMap)
                .stageNoList(stageNoList)
                .repayReq(RepayReq.builder()
                        .bank(bank)
                        .uid(stageOrder.getUid())
                        .orderNo(stageOrderNo)
                        .cardNo(stageOrder.getLendCardNo())
                        .build())
                .build();
        // 有token的资方
        if (configs.getGetBankTokenInfo().containsKey(bank)) {
            repayTransBo.setAccessToken(bankTokenService.getBankToken(bank));
        }

        // 获取试算需要的参数
        JSONObject dataJson = new JSONObject();
        JSONObject selfJson = obtainDataFlowService.obtainDate(bank, ObtainTypeEnum.REPAY_TRAIL, repayTransBo);
        if(selfJson != null){
            dataJson.putAll(selfJson);
        }
        //紫金还款个性化数据组装
        getRepayMode(repayTypeMap,dataJson);
        //获取到借款时候的transLog
        TransLog lendTransLog = transLogService.selectLendLogByOrderNo(stageOrderNo, TransType.LEND.name());
        //该笔订单的放款成功时间
        dataJson.put("zjrcLendDate", DateUtils.dateToString(lendTransLog.getMerchDate(), DateStyle.YYYY_MM_DD));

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

    private void getRepayMode(Map<String, Integer> repayTypeMap,JSONObject dataJson){
        if(repayTypeMap.containsKey(RepayCheckEnum.SETTLE_ADVANCE.name())
                && Objects.equals(repayTypeMap.get(RepayCheckEnum.SETTLE_ADVANCE.name()).toString(),"1")){
            dataJson.put(REPAY_MODE,"02");
        }else if(repayTypeMap.containsKey(RepayCheckEnum.REPAY_ADVANCE.name())
                && Objects.equals(repayTypeMap.get(RepayCheckEnum.REPAY_ADVANCE.name()).toString(),"1")){
            dataJson.put(REPAY_MODE,"01");
        }else {
            dataJson.put(REPAY_MODE,"00");
        }
    }


}