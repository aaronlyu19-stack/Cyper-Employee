package cn.caijiajia.hbloandeal.service.lend;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.OrderInfo;
import cn.caijiajia.hbloandeal.bo.loan.ConfirmLendBo;
import cn.caijiajia.hbloandeal.common.bo.UserInfo;
import cn.caijiajia.hbloandeal.common.msg.InsureLendMsg;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.InsureFeignClient;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.hbloandeal.producer.InsureProducer;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.insure.common.Req.InsureCheckReq;
import cn.caijiajia.insure.common.Resp.InsureCheckResp;
import cn.caijiajia.insure.common.constant.BaseStatusEnum;
import cn.caijiajia.insure.common.constant.InsureConstant;
import cn.caijiajia.insure.common.msg.SimpleInsureMsg;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.loan.common.resp.order.StageOrderInfoResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanproduct.common.constant.LendStepEnum;
import cn.caijiajia.loanproduct.mapper.TransLogMapper;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class InsureService {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private InsureFeignClient insureFeignClient;

    @Autowired
    private LoanOrderFeignClientProxy loanStageOrderFeignClient;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private InsureProducer insureProducer;

    @Autowired
    private Configs configs;

    /**
     * 借款环节confirmLend节点的保险处理
     *
     * @param insureLendReq
     */
    public void doConfirmLendInsurance(InsureLendReq insureLendReq, String transLogId) {
        if (insureLendReq == null || CollectionUtils.isEmpty(insureLendReq.getInsureCodeList())) {
            return;
        }
        insureLendReq.setTransLogId(transLogId);
        //保险校验
        checkInsureSelect(insureLendReq.getInsureToken(), insureLendReq.getInsureCodeList(),null);

        //记录保险数据
        transLogService.insertTranslogExtend(insureLendReq.getOrderNo(), JSON.toJSONString(insureLendReq));
    }

    /**
     * 保险选择校验
     *
     * @param checkToken
     * @param insureCodes
     */
    public void checkInsureSelect(String checkToken, List<String> insureCodes, LendStepEnum lendStepEnum) {
        String developerMessage = null;
        if(LendStepEnum.loan_step_three.equals(lendStepEnum)){
            developerMessage = BlockedSenceConstants.LOAN_STEP_THREE_INSURE_CHECK_ERROR.toString();
        }else if(LendStepEnum.loan_step_end.equals(lendStepEnum)){
            developerMessage = BlockedSenceConstants.LOAN_STEP_END_INSURE_CHECK_FAIL.toString();
        }
        InsureCheckReq insureCheckReq = new InsureCheckReq();
        insureCheckReq.setCheckToken(checkToken);
        insureCheckReq.setInsureCodes(insureCodes);
        InsureCheckResp insureCheckResp = insureFeignClient.checkInsure(insureCheckReq);
        if (BaseStatusEnum.FAIL.equals(insureCheckResp.getStatus())) {
            throw new CjjClientException(ErrorResponseConstants.INSURE_MANDATORY_SELECTED_CODE, InsureConstant.INSURE_MANDATORY_SELECTED_MSG,developerMessage);
        }
    }

    /**
     * 借款成功后承保
     *
     * @param
     */
    public void doLendSuccessInsurance(InsureLendMsg lendMsg) {
        if (lendMsg == null || lendMsg.getInsureLendReq() == null
                || CollectionUtils.isEmpty(lendMsg.getInsureLendReq().getInsureCodeList())) {
            throw new CjjClientException(ErrorResponseConstants.EMPTY_INSURE_TYPE_ERROR_CODE,ErrorResponseConstants.EMPTY_INSURE_TYPE_ERROR_MSG);
        }
        String bank = lendMsg.getAssetBank();
        Map<String, Object> bankIsSupportInsure = configs.getBankIsSupportInsure();
        if (bankIsSupportInsure != null && bankIsSupportInsure.containsKey(bank)) {
            boolean isSupportInsure = Boolean.parseBoolean((String)bankIsSupportInsure.get(bank));
            if (!isSupportInsure) {
                throw new CjjClientException(ErrorResponseConstants.INSURE_BANK_NOT_SUPPORT_CODE,ErrorResponseConstants.INSURE_BANK_NOT_SUPPORT_MSG);
            }
        }
        SimpleInsureMsg simpleInsureMsg = buildSimpleInsureMsg(lendMsg);
        insureProducer.sendSimpleInsureMsg(simpleInsureMsg);
    }

    private SimpleInsureMsg buildSimpleInsureMsg(InsureLendMsg lendMsg){
        List<StagePlanBo> stagePlanResp = loanFeignClient.getPlanInfo(lendMsg.getOrderNo());
        //可能抛出空指针
        if(CollectionUtils.isEmpty(stagePlanResp) || lendMsg.getUserInfo() == null){
            throw new CjjClientException(ErrorResponseConstants.CANT_FIND_STAGE_ORDER_CODE,ErrorResponseConstants.CANT_FIND_STAGE_ORDER_MSG);
        }

        OrderInfo.PlanInfo planInfo = new OrderInfo.PlanInfo();
        planInfo.setRepaymentDate(stagePlanResp.get(0).getRepaymentDate());
        return buildSimpleInsureMsg(ConfirmLendBo.builder()
                .user(lendMsg.getUserInfo())
                .stage(lendMsg.getStage())
                .amount(lendMsg.getLendAmount())
                .orderNo(lendMsg.getOrderNo())
                .insureLendReq(lendMsg.getInsureLendReq())
                .stagePlanList(Lists.newArrayList(planInfo))
                .build());
    }

    private SimpleInsureMsg buildSimpleInsureMsg(ConfirmLendBo confirmLendBo){
        SimpleInsureMsg simpleInsureMsg = new SimpleInsureMsg();

        //基本信息
        UserInfo userInfo = confirmLendBo.getUser();
        simpleInsureMsg.setUid(userInfo.getUid());
        simpleInsureMsg.setEmail(userInfo.getEmail());
        simpleInsureMsg.setMobile(userInfo.getMobile());
        simpleInsureMsg.setUserName(userInfo.getName());
        simpleInsureMsg.setBirthdayStr(StringUtil.getBirthdayStrByIdNo(userInfo.getIdentificationNo()));
        simpleInsureMsg.setIdNo(userInfo.getIdentificationNo());
        simpleInsureMsg.setSex(StringUtil.getSexByIdNo(userInfo.getIdentificationNo()));

        //借款信息
        simpleInsureMsg.setStage(confirmLendBo.getStage());
        simpleInsureMsg.setOrderNo(confirmLendBo.getOrderNo());
        simpleInsureMsg.setLoanAmount(confirmLendBo.getAmount());

        //保险信息
        InsureLendReq insureLendReq = confirmLendBo.getInsureLendReq();
        List<String> codeList = insureLendReq.getInsureCodeList();
        List<SimpleInsureMsg.SimpleInsure> insures = Lists.newArrayList();
        for (String code: codeList) {
            SimpleInsureMsg.SimpleInsure simpleInsure = new SimpleInsureMsg.SimpleInsure();
            simpleInsure.setInsureCode(code);
            simpleInsure.setSinglePrice(confirmLendBo.getAmount());
            simpleInsure.setInsureMonths(confirmLendBo.getStage());
            insures.add(simpleInsure);
        }

        StageOrderInfoResp stageOrder = loanStageOrderFeignClient.getStageOrder(confirmLendBo.getOrderNo(), userInfo.getUid());
        List<StagePlanBo> loanStagePlans= loanFeignClient.getPlanInfo(stageOrder.getOrderNo());
        Date interestDate = stageOrder.getFirstInterestDate();
        simpleInsureMsg.setCodes(codeList);
        simpleInsureMsg.setInsures(insures);
        simpleInsureMsg.setLoanDate(interestDate);
        simpleInsureMsg.setFirstPaymentTime(loanStagePlans.get(0).getRepaymentDate());
        return simpleInsureMsg;
    }
}
