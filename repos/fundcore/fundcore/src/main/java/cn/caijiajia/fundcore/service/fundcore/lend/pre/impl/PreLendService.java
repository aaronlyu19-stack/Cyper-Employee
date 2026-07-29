package cn.caijiajia.fundcore.service.fundcore.lend.pre.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundPartner;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.dto.LendAndCreditDto;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.support.IBankSupportBizService;
import cn.caijiajia.fundcore.service.fundcore.lend.pre.IPreLendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.interest.ObtainAnnualInterestService;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.loanutil.constant.BankGatewayRespKey;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.GUARANTEE_FEE_POINTCUT_CHECK;
import static cn.caijiajia.fundcore.constant.ContractConstant.INSIDE_REASON;

/**
 * 放款前置处理
 *
 * @Author wangjingyuan
 * @Date 2019-05-10 11:39
 * @Version 1.0
 **/
@Slf4j
@Service
public class PreLendService implements IPreLendService {

    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    protected BankDockingProducer bankDockingProducer;
    @Autowired
    private ObtainAnnualInterestService annualInterestService;
    @Autowired
    private BfTaskThreadFactory threadFactory;
    @Autowired
    private IBankSupportBizService bankSupportBizService;
    @Autowired
    private Configs configs;
    @Autowired
    private LendLogService lendLogService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private StageService stageService;

    /**
     * 放款业务逻辑
     *
     * @param lendForm
     * @return
     */
    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_FIRST, contextSourceType = ContextSourceType.METHOD_PARAM)
    public Map<String, Object> lend(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendForm lendForm) {

        FundCoreLendFlowHelper.setBizData(lendForm);


        String serial = "lend" + lendForm.getBank() + lendForm.getUid();

        try {
            distributedLock.lock(serial);
            log.info("放款参数:{}", JSONObject.toJSONString(lendForm));
            Map<String, Object> result = Maps.newHashMap();
            // 判断资方是否支持放款
            if (!bankSupportBizService.isBankSupportBiz(lendForm.getBank(), BizSupportEnum.LEND)) {
                throw new CjjServerException(ErrorResponse.BANK_NOT_SUPPORTED_CODE,
                        ErrorResponse.BANK_NOT_SUPPORTED_MSG + lendForm.getBank());
            }

            // 获取资方的年利率
            //TODO:利率取lendform里的
            AnnualInterestReq req = AnnualInterestReq.builder().bank(lendForm.getBank()).bizType(lendForm.getBizType())
                    .uid(lendForm.getUid()).stageTerm(lendForm.getTotalStage()).productId(lendForm.getBizType())
                    .bizSerial(lendForm.getBizSerial())
                    .assetId(lendForm.getAssetId()).amount(lendForm.getAmount()).build();
            BigDecimal annualFeeRate = annualInterestService.getAnnualInterest(req);
            if (annualFeeRate != null) {
                lendForm.setAnnualFeeRate(annualFeeRate);
            }
            // 当缺少利率时提示错误
            if (lendForm.getAnnualFeeRate() == null) {
                throw new CjjClientException(ErrorResponse.RATE_NOT_EXIT_CODE, ErrorResponse.RATE_NOT_EXIT_MSG);
            }

            StageOrderStatus orderStatus = StageOrderStatus.UNKNOWN;

            FundConfigBasicConfig fundConfigBasicConfig = configurationService.getBasicConfig(lendForm.getBank(), lendForm.getAssetId());;

            try {

                orderStatus = beginLendProcess(lendForm, orderStatus, fundConfigBasicConfig);

            } catch (CjjClientException | CjjServerException ex) {
                log.warn("放款异常" + lendForm.getStageOrderNo(), ex);
                throw ex;
            } catch (Exception ex) {
                log.warn("放款异常" + lendForm.getStageOrderNo(), ex);
                throw new CjjServerException(ex);
            }

            // 前期校验通过，走业务流放款
            if (Objects.equals(StageOrderStatus.UNKNOWN, orderStatus)) {
                String bizKey = lendLogService.getBizKey(lendForm, Optional.ofNullable(fundConfigBasicConfig)
                        .map(FundConfigBasicConfig::getPartnerBasicConfigModule).orElseGet(() -> null));
                threadFactory.runTask(lendForm.getBizSerial(), bizKey, lendForm.getBank());
            }

            sendLendStartMsg(lendForm);
            result.put(BankGatewayRespKey.ORDER_STATUS_KEY, TransResultStatus.UNKNOWN);
            return result;
        } finally {
            distributedLock.unlock(serial);
        }
    }

    /**
     * 开始处理放款流程
     * 1.先校验联保模式下，资金配置中心配置是否有遗漏，有则抛出异常
     *
     * @param lendForm 放款参数
     * @param orderStatus 订单状态
     * @return
     */
    private StageOrderStatus beginLendProcess(LendForm lendForm, StageOrderStatus orderStatus, FundConfigBasicConfig fundConfigBasicConfig) {
        PartnerBasicConfigModule partnerBasicConfigModule = null;
        String message = null;
        // 枚举映射
        String fundLendModel = StringUtils.isBlank(lendForm.getFundLendMode()) ? null : CutLineModelEnum.valueOf(lendForm.getFundLendMode()).getModel();
        try {
            FundConfigFundPartner fundPartnerConfig = configurationService.getFundPartnerConfig(lendForm.getBank(), lendForm.getAssetId());
            // 轻资产不校验担保配置
            if (!Objects.equals(fundPartnerConfig.getAssetAttribute(), "lightAsset")) {
                // 如果是重资产，上游未传担保模式，默认订单失败处理
                orderStatus = StringUtils.isBlank(fundLendModel) ? StageOrderStatus.FAILED : orderStatus;


                // 获取联保配置
                if (fundConfigBasicConfig != null && fundConfigBasicConfig.getPartnerBasicConfigModule() != null && Objects.equals(orderStatus, StageOrderStatus.UNKNOWN)) {
                    partnerBasicConfigModule = fundConfigBasicConfig.getPartnerBasicConfigModule();
                    //检验：
                    //1：上游传的独立担保、断直连、不传，都默认独立担保
                    //担保开关未开，不校验，直接走放款，落无担保
                    //担保开关打开，没有配置独立担保，订单失败
                    //2：上游传的联保
                    //担保开关未开，订单失败
                    //担保开关打开，没有配置联合担保，订单失败
                    if (Boolean.TRUE.equals(partnerBasicConfigModule.getGuarantee())) {
                        List<String> guaranteeModelList = partnerBasicConfigModule.getGuaranteeModelList();
                        orderStatus = CollectionUtils.isNotEmpty(guaranteeModelList) && guaranteeModelList.contains(fundLendModel) ? StageOrderStatus.UNKNOWN : StageOrderStatus.FAILED;
                    } else {
                        // 开关未开，传的独立担保
                        fundLendModel = Objects.equals(CutLineModelEnum.NORMAL.getModel(), fundLendModel) ? CutLineModelEnum.UNSECURED.getModel() : fundLendModel;
                        // 开关未开，并且送的是联保，直接订单失败
                        orderStatus = Objects.equals(CutLineModelEnum.CUT_LINE_MODE_UNION.getModel(), fundLendModel) ? StageOrderStatus.FAILED : orderStatus;
                    }
                }

                //重资产增加保费切割点/或amc切割点利率配置,如果保费切割点/或amc切割点未配置正确直接返回放款失败
                FundConfigLendConfig lendConfig = configurationService.getLendConfig(lendForm.getBank(), lendForm.getAssetId());
                if (lendConfig != null
                        && lendConfig.getFundBasicConfigModule() != null
                        && configs.getBankProperties().containsKey(GUARANTEE_FEE_POINTCUT_CHECK)
                        && configs.getBankProperties().get(GUARANTEE_FEE_POINTCUT_CHECK) != null
                        && configs.getBankProperties().get(GUARANTEE_FEE_POINTCUT_CHECK).containsKey(lendForm.getBank())
                        && configs.getBankProperties().get(GUARANTEE_FEE_POINTCUT_CHECK).get(lendForm.getBank()) != null) {
                    BigDecimal guaranteeFeePointcut = lendConfig.getFundBasicConfigModule().getGuaranteeFeePointcut();
                    BigDecimal amcFeePointcut = lendConfig.getFundBasicConfigModule().getAmcFeePointcut();
                    Map<String, Object> pointMap = configs.getBankProperties().get(GUARANTEE_FEE_POINTCUT_CHECK);
                    if (MapUtils.isNotEmpty(pointMap) && pointMap.containsKey(lendForm.getBank())) {
                        Object pointcutObj = pointMap.get(lendForm.getBank());
                        if (pointcutObj instanceof List) {
                            List<String> pointlist = (List<String>) pointcutObj;
                            //保费切割点配置不相同
                            boolean guaranteeFeeMisconfigured = guaranteeFeePointcut != null &&
                                    pointlist.stream().noneMatch(point ->
                                            new BigDecimal(point).compareTo(guaranteeFeePointcut) == 0);
                            if (guaranteeFeeMisconfigured) {
                                orderStatus = StageOrderStatus.FAILED;
                                message = INSIDE_REASON + "保费切割点配置错误,请更正配置后重新发起!";
                            }
                            boolean amcFeeMisconfigured = amcFeePointcut != null &&
                                    pointlist.stream().noneMatch(point ->
                                            new BigDecimal(point).compareTo(amcFeePointcut) == 0);
                            if (amcFeeMisconfigured) {
                                orderStatus = StageOrderStatus.FAILED;
                                message = INSIDE_REASON + "AMC切割点配置错误,请更正配置后重新发起!";
                            }
                        } else if (guaranteeFeePointcut != null && (new BigDecimal(configs.getBankProperties().get(GUARANTEE_FEE_POINTCUT_CHECK).get(lendForm.getBank()).toString()).compareTo(guaranteeFeePointcut) != 0)) {
                            //兼容改动配置为list前逻辑
                            orderStatus = StageOrderStatus.FAILED;
                            message = INSIDE_REASON + "保费切割点配置错误,请更正配置后重新发起!";
                        }
                    }
                }

                if (configs.getBankAssetidList().containsKey(CommonConstant.CHECK_NO_PAYOFF_ORDER_FUND)
                        && configs.getBankAssetidList().get(CommonConstant.CHECK_NO_PAYOFF_ORDER_FUND).contains(lendForm.getBank())){
                    List<String> list = Lists.newArrayList(OrderStatusExEnum.UNKNOWN.name(), OrderStatusExEnum.LENDING.name());
                    List<StageOrder> stageOrders = stageService.queryStageOrderByUidAndFundStatus(lendForm.getUid(), list);
                    if (CollectionUtils.isNotEmpty(stageOrders)){
                        orderStatus = StageOrderStatus.FAILED;
                        message= INSIDE_REASON + "该用户存在在贷订单";
                    }
                }

            } else {
                // 轻资产为空
                fundLendModel = null;
            }
        } catch (Exception e) {
            log.warn("获取担保模式失败");
        }

        lendLogService.preLendInfo(lendForm, orderStatus, partnerBasicConfigModule, fundLendModel,message);

        return orderStatus;
    }

    /**
     * 推送放款开始消息
     *
     * @param lendForm
     */
    private void sendLendStartMsg(LendForm lendForm) {
        LendAndCreditDto dto = LendAndCreditDto.builder()
                .stageOrderNo(lendForm.getStageOrderNo())
                .assetId(lendForm.getAssetId())
                .bank(lendForm.getBank())
                .amount(lendForm.getAmount())
                .bizSerial(lendForm.getBizSerial())
                .lendStartTime(new Date())
                .lendStatus(TransResultStatus.UNKNOWN)
                .type(TranType.LEND)
                .uid(lendForm.getUid())
                .build();
        bankDockingProducer.sendLendAndCreditMsg(dto);
    }

}
