package cn.caijiajia.hbloandeal.service.lendv2.prelend;

import cn.caijiajia.bankgateway.common.constant.fengjr.OpenAcctStatus;
import cn.caijiajia.bankgateway.common.req.OpenAcctReq;
import cn.caijiajia.bankgateway.common.resp.OpenAcctResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.hbloandeal.annotation.BuryingPoint;
import cn.caijiajia.hbloandeal.bo.BusinessSupplementRecord;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.service.BusinessSupplementRecordService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.user.UserService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.LAND_BANK_RATE_CASH_LENDRATEIRR;
import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.LAND_BANK_RATE_CASH_ORIGINFEERATE;

/**
 * DealAgreePbcAgreement - 资方开户逻辑
 *
 * @author: huang_jiangling
 * @date: 2019/12/3
 **/
@Service
public class OpenAccountResolver implements LendResolver<PreLendV2Req, PreLendV2Resp> {

    private static final String OPEN_ACCOUNT_FAILED = "OPEN_ACCOUNT_FAILED";
    private static final String OPEN_ACCOUNT_TO_RETRIAL = "OPEN_ACCOUNT_TO_RETRIAL";
    private static final String OPEN_ACCOUNT_SUCCESS = "OPEN_ACCOUNT_SUCCESS";
    private static final String OPEN_ACCOUNT_TOAST_SHOW_ALERT = "showAlert";
    private static final String OPEN_ACCOUNT_TOAST_MSG= "message";


    @Autowired
    private UserService userService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private BusinessSupplementRecordService recordService;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private AppletSupportService appletSupportService;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    public static String RE_TRIAL_BANK = "已为您重新匹配合作机构";


    @Override
    @BuryingPoint(type = UserLendBehaviorStepEnum.OPEN_ACCOUNT)
    public PreLendV2Resp resolveLendProcess(PreLendV2Req preLendV2Req) {

        String loanLifeToken = preLendV2Req.getLoanLifeToken();
        String assetBank = lendV2CacheService.getAssetBank(loanLifeToken);
        String bizType = lendV2CacheService.getBizType(loanLifeToken);

        //获取业务补件流水记录
        BusinessSupplementRecord record = recordService.queryRecord();

        List<String> needOpenAccountBanks = configs.getNeedOpenAccountBanks();
        if (!needOpenAccountBanks.contains(assetBank)) {
            lendPrepositionRecordService.lendSubmitOpenAccountRecord("0",null,null,loanLifeToken,false);
            return null;
        }

        return openAccount(preLendV2Req, loanLifeToken, assetBank, bizType, record);
    }

    /**
     * 需要走开户逻辑
     */
    @Nullable
    public PreLendV2Resp openAccount(PreLendV2Req preLendV2Req, String loanLifeToken, String assetBank, String bizType, BusinessSupplementRecord record) {
        String mobile = userService.getMobileByUid(preLendV2Req.getUid());
        OpenAcctReq openAcctReq = OpenAcctReq.builder().mobile(mobile).build();
        openAcctReq.setUid(preLendV2Req.getUid());
        openAcctReq.setSessionId(preLendV2Req.getSessionId());
        openAcctReq.setCardId(preLendV2Req.getLendCardId());
        openAcctReq.setBankEnum(assetBank);
        openAcctReq.setToken(preLendV2Req.getLoanLifeToken());
        openAcctReq.setAmount(preLendV2Req.getLendAmount());
        openAcctReq.setStage(preLendV2Req.getStage());
        openAcctReq.setBizType(bizType);
        openAcctReq.setAssetId(lendV2CacheService.getAssetProductId(loanLifeToken));

        //大地保险特殊开户处理
        List<String> specialBanks = configs.getSpecialBanksForLandInsure();
        if (CollectionUtils.isNotEmpty(specialBanks) && specialBanks.contains(assetBank)) {
            //目前大地保险需要特殊处理，传借款用途
            openAcctReq.setLoanUse(preLendV2Req.getLendPurposeMap() != null ? preLendV2Req.getLendPurposeMap().get(assetBank) : null);
            Map<String, BigDecimal> landBankRateMap = lendV2CacheService.queryLandBankCacheRate(preLendV2Req.getUid());
            if (MapUtils.isNotEmpty(landBankRateMap)) {
                openAcctReq.setLoanRate(landBankRateMap.get(LAND_BANK_RATE_CASH_ORIGINFEERATE));
                openAcctReq.setDiscountRate(landBankRateMap.get(LAND_BANK_RATE_CASH_LENDRATEIRR));
            }
            return handleSpecialBank(openAcctReq, preLendV2Req.isInsureSuccess(), record, loanLifeToken, assetBank);

        }

        OpenAcctResp openAcctResp = flowTraceProxyUtil.getBean(this.getClass()).openAccount(preLendV2Req.getUid(), preLendV2Req.getLoanLifeToken(), openAcctReq);
        if (OpenAcctStatus.SUCCESS.equals(openAcctResp.getOpenAcctStatus()) && StringUtils.isNotBlank(openAcctResp.getRedirectUrl())) {
            lendPrepositionRecordService.lendSubmitOpenAccountRecord("1", DateUtil.convert2Str(new Date(), DateUtil.NYRSFM), OpenAcctStatus.SUCCESS.name(), loanLifeToken, true);
            return PreLendV2Resp.builder()
                    .lendSubmitNextStep(LendSubmitNextStep.OPEN_ACCOUNT)
                    .openAccount(PreLendV2Resp.OpenAccount.builder().redirectUrl(openAcctResp.getRedirectUrl()).openAcctStatus(OPEN_ACCOUNT_SUCCESS).build())
                    .build();
        }
        if (!OpenAcctStatus.SUCCESS.equals(openAcctResp.getOpenAcctStatus())) {
            lendPrepositionRecordService.lendSubmitOpenAccountRecord("1", null, OpenAcctStatus.COMMON_FAILED.name(), loanLifeToken, true);
            return PreLendV2Resp.builder()
                    .lendSubmitNextStep(LendSubmitNextStep.OPEN_ACCOUNT)
                    .openAccount(PreLendV2Resp.OpenAccount.builder().openAcctStatus(OPEN_ACCOUNT_FAILED).failedInfo(openAcctResp.getFailedInfo()).build())
                    .build();
        }
        return null;
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_PRELEND_OPENACCOUNT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public OpenAcctResp openAccount(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String loanLifeToken, OpenAcctReq openAcctReq) {
        return bankGatewayProxyService.openAcct(openAcctReq);
    }

    /**
     * 当openAcctStatus是OPEN_ACCOUNT_SUCCESS，取redirectUrl，当redirectUrl不为空，进行H5开户，同时取showMoreBanksAlert中showAlert字段
     *  当showAlert字段是true:取message值，buttonMessage值显示对话框,
     *  当showAlert字段是false时，取message值，显示Toast <—— 此次大地保险固定取这条规则
     */
    private PreLendV2Resp handleSpecialBank(OpenAcctReq openAcctReq, boolean isInsureSuccess,BusinessSupplementRecord record,String loanLifeToken,String bank){
        //同一笔借款流程当投保有了结果，无论成功还是失败，下一次都不在走开户流程
         if (isInsureSuccess){
             record.setCompleteOpenAccountTimes(1);
             recordService.sendMetricsLogger(record);
             lendPrepositionRecordService.lendSubmitOpenAccountRecord("0",null,null,loanLifeToken,false);
             return null;
         }
         //小程序异常兜底策略(小程序借款不支持开户操作)
        if (appletSupportService.isHitGray()){
            return PreLendV2Resp.builder()
                    .lendSubmitNextStep(LendSubmitNextStep.OPEN_ACCOUNT_V2)
                    .openAccount(PreLendV2Resp.OpenAccount.builder().openAcctStatus(OPEN_ACCOUNT_TO_RETRIAL).failedInfo(RE_TRIAL_BANK).build())
                    .build();
        }
        //大地toast配置
        Map<String,String> toastInfo = configs.getOpenAccountToastInfo();
        OpenAcctResp openAcctResp = null;
         try {
              openAcctResp = flowTraceProxyUtil.getBean(this.getClass()).openAccount(openAcctReq.getUid(), loanLifeToken, openAcctReq);
         }catch (Exception e){
                //超时等异常情况也认为失败，开户失败需要重新试算，且重新试算必不是大地资方
             return PreLendV2Resp.builder()
                     .lendSubmitNextStep(LendSubmitNextStep.OPEN_ACCOUNT_V2)
                     .openAccount(PreLendV2Resp.OpenAccount.builder().openAcctStatus(OPEN_ACCOUNT_TO_RETRIAL).failedInfo(RE_TRIAL_BANK).build())
                     .build();
         }
         if (openAcctResp == null){
             return PreLendV2Resp.builder()
                     .lendSubmitNextStep(LendSubmitNextStep.OPEN_ACCOUNT_V2)
                     .openAccount(PreLendV2Resp.OpenAccount.builder().openAcctStatus(OPEN_ACCOUNT_TO_RETRIAL).failedInfo(RE_TRIAL_BANK).build())
                     .build();
         }
        if (OpenAcctStatus.SUCCESS.equals(openAcctResp.getOpenAcctStatus()) && StringUtils.isNotBlank(openAcctResp.getRedirectUrl())) {
            record.setOpenStatus(OpenAcctStatus.SUCCESS.name());
            record.setEnTerOpenAccountTimes(1);
            recordService.sendMetricsLogger(record);
            lendPrepositionRecordService.lendSubmitOpenAccountRecord("1",DateUtil.convert2Str(new Date(),DateUtil.NYRSFM),OpenAcctStatus.SUCCESS.name(),loanLifeToken,true);
            return PreLendV2Resp.builder()
                    .lendSubmitNextStep(LendSubmitNextStep.OPEN_ACCOUNT_V2)
                    .openAccount(PreLendV2Resp.OpenAccount.builder().redirectUrl(openAcctResp.getRedirectUrl()).openAcctStatus(OPEN_ACCOUNT_SUCCESS)
                            .backLimitCount(configs.getOpenAccountCloseFrequency())
                            .showMoreBanksAlert(PreLendV2Resp.OpenAccount.ShowMoreBanksAlert.builder()
                                    .showAlert(Boolean.valueOf(toastInfo.get(OPEN_ACCOUNT_TOAST_SHOW_ALERT)))
                                    .message(toastInfo.get(OPEN_ACCOUNT_TOAST_MSG))
                                    .build())
                            .bank(bank)
                            .build())
                    .build();
        }
        if (OpenAcctStatus.COMMON_FAILED.equals(openAcctResp.getOpenAcctStatus())){
            lendPrepositionRecordService.lendSubmitOpenAccountRecord("1",null,OpenAcctStatus.COMMON_FAILED.name(),loanLifeToken,true);
            return PreLendV2Resp.builder()
                    .lendSubmitNextStep(LendSubmitNextStep.OPEN_ACCOUNT_V2)
                    .openAccount(PreLendV2Resp.OpenAccount.builder().openAcctStatus(OPEN_ACCOUNT_TO_RETRIAL).failedInfo(RE_TRIAL_BANK).build())
                    .build();
        }
        lendPrepositionRecordService.lendSubmitOpenAccountRecord("0",null,null,loanLifeToken,false);
        return null;
    }
}
