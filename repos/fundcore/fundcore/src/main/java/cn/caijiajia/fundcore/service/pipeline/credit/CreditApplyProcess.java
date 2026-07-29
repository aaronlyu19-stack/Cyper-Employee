package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.yuecai.ycenum.YcTransCodeEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.applyprop.IpGpsService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.credit.CreditApplyServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CREDIT_APPLY_NO;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;

/**
 * 授信申请process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 17:09
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_APPLY)
public class CreditApplyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CreditApplyServiceFactory creditApplyServiceFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private UploadDataService uploadDataService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private ContractTransitService contractTransitService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private IpGpsService ipGpsService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_CREDIT_APPLY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    /**
     * 授信申请
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();
        //文件流
        UploadFaceImageInfoBo uploadFaceImageInfoBo = null;

        // 获取序列号并保存到数据库中
        String creditApplyNo;
        if (configs.getSupportPreCrtCreditApplyNoBank().contains(bankSupport)) {
            // 授信申请号在授信process之前已生成，目前使用场景：一次授信多次用信，需要在授信前使用授信申请号做些操作

            if (lendTransBo.getLendProcess() != null && !Strings.isNullOrEmpty(lendTransBo.getLendProcess().getCreditApplyNo())) {
                // 授信申请号
                creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
            } else {
                creditApplyNo = sequenceUtil.getSeqNo(bankSupport, BizSupportEnum.CREDIT);
            }
        } else {
            creditApplyNo = sequenceUtil.getSeqNo(bankSupport, BizSupportEnum.CREDIT);
        }
        lendTransBo.getDataJson().put(CREDIT_APPLY_NO, creditApplyNo);
        Optional.ofNullable(lendTransBo.getAccessToken()).ifPresent(token -> lendTransBo.getDataJson().put(TOKEN, token));
        if (!Strings.isNullOrEmpty(creditApplyNo)) {
            creditInfoService.saveCreditApplyNoToCreditInfo(lendTransBo.getCreditInfoCondition(), creditApplyNo);
            //重资产在这个时候也将资方授信号更新到credit_apply_no字段中去
            //不灰度
            //&& standardGrayChecker.support(StandardBusinessTypeEnum.HEAVY_ASSET_CREDIT_APPLY_NO_SAVE_AT_CREDIT_APPLY.name(), lendForm.getBank(), uid,lendForm.getAssetId())
            if (fundConfigService.ifHeavyAsset(lendForm.getBank(), lendForm.getAssetId()) ) {
                stageOrderService.saveCreditApplyNoToStageOrder(uid, orderNo, creditApplyNo);
            }
        }
        if (configs.getCreditNeedToUploadPicIo().contains(bankSupport)) {
            uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                    .bank(lendForm.getBank())
                    .idCard(lendTransBo.getLendProcess().getIdCard())
                    .name(lendTransBo.getLendProcess().getCustName())
                    .build();
            uploadDataService.uploadDataForPic(lendForm, uploadFaceImageInfoBo);
        }
        //授信阶段异步上传文件
        if (configs.getCreditNeedToUploadEsign().containsKey(bankSupport)) {
            log.info("{}}开始异步上传影像文件和授信协议", bankSupport);
            if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank())){
                //设置协议传输节点，衔接标准协议流程
                context.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT.name());
                context.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
                context.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
                context.addFact(DecisionInputConstant.CREDIT_NEED_TO_UPLOAD_ESIGN,YesNoEnum.YES);
            }else{
                String bizKey = configs.getCreditNeedToUploadEsign().get(bankSupport);
                lendTransBo.getLendProcess().setDocTime(new Date());
                String bizSerial = String.join("_", lendForm.getStageOrderNo(), "CREDIT", "UPLOAD");
                bizFlowFactory.createBizFlow(bizKey, bizSerial, Maps.newHashMap(), lendTransBo);
            }
        }
        ICreditApplyService creditApplyService = creditApplyServiceFactory.getService(bankSupport);
        CreditApplyResult result;
        try {

            //授信申请调用前等待3s，待授信影像件上传完成（临时方案）
            if(creditApplySleepSwitch(lendTransBo.getBank(),lendTransBo.getAssetId())){
                long creditApplySleepTime = getCreditApplySleepTime(lendTransBo.getBank());
                if(creditApplySleepTime > 0){
                    Thread.sleep(creditApplySleepTime);
                }
            }
            String pausedKey = redisSerivce.setBizFlowPausedTime(lendTransBo.getCreditAndLendPausedRedisKey(), lendTransBo.getBank(), context.getBizSerial(), BizSupportEnum.CREDIT_QUERY.name());
            lendTransBo.setCreditAndLendPausedRedisKey(pausedKey);
            lendTransBo.setCreditApplyInvokeDate(new Date());

            //此处重置ip以及gps相关信息--进行漂洗
            Map<String, String> randomIpGpsMap = ipGpsService.resetIpOrGps(lendTransBo);
            //放款申请的时候需要用到,放款申请的时候会重新取数,授信申请和放款申请保持一致
            if (randomIpGpsMap != null && !randomIpGpsMap.isEmpty()) {
                context.getFacts().putIfAbsent("randomIpGpsMap", randomIpGpsMap);
            }

            CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                    .uid(uid).orderNo(orderNo).bank(bankSupport).applyNo(creditApplyNo)
                    .amount(lendForm.getAmount()).stageTerm(lendForm.getTotalStage())
                    .prodCode(lendForm.getAssetId()).dataJson(lendTransBo.getDataJson())
                    .linkedTransferReq(lendTransBo.getTransferSeq())
                    .applyDt(new Date())
                    .uploadFaceImageInfoBo(uploadFaceImageInfoBo)
                    .lendProcessParam(lendTransBo.getLendProcess())
                    .maxFundInterestRate(lendTransBo.getMaxFundInterestRate())
                    .build();

            // 授信申请处理，并返回结果
            result = creditApplyService.applyCredit(lendForm, creditApplyInfo);

            // 如果返回结果为空，则设置为处理中状态
            if (result == null) {
                result = CreditApplyResult.builder()
                        .uid(lendForm.getUid()).bank(bankSupport)
                        .applyNo(creditApplyNo).status(StatusEnum.PROCESS)
                        .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg(String.format(ErrorResponse.RESPONSE_BLANK_MSG, YcTransCodeEnum.CREDIT_APPLY.getServiceName()))
                        .build();
            } else {
                result.setUid(lendForm.getUid());
                result.setBank(bankSupport);
            }

            // 设置授信申请时间
            if (result.getApplyDate() == null) {
                result.setApplyDate(new Date());
            }
            // 将授信结果存储到上下文中
            lendTransBo.getLendProcess().setCreditResult(result);
            //京东金条针对授信申请单失效处理
            // 设置输入项，走查询路线
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS,
                    result.getStatus() == StatusEnum.SUCCESS ? StatusEnum.SUCCESS : StatusEnum.PROCESS);

            // 授信申请完，清除缓存
            creditInfoService.deleteCreditAccountStatusCache(uid, lendTransBo.getBank(),lendTransBo.getAssetId());
        } catch (CjjClientException ex) {
            log.warn(String.format("用户%s的放款订单%s授信异常", uid, orderNo), ex);
        } catch (Exception e) {
            log.warn(String.format("用户%s的放款订单%s授信异常", uid, orderNo), e);
            // 设置输入项，走查询路线确认结果
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 授信申请调用前等待3s（临时方案）
     *
     * @param bank 资方
     * @param assetId 资金包
     * @return 是否需要等待
     */
    private boolean creditApplySleepSwitch(String bank, String assetId) {
        Map<String, Map<String, Object>> bankProperties = configs.getBankProperties();
        if (bankProperties == null || !bankProperties.containsKey(bank)) {
            return false;
        }
        Map<String, Object> bankConfig = bankProperties.get(bank);
        if (!bankConfig.containsKey("creditApplySleepAssetId")) {
            return false;
        }
        // 获取信用申请sleep-assetId列表
        List<String> creditApplySleepAssetId = (List<String>) bankConfig.get("creditApplySleepAssetId");
        if (CollectionUtils.isEmpty(creditApplySleepAssetId)) {
            return false;
        }
        // 检查资产ID是否在列表中
        return creditApplySleepAssetId.contains(assetId);
    }

    /**
     * 授信申请调用前等待时间
     *
     * @param bank 资方
     * @return 等待时间
     */
    private long getCreditApplySleepTime(String bank) {
        long creditApplySleepTime = Optional.ofNullable(configs.getBankProperties().get(bank))
                .map(map -> map.get("creditApplySleepTime"))
                .map(value -> Long.parseLong(value.toString()))
                .orElse(0l);

        return creditApplySleepTime; // 默认值
    }

}

