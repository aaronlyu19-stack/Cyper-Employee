package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.sdictktrust;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.bo.GetLoanUseReq;
import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.sdictktrust.SdictktrustLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.ContractConstant.*;

/**
 * 国投泰康信托（三合一）：贷款合同信息表、贷款合同、还款代扣授权书
 */
@Service
public class SdictktrustDkhtContractEsignService implements IESignMsgSendService {

    private static final String SLASH = "/";

    @Resource(name = "commonQuotaHandleService")
    private IQuotaHandleService quotaHandleService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private FundCoreService fundCoreService;

    @Autowired
    private StageService stageService;

    @Autowired
    private SdictktrustLprInfoResolveService sdictktrustLprInfoResolveService;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.contract}")
    private String contractBucket;


    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        String stageOrderNo = lendForm.getStageOrderNo();
        //检查协议是否存在，存在就覆盖
        StageOrder stageOrder = stageService.queryStageOrderByStageOrderNo(stageOrderNo);
        String fileName = "esign/guotou_dkht/" + stageOrderNo + ".pdf";
        if(stageOrder.getAssetId().equals("SDICTKTRUST_1")) {
            fileName = "esign/guotou1_dkht/" + stageOrderNo + ".pdf";
        }
        String repair = "false";
        if (s3Service.doesObjectExist(contractBucket, fileName)) {
            repair = "true";
        }
        return EsignMsg.builder().bizSerial(lendForm.getStageOrderNo())
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair(repair)
                .param(buildParams(lendTransBo, userInfo)).build();
    }

    private Map<String, Object> buildParams(LendTransBo lendTransBo, UserApplyInfoResp userInfo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> params = Maps.newHashMap();
        params.put(USER_NAME, userInfo.getName());
        params.put(USER_ID_NO, userInfo.getIdentificationNo());
        params.put(USER_MOBILE, userInfo.getMobile());
        params.put(CONTRACT_NO_NEW, lendForm.getStageOrderNo());
        params.put(PRINCIPLE, MoneyUtil.fen2YuanString(lendForm.getAmount()));
        params.put(STAGE, String.valueOf(lendForm.getTotalStage()));

        JSONObject dataJson = quotaHandleService.obtainData(lendTransBo);
        //放款卡
        params.put(LEND_CARD_NO, lendForm.getCreditCardNo());
        params.put(CONTACT_ADDR, userInfo.getIdentAddress());
        params.put(USER_EMAIL, userInfo.getEmail());
        params.put(LEND_CARD_NAME, dataJson.get("credit_bankName"));
        JSONObject json = (JSONObject) dataJson.get("card");
        params.put(REPAY_CARD_NAME, json.get("bankName"));
        //还款卡
        params.put(REPAY_CARD_NO, lendForm.getDebitCardNo());

        BigDecimal annualFeeRate = lendForm.getAnnualFeeRate();
        params.put(FEE_RATE, toDecimalString(annualFeeRate));

        // LPR浮动费率信息
        LprQueryResult lprResult = sdictktrustLprInfoResolveService.getLprInfo();
        // 发布日期 yyyy-MM-dd
        String publishDate = lprResult.getPublishDate();
        // 基础费率
        String baseRateStr = lprResult.getBaseRate();
        BigDecimal baseRate = new BigDecimal(baseRateStr).multiply(new BigDecimal("100"));

        params.put(QUOTATION_RATE, toDecimalString(baseRate));
        params.put(PUBLISH_DATE, DateUtils.stringToString(publishDate, DateStyle.YYYY_MM_DD.getValue(),DateStyle.YYYY_M_D_CN.getValue()));
        params.put(INTEREST_RATE, toDecimalString(annualFeeRate.subtract(baseRate)));

        String loanUse = "个人消费";
        if(lendForm.getBizType().equals("CASH")) {
            List<GetLoanUseResp> loanUseResps = fundCoreService.getLoanUse(GetLoanUseReq.builder().bank(lendForm.getBank()).build());
            GetLoanUseResp useResp = loanUseResps.stream().filter(loanUseResp -> loanUseResp.getKey().equals(lendForm.getComUseType())).findFirst().orElse(null);
            if(useResp != null) {
                loanUse = useResp.getLabel();
            }
        }
        params.put(LOAN_USE, loanUse);
        DateFormat dateFormat = new SimpleDateFormat("yyyy年MM月dd日");
        if(lendTransBo.getLendProcess() == null || lendTransBo.getLendProcess().getLendResult() == null ||
                lendTransBo.getLendProcess().getLendResult().getActualLendDt() == null) {
            params.put(SIGN_DAY, dateFormat.format(new Date()));
        }else {
            params.put(SIGN_DAY, dateFormat.format(lendTransBo.getLendProcess().getLendResult().getActualLendDt()));
        }

        List<StagePlan> stagePlanList = stageService.queryStagePlansByStageOrderNo(lendForm.getStageOrderNo());
        for (int i = 0; i < stagePlanList.size(); i++){
            int stage = i+1;
            params.put(BANK_PLAN_REPAY_DATE+stage, dateFormat.format(stagePlanList.get(i).getRepayDate()));
            params.put(BANK_PLAN_TOTAL_AMOUNT+stage, MoneyUtil.fen2YuanString(stagePlanList.get(i).getTotalAmount()));
            params.put(BANK_PLAN_PRINCIPAL+stage, MoneyUtil.fen2YuanString(stagePlanList.get(i).getPrincipal()));
            params.put(BANK_PLAN_INTEREST+stage, MoneyUtil.fen2YuanString(stagePlanList.get(i).getInterest()));
        }

        //补齐12期参数
        for (int i = stagePlanList.size(); i < 12; i++){
            int stage = i+1;
            params.put(BANK_PLAN_REPAY_DATE+stage, SLASH);
            params.put(BANK_PLAN_TOTAL_AMOUNT+stage, SLASH);
            params.put(BANK_PLAN_PRINCIPAL+stage, SLASH);
            params.put(BANK_PLAN_INTEREST+stage, SLASH);
        }

        return params;
    }

    private String toDecimalString(BigDecimal bigDecimal) {
        if (bigDecimal == null) {
            return null;
        }
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(bigDecimal);
    }

}
