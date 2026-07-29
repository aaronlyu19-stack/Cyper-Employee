package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundDeductionMerchantNoConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.FundDeductionAccount;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.merchant.FundDeductionMerchantNoModule;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.repay.FundDeductionType;
import cn.caijiajia.fundcore.domain.FundDeductionRecord;
import cn.caijiajia.fundcore.domain.FundDeductionRecordExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.mapper.FundDeductionRecordMapper;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.BaseDbService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.resp.TransLogResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 资方扣款记录服务类
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundDeductionRecordService extends BaseDbService {

    @Autowired
    private FundDeductionRecordMapper fundDeductionRecordMapper;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 资方扣款记录落数
     *
     * @param repayTransBo 扣款流程上下文
     */
    public void saveFundDeductionRecordFormRepay(RepayTransBo repayTransBo) {
        // 判断资产属性，轻资产不落值
        boolean lightAssetFlag = fundConfigService.ifLightAsset(repayTransBo.getBank(), repayTransBo.getAssetId());
        if (lightAssetFlag) {
            log.info("资产为轻资产资方不落数{}-{}", repayTransBo.getBank(), repayTransBo.getAssetId());
            return;
        }

        try {
            // 先从trans_log查询，是扣款还是入账
            TransLog transLog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
            if (transLog == null || !TranType.REPAY.name().equals(transLog.getTransType())) {
                log.info("transLog记录为空或不是还款类型");
                return;
            }

            if (!repayTransBo.getBank().equals(transLog.getDeductChannel())
                    // 联合贷扣款，也需要落扣款表
                    && !BooleanUtils.isTrue(repayTransBo.getJointLoan())) {
                log.info("transLog不是资方扣款");
                return;
            }

            // 数据初始化
            FundDeductionRecord fundDeductionRecord = new FundDeductionRecord();
            fundDeductionRecord.setUid(repayTransBo.getUid());
            fundDeductionRecord.setBizSerial(repayTransBo.getBizSerial());
            fundDeductionRecord.setStageOrderNo(repayTransBo.getOrderNo());
            fundDeductionRecord.setBeginStage(transLog.getBeginStage());
            fundDeductionRecord.setEndStage(transLog.getEndStage());
            fundDeductionRecord.setLoanReceiptNo(repayTransBo.getLoanNo());

            fundDeductionRecord.setFund(repayTransBo.getBank());
            fundDeductionRecord.setAssetId(repayTransBo.getAssetId());
            fundDeductionRecord.setResult(TransResultStatus.UNKNOWN.name());

            fundDeductionRecordMapper.insertSelective(fundDeductionRecord);
        } catch (Exception e) {
            log.warn("保存资方扣款记录出错", e);
        }
    }


    /**
     * 更新扣款记录，为保证数据和trans_log一直，金额从trans_log获取
     * 主要更新状态、金额（扣款总金额，资方应收金额，数禾分账金额）、交易日
     *
     * @param repayTransBo 业务流程上下文
     */
    public void updateFundDeductionRecord(RepayTransBo repayTransBo) {
        TransLog transLog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
        if (transLog == null) {
            return;
        }

        log.info("资方扣款记录更新trans_log现在的数据是{}", JSON.toJSONString(transLog));
        try {
            FundDeductionRecordExample example = new FundDeductionRecordExample();
            initFundDeductionRecordExampleCriteria().apply(example)
                    .andStageOrderNoEqualTo(repayTransBo.getOrderNo())
                    .andBizSerialEqualTo(repayTransBo.getBizSerial());
            List<FundDeductionRecord> fundDeductionRecords = fundDeductionRecordMapper.selectByExample(example);
            if (fundDeductionRecords == null || fundDeductionRecords.isEmpty()) {
                return;
            }

            FundDeductionRecord originRecord = fundDeductionRecords.get(0);

            FundDeductionRecord updateFundDeductionRecord = new FundDeductionRecord();
            updateFundDeductionRecord.setId(originRecord.getId());

            // 设置扣款流水号
            updateFundDeductionRecord.setDeductionApplyNo(transLog.getSerialNo());

            // 设置扣款金额
            Optional.ofNullable(transLog.getAmount()).map(Integer::longValue).ifPresent(updateFundDeductionRecord::setDeductionAmount);

            // 判断是否是代运营模式
            Boolean paymentDeductFlag = Optional.ofNullable(repayTransBo.getDataJson())
                    .filter(m -> m.containsKey("paymentDeduct"))
                    .map(m -> m.get("paymentDeduct")).map(String::valueOf)
                    .map(Boolean::valueOf).orElse(false);

            // 区分扣款类型、扣款渠道
            if (repayTransBo.getCreditContractInfo() != null && repayTransBo.getCreditContractInfo().getChannel() != null) {
                updateFundDeductionRecord.setDeductionType(FundDeductionType.SHARE_AGREEMENT_NO.name());

                String channel = repayTransBo.getCreditContractInfo().getChannel();
                if (Objects.nonNull(repayTransBo.getRepayResult()) && StringUtils.isNotBlank(repayTransBo.getRepayResult().getDeductionChannel())){
                    channel = repayTransBo.getRepayResult().getDeductionChannel();
                }
                updateFundDeductionRecord.setChannel(channel);

            } else if (paymentDeductFlag.booleanValue()) {
                updateFundDeductionRecord.setDeductionType(FundDeductionType.PROXY_OPERATION.name());
                Optional.ofNullable(repayTransBo.getPaymentResult()).map(TransLogResp::getChannels).map(channels -> channels.get(0)).ifPresent(updateFundDeductionRecord::setChannel);

            } else {
                updateFundDeductionRecord.setDeductionType(FundDeductionType.CARD.name());
            }

            // 如果是通过共享协议号模式或代运营模式，设置分享扣款金额
            if (!FundDeductionType.CARD.name().equals(updateFundDeductionRecord.getChannel())) {
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
                FundDeductionAccount fundDeductionAccount = getSeparateAccount(repayTransBo.getBank(), repayTransBo.getAssetId(), updateFundDeductionRecord.getChannel(), stageOrder);
                if (fundDeductionAccount != null) {
                    updateFundDeductionRecord.setSeparateAccountsMerchantId(fundDeductionAccount.getAccountNo());
                    Map map = Optional.ofNullable(originRecord.getExtend()).map(str -> JSONObject.parseObject(str, Map.class)).orElseGet(HashMap::new);
                    map.put("merchantAccountId", fundDeductionAccount.getAccountId());
                    map.put("guaranteeModel", stageOrder.getGuaranteeModel());
                    updateFundDeductionRecord.setExtend(JSONObject.toJSONString(map));
                }
            }

            updateFundDeductionRecord.setResult(transLog.getResult());
            updateFundDeductionRecord.setTransBizDate(transLog.getMerchDate());

            // 更新金额成份
            RepayPlanItemBo repayPlan = repayPlanService.getRepayPlanByOrderNo(repayTransBo.getOrderNo(), transLog.getBeginStage());
            if (repayPlan.getExtraComponent() != null) {
                ClearingExtraComponentBo clearingExtraComponentBo = JSONObject.parseObject(repayPlan.getExtraComponent(), ClearingExtraComponentBo.class);
                updateFundDeductionRecord.setBankAmount(Optional.ofNullable(clearingExtraComponentBo.getBankAmount()).map(Integer::longValue).orElse(null));
                updateFundDeductionRecord.setShuheAmount(Optional.ofNullable(clearingExtraComponentBo.getShuheAmount()).map(Integer::longValue).orElse(null));
            }

            log.info("资方扣款记录更新请求参数{}", updateFundDeductionRecord);
            fundDeductionRecordMapper.updateByPrimaryKeySelective(updateFundDeductionRecord);
        } catch (Exception e) {
            log.warn("更新扣款记录出错", e);
        }
    }


    /**
     * 获取渠道对应的分账商户号
     *
     * @param fund
     * @param assetId
     * @param channel
     * @return
     */
    private FundDeductionAccount getSeparateAccount(String fund, String assetId, String channel, StageOrder stageOrder) {
        if (fund == null || assetId == null || channel == null || stageOrder == null) {
            return null;
        }

        FundDeductionMerchantNoConfig fundDeductionMerchantNoConfig = fundConfigService.getFundDeductionMerchantNoConfig(fund, assetId);

        log.info("还款环节配置资方{},资金包{},配置：{}", fund, assetId, fundDeductionMerchantNoConfig);
        FundDeductionMerchantNoModule fundDeductionMerchantNoModule = Optional.ofNullable(fundDeductionMerchantNoConfig)
                .map(FundDeductionMerchantNoConfig::getFundDeductionMerchantNoModule)
                .orElseGet(() -> {
                    log.info("接口取分账信息为空，通过confplus取分账商户号{}, {}", fund, assetId);
                    // 如果为空，则通过confplus兜底取值
                    FundDeductionMerchantNoConfig fundGuaranteeSeparateAccounts = fundWorkshopConfigClient.getFundGuaranteeSeparateAccounts(fund, assetId);
                    return Optional.ofNullable(fundGuaranteeSeparateAccounts)
                            .map(FundDeductionMerchantNoConfig::getFundDeductionMerchantNoModule)
                            .orElse(null);
                });

        // 分账信息允许为空，轻资产、无保费、分润资方都可以不用配
        FundDeductionAccount fundDeductionAccount = Optional.ofNullable(fundDeductionMerchantNoModule)
                .filter(merchantNoConfig -> CollectionUtils.isEmpty(merchantNoConfig.getOrderSettleModels()) || (!CollectionUtils.isEmpty(merchantNoConfig.getOrderSettleModels())
                        && merchantNoConfig.getOrderSettleModels().contains(stageOrder.getGuaranteeModel())))
                .map(FundDeductionMerchantNoModule::getChannelSeparateAccount)
                .map(m -> m.get(channel))
                .orElse(null);


        return fundDeductionAccount;
    }

}
