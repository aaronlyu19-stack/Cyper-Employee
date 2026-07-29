package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.bqd;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 青岛银行借款协议
 */
@Slf4j
@Service
@Deprecated
public class BqdqdjkxyESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucket;

    private static final String BQDBANK_BL_ZHX = "BQDBANK_BL_ZHX";

    private static final String BQDBANK_BL_ZHX_FDB = "BQDBANK_BL_ZHX_FDB";

    /**
     * 借款用途
     */
    public static Map<String, String> LOAN_PURPOSE = Maps.newHashMap();
    static {
        LOAN_PURPOSE.put("1", "住宅装修");
        LOAN_PURPOSE.put("2", "婚庆");
        LOAN_PURPOSE.put("3", "旅游");
        LOAN_PURPOSE.put("4", "教育费用");
        LOAN_PURPOSE.put("5", "个人其他消费性用途");
        LOAN_PURPOSE.put("6", "购大额耐用消费品");
        LOAN_PURPOSE.put("7", "个人其他消费性用途");
        LOAN_PURPOSE.put("8", "个人其他消费性用途");
    }

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        List<StagePlan> stagePlan = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        stagePlan.sort(Comparator.comparing(StagePlan::getStageNo));

        String s3Path = "esign/bqdbank.qdjkxy/" + stageOrderNo + ".pdf";
        String repair = "false";
        if (s3Service.doesObjectExist(contractBucket,s3Path)){
            repair = "true";
        }

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair(repair).build();
        Map<String, Object> params = Maps.newHashMap();
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);

        //协议编号
        params.put("contractNoNew", stageOrderNo);
        //签署日期
        params.put("singDay", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(new Date()));
        //用户名
        params.put("userName", userInfo.getName());
        //身份证号
        params.put("userIdNo", userInfo.getIdentificationNo());
        //地址
        params.put("userAddress", userInfo.getIdentAddress());
        //联系电话
        params.put("userMobile", userInfo.getMobile());
        //借款金额
        params.put("principle", amount);
        //借款期限
        params.put("totalStage", order.getTotalStage());
        //对客利率
        params.put("irrFeeRate",String.valueOf(lendForm.getAnnualFeeRate()));
        //资金成本
        String interRate = configurationService.getInterestRate(lendForm.getBank(), lendForm.getAssetId());
        log.info("青岛银行资金成本={}",interRate);
        BigDecimal interestRate = new BigDecimal(interRate);
        params.put("jkxyRate", interestRate.setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
        //借款用途明细
        if(order.getAssetId().equals(BQDBANK_BL_ZHX) || BQDBANK_BL_ZHX_FDB.equals(order.getAssetId())){
            params.put("usageloan", "个人经营");
        }else {
            params.put("usageloan", LOAN_PURPOSE.get(lendForm.getComUseType()) != null ? LOAN_PURPOSE.get(lendForm.getComUseType()) : "个人其他消费性用途");
        }
        // 借款卡
        CardVo lendCardVo = obtainCardService.getCardInfo(order.getLendCardNo());
        //账号
        params.put("lendCardNo", lendCardVo.getCardNo());
        //开户行
        params.put("lendCardBank", lendCardVo.getBankName());
        //分期期数
        params.put("stage", order.getTotalStage());
        //还款日
        params.put("repaymentDay", DateUtils.getDay(stagePlan.get(0).getRepayDate()));
        //还款卡
        CardVo creditCardVo = obtainCardService.getCardInfo(lendForm.getDebitCardNo());
        //账号
        params.put("repayCardNo", creditCardVo.getCardNo());
        //开户行
        params.put("repayCardBank", creditCardVo.getBankName());
        //账户名称
        params.put("thirdPartyAccountName", "上海数禾信息科技有限公司");
        params.put("loanStartDate", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        params.put("loanEndDate", DateUtils.dateToString(stagePlan.get(stagePlan.size() - 1).getRepayDate(), DateStyle.YYYY_MM_DD_CN));
        params.put("singDay", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));

        // LPR浮动费率信息
        LprQueryResult lprResult = defaultLprInfoResolveService.getLprInfo("AIBANK");
        // 基础费率
        String baseRate = new BigDecimal(lprResult.getBaseRate()).multiply(new BigDecimal("100"))
                .setScale(2, BigDecimal.ROUND_HALF_EVEN).toString();
        params.put("quotationrate", baseRate);
        // 浮动费率
        BigDecimal floatRate = interestRate.subtract(new BigDecimal(baseRate)).multiply(new BigDecimal(100))
                .setScale(0, BigDecimal.ROUND_HALF_EVEN);
        params.put("interestrate", floatRate);
        eSignMsg.setParam(params);
        log.info("BqdqdjkxyESignService.esignMsg = {}", JSONObject.toJSONString(eSignMsg));
        return eSignMsg;
    }

    static class BqdBusUtils {
        public static boolean isNewLendType(String type){
            return BusinessTypeEnum.BUSINESS_LOAN.toString().equals(type);
        }
    }
}
