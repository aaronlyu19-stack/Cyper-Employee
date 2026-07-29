package cn.caijiajia.lendengine.service.impl.function;

import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.BankGateWayResult;
import cn.caijiajia.lendengine.common.bo.RepairBo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.LightStatusRepairReq;
import cn.caijiajia.lendengine.common.resp.LendSourceCodeQueryResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.RepairTypeEnum;
import cn.caijiajia.lendengine.domain.LendIpProxy;
import cn.caijiajia.lendengine.domain.LendIpProxyExample;
import cn.caijiajia.lendengine.domain.TLendRecord;
import cn.caijiajia.lendengine.lendapply.ILendApplyCommitService;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.repository.BizFlowRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendapply.util.LendStatusConditionUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.mapper.LendIpProxyMapper;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.job.LightOrderRepairJob;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.req.account.QueryPayChannelAccountInfoReq;
import cn.caijiajia.payment.common.req.account.QueryPayChannelAccountInfoResp;
import cn.caijiajia.payment.feignclient.AccountFeignClient;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zengxiaojie
 */
@Slf4j
@Component
public class LendFunctionService {

    public static final String DEFAULT_KEY = "default";
    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ILendApplyCommitService lendApplyCommitService;

    @Autowired
    private BizFlowRepository bizFlowRepository;

    @Autowired
    private LendApplyProxyRepository lendApplyProxyRepository;

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private FundConfigUtilService fundConfigUtilService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private LendPropertyValidator lendPropertyValidator;

    @Autowired
    private LightOrderRepairJob lightOrderRepairJob;

    @Autowired
    private AccountFeignClient accountFeignClient;

    @Autowired
    private LendIpProxyMapper lendIpProxyMapper;

    @Autowired
    private LendSourceService lendSourceService;

    @Autowired
    private Configs configs;

    @Autowired
    private FundConfigService fundConfigService;

    public void updateBxOrderEventStatus(String orderNo, String orderStatus, String bizSerial) {
        if (StringUtils.isBlank(bizSerial)) {
            LELog.warn(log, null, () -> LogPayLoad.of("闪付交易结果回调入参有误，缺少流水号字段", orderNo));
        }
        LendRecord lendRecord = lendRecordService.getByBizSerial(bizSerial, true);
        if (lendRecord == null) {
            if (bizFlowFinishedForBlock(bizSerial, orderNo)) {
                return;
            }
            List<TLendRecord> tLendRecords = lendRecordService.getRecords(orderNo);
            if (CollectionUtils.isEmpty(tLendRecords)) {
                LELog.warn(log, null, () -> LogPayLoad.of("闪付交易结果回调处理异常 , 未收到闪付交易提交请求", bizSerial, orderNo));
                throw ExceptionUtils.newClientException(ErrorRspCode.FLASH_PAY_BX_CALLBACK_REQ_ERROR);
            }

            Optional<TLendRecord> optionalLendRecord = tLendRecords.stream()
                    .filter(item -> !LendApplyStatus.isLent(item.getLendStatus()))
                    .findFirst();

            if (!optionalLendRecord.isPresent()) {
                LELog.warn(log, null, () -> LogPayLoad.of("闪付交易结果回调处理异常 , 交易已处理完毕，忽略重复的通知", bizSerial, orderNo));
                return;
            }
            TLendRecord tLendRecord = optionalLendRecord.get();
            lendRecord = modelMapper.map(tLendRecord, LendRecord.class);
        }

        // BizFlow新版业务流程处理
        if (lendRecord != null && LendApplyEntranceBuilder.useBizFlow(lendRecord.getLendSnapshot())) {
            LendApplyBo lendApplyBo = JSON.parseObject(lendRecord.getLendSnapshot(), LendApplyBo.class);
            // 此处lendApplyBizSerial作为lendRecordBizSerial传入，需注意
            lendApplyCommitService.receiveBxCallback(lendRecord.getBizSerial(), orderStatus, lendApplyBo.getExtField());
            return;
        }

        LeBizUtils.entryDeprecated(log, "闪付交易结果回调", null);
        throw ExceptionUtils.newClientException(ErrorRspCode.ENTRY_DEPRECATED, "闪付交易结果回调");
    }

    private boolean bizFlowFinishedForBlock(String bizSerial, String orderNo) {
        if (StringUtils.isBlank(bizSerial)) {
            LELog.warn(log, null, () -> LogPayLoad.of("闪付流程处理异常 , 未传入bizSerial", bizSerial, orderNo));
            return false;
        }
        return bizFlowRepository.selectOneNoException(BizFlowKeyEnum.LEND_APPLY_ENJOY_PAY_COMMIT, bizSerial)
                .filter(item -> item.getExecStatus() == BizFlowStatus.ERROR || item.getExecStatus() == BizFlowStatus.SUCCESS)
                .isPresent();
    }


    public void reverseOrder(String orderNo) {
        LendRecord lendRecord = lendRecordService.getByOrderNo(orderNo);
        LendApply lendApply = new LendApply();
        lendApply.setOrderNo(orderNo);
        lendApply.setApplyStatus(LendApplyStatus.lendFailed);
        lendApply.setStatusDesc("冲正置为失败");
        LendRecord updateLendRecord = new LendRecord();
        updateLendRecord.setBizSerial(lendRecord.getBizSerial());
        updateLendRecord.setLendStatus(LendStatus.lendFailed);
        updateLendRecord.setStatusDesc("冲正置为失败");
        lendApplyProxyRepository.updateStatusForRepair(lendApply, updateLendRecord);
    }

    public void lightRepair(LightStatusRepairReq req) {
        for (RepairBo repairBo : req.getRepairBos()) {
            if (!lightOrderRepair(repairBo)) {
                lightOrderRepairJob.addJob(repairBo);
            }
        }
    }

    /**
     * 轻资产订单修复接口
     *
     * @param repairBo 请求
     * @return true 需要重试 | false 不需要重试
     */
    public boolean lightOrderRepair(RepairBo repairBo) {
        try {
            lendPropertyValidator.validate(repairBo);
            RepairTypeEnum repairTypeEnum = getRepairTypeEnum(repairBo);
            if (repairTypeEnum == null) {
                repairBo.setFailReason("不支持的修复场景");
                return true;
            }
            LendApply lendApply = lendApplyService.getByOrderNo(repairBo.getOderNo(), false);
            if (lendApply == null) {
                repairBo.setFailReason("LE订单不存在");
                return true;
            }
            if (!LendStatusConditionUtils.LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_COMPLETED.contains(lendApply.getApplyStatus())) {
                repairBo.setFailReason("LE订单状态不正确");
                return true;
            }
            if (lendApply.getApplyStatus() == repairTypeEnum.getApplyStatus()) {
                LELog.warn(log, null, () -> LogPayLoad.of("无需修复", repairBo, repairTypeEnum, lendApply));
                return true;
            }
            if (!fundConfigUtilService.isLightAssetBank(lendApply.getAssetBank())) {
                repairBo.setFailReason("不支持的修复场景");
                return true;
            }
            LendRecord lendRecord = lendRecordService.getByOrderNo(repairBo.getOderNo());
            QueryTradeReq queryTradeReq = getQueryTradeReq(lendRecord, lendApply);
            Map<String, Object> queryResult = bankGatewayProxyService.queryTradeStatus(queryTradeReq);
            log.info("请求参数queryTradeReq:{}, 返回参数queryResultStatus:{}", JSONObject.toJSONString(queryTradeReq), queryResult);
            BankGateWayResult bankGateWayResult = JSONObject.toJavaObject(new JSONObject(queryResult), BankGateWayResult.class);
            TransResultStatus stageOrderStatus = TradeUtils.nvl(bankGateWayResult.getStageOrderStatus(), bankGateWayResult.getResult());
            if (stageOrderStatus == null || TransResultStatus.NOT_FOUND.equals(stageOrderStatus) || TransResultStatus.UNKNOWN.equals(stageOrderStatus)) {
                repairBo.setFailReason("资金订单状态不正确");
                return false;
            }
            LendApply updateLendApply = new LendApply();
            updateLendApply.setUid(lendApply.getUid());
            updateLendApply.setOrderNo(repairBo.getOderNo());
            updateLendApply.setApplyStatus(repairTypeEnum.getApplyStatus());
            updateLendApply.setStatusDesc("数据修复置为" + repairTypeEnum.getApplyStatus().getCaption());


            if (LendApplyStatus.isPayOff(repairTypeEnum.getApplyStatus())) {
                if (queryResult.get("bankStageOrderBo") == null || !repairTypeEnum.getQueryResultStatus().equals(JSON.parseObject(queryResult.get("bankStageOrderBo").toString(), BankStageOrderBo.class).getBankStatus())) {
                    repairBo.setFailReason("资金订单状态不正确");
                    // 结清时，返回借款成功同时需要重试
                    if (TransResultStatus.SUCCESS.equals(stageOrderStatus)) {
                        return false;
                    }
                    LELog.warn(log, null, () -> LogPayLoad.of("订单修复异常:资金订单状态不正确", repairBo, queryResult));
                    return true;
                }
            } else {
                if (!repairTypeEnum.getQueryResultStatus().equals(stageOrderStatus.name())) {
                    repairBo.setFailReason("资金订单状态不正确");
                    LELog.warn(log, null, () -> LogPayLoad.of("订单修复异常:资金订单状态不正确", repairBo, queryResult));
                    return true;
                }
            }
            LendRecord updateLendRecord = null;
            if (Objects.nonNull(lendRecord)) {
                updateLendRecord = new LendRecord();
                updateLendRecord.setBizSerial(lendRecord.getBizSerial());
                updateLendRecord.setStatusDesc(updateLendApply.getStatusDesc());
                LendStatus lendStatus = LendApplyStatus.isPayOff(repairTypeEnum.getApplyStatus()) ? LendStatus.lent : LendStatus.valueOf(repairTypeEnum.getApplyStatus().name());
                updateLendRecord.setLendStatus(lendStatus);
            }

            lendApplyProxyRepository.updateStatusForRepair(updateLendApply, updateLendRecord);
            return true;
        } catch (Exception e) {
            repairBo.setFailReason("未知原因");
            LELog.warn(log, e, () -> LogPayLoad.of("订单修复异常", repairBo));
            return false;
        }
    }

    private QueryTradeReq getQueryTradeReq(LendRecord lendRecord, LendApply lendApply) {
        QueryTradeReq queryTradeReq = new QueryTradeReq();
        if (Objects.isNull(lendRecord)) {
            queryTradeReq.setBizSerial(lendApply.getBizSerial());
            queryTradeReq.setStageOrderNo(lendApply.getOrderNo());
            queryTradeReq.setUid(lendApply.getUid());
            queryTradeReq.setBank(lendApply.getAssetBank());
        } else {
            queryTradeReq.setBizSerial(lendRecord.getBizSerial());
            queryTradeReq.setStageOrderNo(lendRecord.getOrderNo());
            queryTradeReq.setUid(lendRecord.getUid());
            queryTradeReq.setBank(lendRecord.getAssetBank());
        }
        return queryTradeReq;
    }

    private RepairTypeEnum getRepairTypeEnum(RepairBo bo) {
        for (RepairTypeEnum value : RepairTypeEnum.values()) {
            if (value.getSrcStatus().equals(bo.getOldOrderStatus()) && value.getStatus().equals(bo.getNewOrderStatus())) {
                return value;
            }
        }
        return null;
    }

    /**
     * 查询小贷余额
     *
     * @return 查询小贷余额
     */
    public Map<String, Long> queryFocusLoanBalance() {
        QueryPayChannelAccountInfoReq accountInfoReq = QueryPayChannelAccountInfoReq.builder().bizCode("FOCUS_LOAN").build();
        QueryPayChannelAccountInfoResp infoResp = null;
        try {
            infoResp = accountFeignClient.listPayChannelAccountInfo(accountInfoReq);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("小贷余额查询接口异常", accountInfoReq));
        }
        if (infoResp == null) {
            return new HashMap<>(0);
        }
        return infoResp.getAccountInfoList().stream().collect(Collectors.toMap(x -> x.getPayChannel() + x.getMerchId(), QueryPayChannelAccountInfoResp.AccountInfo::getBalance));
    }

    /**
     * 查询用户ip代理
     *
     * @param uid 用户uid
     * @return 用户ip代理
     */
    public List<String> getIpv6ProxyCode(String uid) {
        LendIpProxyExample lendIpProxyExample = new LendIpProxyExample();
        lendIpProxyExample.createCriteria()
                .andUidEqualTo(uid);
        List<LendIpProxy> lendIpProxies = lendIpProxyMapper.selectByExample(lendIpProxyExample);
        if (CollectionUtils.isEmpty(lendIpProxies)) {
            return null;
        }
        return lendIpProxies.stream().map(LendIpProxy::getProxyCode).distinct().collect(Collectors.toList());
    }

    /**
     * 查询用户ip代理对应数据
     *
     * @param uid 用户uid
     * @return 用户ip代理对应数据   code -> ip 对应关系
     */
    public Map<String, String> getIpv6ProxyCodeMap(String uid) {
        LendIpProxyExample lendIpProxyExample = new LendIpProxyExample();
        lendIpProxyExample.createCriteria()
                .andUidEqualTo(uid);
        List<LendIpProxy> lendIpProxies = lendIpProxyMapper.selectByExample(lendIpProxyExample);
        if (CollectionUtils.isEmpty(lendIpProxies)) {
            return null;
        }

        Map<String, String> map = new HashMap<>();
        for (LendIpProxy lendIpProxy : lendIpProxies) {
            map.put(lendIpProxy.getProxyCode(), lendIpProxy.getIpv6());
        }
        return map;
    }

    /**
     * 查询渠道
     *
     * @return 所有渠道名称列表
     */
    public LendSourceCodeQueryResp queryLendSource() {
        return LendSourceCodeQueryResp.builder().lendSourceCodeList(lendSourceService.getAllLendSourceCode()).build();
    }

    /**
     * 获取24利率试算灰度
     *   背景为36定价的客户展示为24%，24%是除去AMC成分反算出来的
     *
     * @param uid        用户uid
     * @param bank       银行
     * @param assetId    资金包 id
     * @param lendSource 渠道
     * @return 36期灰度
     */
    public boolean getTwentyFourTrialGray(String uid, String bank, String assetId, String lendSource) {
        if (LendSourceService.isApi(lendSource)) {
            return false;
        }
        if (StringUtils.isBlank(bank) || StringUtils.isBlank(assetId)) {
            return false;
        }
        ParameterThreadLocal.setUid(uid);
        // 根据资方获取24利率试算灰度
        Map<String, Boolean> trialAssetConfig = configs.getTrialAssetConfig();
        if (trialAssetConfig.containsKey(bank)) {
            return BooleanUtils.isTrue(trialAssetConfig.get(bank));
        }
        // 默认使用 default key
        return BooleanUtils.isTrue(trialAssetConfig.get(DEFAULT_KEY));
    }

    /**
     * 默认24借款利率
     */
    final BigDecimal twentyFourFeeRate = new BigDecimal("0.2399");
    /**
     * 最大利率
     */
    final BigDecimal maxFeeRate = new BigDecimal("0.3599");

    /**
     * 24试算利率获取
     * @param bank      资方
     * @param assetId   资金包
     * @return 24试算利率
     */
    public BigDecimal getTwentyFourFeeRate(String uid, String bank, String assetId) {
        try {
            // 1. 获取24试算利率配置
            ParameterThreadLocal.setUid(uid);
            Map<String, String> twentyFourFeeRateConf = configs.getTwentyFourFeeRateConf();
            if (twentyFourFeeRateConf == null || twentyFourFeeRateConf.isEmpty()) {
                // 配置为空返回默认利率
                return twentyFourFeeRate;
            }
            BigDecimal feeRate = null;
            if (StringUtils.isNotBlank(assetId) && twentyFourFeeRateConf.containsKey(assetId)) {
                // 2. 根据资金包获取24试算利率
                feeRate = new BigDecimal(twentyFourFeeRateConf.get(assetId));

            } else if (StringUtils.isNotBlank(bank) && twentyFourFeeRateConf.containsKey(bank)) {
                // 3. 根据资方获取24试算利率
                feeRate = new BigDecimal(twentyFourFeeRateConf.get(bank));
            } else if (StringUtils.isNotBlank(twentyFourFeeRateConf.get(DEFAULT_KEY))) {
                // 4. 默认使用 default key 获取24试算利率
                feeRate = new BigDecimal(twentyFourFeeRateConf.get(DEFAULT_KEY));
            }
            if (feeRate == null || feeRate.compareTo(BigDecimal.ZERO) <= 0 || feeRate.compareTo(maxFeeRate) > 0) {
                // 利率为空或不在 (0, maxFeeRate] 范围，则返回默认利率
                return twentyFourFeeRate;
            }
            return feeRate;
        } catch (Exception e) {
            log.warn("配置利率格式错误, uid：{}, bank：{}, assetId：{}", uid, bank, assetId, e);
        }
        // 5. 兜底使用默认配置
        return twentyFourFeeRate;
    }

}
