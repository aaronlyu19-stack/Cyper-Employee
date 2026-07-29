package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xwyh;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.ContractConstant.*;

/**
 * Created by zhanghao on 2019/7/12.
 */
@Service
public class XwyhGuaranteeContractService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CommonService commonService;


    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        ValidationLog validationLog = validationLogService.queryValidationLog(lendForm.getUid(), lendForm.getDebitCardNo());
        return EsignMsg.builder().bizSerial(lendForm.getStageOrderNo())
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false")
                .param(buildParams(lendForm, userInfo, validationLog, Optional.ofNullable(lendTransBo.getDataJson().get(CONTRACT_NO)).map(contractNo -> String.valueOf(contractNo)).orElse(lendForm.getStageOrderNo()))).build();
    }

    /**
     *  数禾服务费，这里取的是核心分期计划第一期的担保费
     * @return
     */
    private Map<String, Object> buildParams(LendForm lendForm, UserApplyInfoResp userInfo, ValidationLog validationLog, String contractNo) {
        Map<String, Object> params = Maps.newHashMap();
        params.put(USER_NAME, userInfo.getName());
        params.put(USER_ID_NO, userInfo.getIdentificationNo());
        params.put(USER_MOBILE, userInfo.getMobile());
        params.put(CONTRACT_NO_NEW, contractNo);
        params.put(PRINCIPLE, MoneyUtil.fen2YuanString(lendForm.getAmount()));
        params.put(STAGE, String.valueOf(lendForm.getTotalStage()));
        params.put(SHUHE_FUWUFEI_ALL, getGuaranteeFee(lendForm.getUid(),lendForm.getStageOrderNo()));
        params.put(LEND_CARD_NAME, Optional.ofNullable(validationLog).map(ValidationLog::getBankName).orElse(null));
        params.put(LEND_CARD_NO, lendForm.getDebitCardNo());
        params.put(CONTACT_ADDR, userInfo.getAddress());
        params.put(USER_EMAIL, userInfo.getEmail());
        params.put(SIGN_DAY, DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_CN));
        return params;
    }

    private String getGuaranteeFee(String uid,String stageOrderNo) {
//        Map<String, String> map = new HashMap<>();
//        map.put(ORDER_NO, stageOrderNo);
//        map.put(INCLUDE_PLAN, TRUE);
//        StageOrdersResp loanOrdersInfo = loanClient.getLoanOrdersInfo(map);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = commonService.getLoanOrdersInfoNew(uid, stageOrderNo);
        Integer guranteeFee = Optional.ofNullable(tnqBillRespFeignV2).map(TnqBillRespFeignV2::getLoanList).map(ordersInfos -> ordersInfos.get(0))
                .map(LoanInfoNewItemFeignV2::getGuaranteeFee).orElseThrow(() -> CommonExceptionFactory.systemException);
        // 将每一期的担保费存储起来
        saveWarrantyFee(tnqBillRespFeignV2, stageOrderNo);
        return MoneyUtil.fen2YuanString(guranteeFee);
    }

    private void saveWarrantyFee(TnqBillRespFeignV2 tnqBillRespFeignV2, String stageOrderNo) {
        Optional.ofNullable(tnqBillRespFeignV2).map(TnqBillRespFeignV2::getLoanList).map(ordersInfos -> ordersInfos.get(0))
                .map(LoanInfoNewItemFeignV2::getTermList).ifPresent(planInfos -> planInfos.stream().forEach(planInfo -> {
            StagePlan updatePlan = new StagePlan();
            updatePlan.setFee(planInfo.getBnpList().stream().filter(bnp-> BnpTypeEnum.GUARANTEE_FEE.name().equals(bnp.getBnpType())).findFirst().get().getOrigSchdAmt());
            stagePlanService.updatePlanByOrderNoAndStageNo(updatePlan, stageOrderNo, Integer.valueOf(planInfo.getTermNo()));
        }));
    }
}
