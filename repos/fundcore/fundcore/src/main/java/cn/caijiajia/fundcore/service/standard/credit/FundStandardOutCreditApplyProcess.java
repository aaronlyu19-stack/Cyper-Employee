package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.constant.rediskey.RedisKey;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.enums.yuecai.ycenum.YcTransCodeEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.applyprop.IpGpsService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.CreditApplyServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.*;

/**
 * 授信申请
 * @author zengxiaojie
 */

@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_APPLY)
public class FundStandardOutCreditApplyProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {

    @Autowired
    private CreditApplyServiceFactory creditApplyServiceFactory;
    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private Configs configs;

    @Autowired
    private UploadDataService uploadDataService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private IpGpsService ipGpsService;

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.CREDIT, FundTransFLowStatusEnum.START);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        FundTransFlowContext fundTransFlowContext = super.buildBeforeContext(processContext, lendTransBo);
        fundTransFlowContext.setBizNo(lendTransBo.getLendProcess().getCreditApplyNo());
        return fundTransFlowContext;
    }

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_CREDIT_APPLY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();

        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();

        //重资产在授信申请时候也将资方授信号更新到stage_order表的credit_apply_no字段中去
        //不灰度
        //&& standardGrayChecker.support(StandardBusinessTypeEnum.HEAVY_ASSET_CREDIT_APPLY_NO_SAVE_AT_CREDIT_APPLY.name(), lendForm.getBank(), uid,lendForm.getAssetId())
        if (fundConfigService.ifHeavyAsset(lendForm.getBank(), lendForm.getAssetId())) {
            stageOrderService.saveCreditApplyNoToStageOrder(uid, orderNo, creditApplyNo);
        }

        // 文件流, 如果配置了对应的银行编码，则把身份证OCR、活体图片塞到申请字段里直接传给资方
        UploadFaceImageInfoBo uploadFaceImageInfoBo = null;
        if (configs.getCreditNeedToUploadPicIo().contains(bankSupport)) {
            uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                    .bank(lendForm.getBank())
                    .idCard(lendTransBo.getLendProcess().getIdCard())
                    .name(lendTransBo.getLendProcess().getCustName())
                    .build();
            uploadDataService.uploadDataForPic(lendForm, uploadFaceImageInfoBo);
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
                    .lendProcessParam(lendTransBo.getLendProcess())
                    .uploadFaceImageInfoBo(uploadFaceImageInfoBo)
                    .creditMobile(lendTransBo.getSparklingStrategyOutBo().getFundConfiguration().getCreditMobile())
                    .creditBizDate(lendTransBo.getCreditBizDate())
                    .creditApplyInvokeDate(lendTransBo.getCreditApplyInvokeDate())
                    .contractNameList(lendTransBo.getContractNames())
                    .maxFundInterestRate(lendTransBo.getMaxFundInterestRate())
                    .build();

            // 授信申请处理，并返回结果
            result = creditApplyService.applyCredit(lendForm, creditApplyInfo);

            // 如果返回结果为空，则设置为处理中状态
            if (result == null) {
                result = CreditApplyResult.builder()
                        .uid(lendForm.getUid()).bank(bankSupport)
                        .applyNo(creditApplyNo).status(StatusEnum.PROCESS)
                        .applyDate(new Date())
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
            // 设置输入项，走查询路线
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS,
                    result.getStatus() == StatusEnum.SUCCESS ? StatusEnum.SUCCESS : StatusEnum.PROCESS);

            // 输入项调用查询，如果有缓存，清除缓存
            creditInfoService.deleteCreditAccountStatusCache(uid, lendTransBo.getBank(),lendTransBo.getAssetId());
        } catch (Exception e) {
            log.warn("用户授信异常,uid={},orderNo={}", uid, orderNo, e);
            // 设置输入项，走查询分支，确认结果
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);
        }

        return createSuccessProcessResult();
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

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
