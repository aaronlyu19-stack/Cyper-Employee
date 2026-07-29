package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision;

import cn.caijiajia.applycenter.common.constant.FundFlowSceneEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LightLendRouteWayEnum;
import cn.caijiajia.lendengine.common.constant.MagicQueryConstants;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.req.LightTradeStrategyInfo;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.PollingBanksBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteService;
import cn.caijiajia.lendengine.service.lend.v3.MagicQueryFunctionService;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.NumberArithmeticUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.payment.common.req.QueryChannelContractStatusReq;
import cn.caijiajia.payment.common.resp.ChannelContractInfoResp;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LightReRouteSupportService {

    private static final String EMPTY_MAGIC_VALUE = "";
    @Autowired
    private CouponFeignClient couponFeignClient;
    @Autowired
    private ValidationFeignClient validationFeignClient;
    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;
    @Autowired
    private LightLendRouteService lightLendRouteService;
    @Autowired
    private MagicQueryFunctionService magicQueryFunctionService;
    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    /**
     * 构建交易策略信息
     *
     * @param facts        包含各种事实数据的Map
     * @param input        借款申请的输入信息
     * @param lendApplyBo  借款申请的业务对象
     * @param lendRouteWay 借款路由方式
     * @return 返回构建完成的交易策略信息对象
     */
    public LightTradeStrategyInfo buildTradeStrategyInfo(Map<String, Object> facts, LendApplyCommitInput input, LendApplyBo lendApplyBo, String lendRouteWay) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.getLendRecordDataBo();
        LightTradeStrategyInfo strategyInfo = new LightTradeStrategyInfo();
        strategyInfo.setExtInputField(facts);
        //策略场景
        strategyInfo.setLendRouteWay(lendRouteWay);

        // 借款金额
        strategyInfo.setDecisionLendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo));

        // 分期
        strategyInfo.setDecisionLendStage(BizFlowFieldGetter.stage(input, lendApplyBo));

        // 券前利率
        strategyInfo.setDecisionReqBeforeFeeRate(NumberArithmeticUtils.feeRateByScaleDown(
                        lendRecordDataBo.getAnnualFeeRate(), 4)
                .toPlainString());

        // 券后利率
        strategyInfo.setDecisionReqAfterFeeRate(NumberArithmeticUtils.feeRateByScaleDown(
                        lendRecordDataBo.getActualAnnualFeeRate(), 4)
                .toPlainString());

        // 业务类型 和 业务类型标签
        buildBizTypeAndTag(input, strategyInfo);

        // 券类型
        buildCouponType(input, strategyInfo);

        // 客户签约的还呗支付通道和协议号
        buildChannelContractInfo(input, strategyInfo);

        // 所属银行列表
        buildCardBankInfo(input, strategyInfo);

        // 重转轻-原重资产失败原因
        buildH2LFailReason(lendRouteWay, lendApplyBo, strategyInfo, facts);

        // 做过轻资方协议支付的资方
        strategyInfo.setLgtRepayBank(getAlreadyLightAgreementBanks(input));

        // 已经轮询过的资方列表
        List<PollingBanksBo> pollingBanksBos = lendApplyBo.fetchPollingBanksBos();
        strategyInfo.setPollingBanks(pollingBanksBos.stream().map(PollingBanksBo::getAssetId).collect(Collectors.toList()));

        return strategyInfo;
    }

    /**
     * 构建借呗卡银行信息
     *
     * @param input        借呗申请提交的输入参数，包含业务序列号和借呗卡ID
     * @param strategyInfo 轻量级交易策略信息，设置借呗卡所属银行名称
     */
    private void buildCardBankInfo(LendApplyCommitInput input, LightTradeStrategyInfo strategyInfo) {
        // 安全获取借呗卡信息
        CardBo lendCard = lendBizCacheProxyService.safetyLendCard(input.getBizSerial(), input.getLendCardId(), null);
        // 设置借呗卡所属银行名称到策略信息中
        strategyInfo.setCardBank(lendCard.getBankName());
    }

    /**
     * 根据输入参数构建业务类型和标签信息。
     * <p>
     * 该方法会将输入的业务类型转换为名称形式，并根据输入的业务类型标签设置策略信息的业务类型标签列表。
     *
     * @param input        包含业务类型和业务类型标签信息的输入对象。
     * @param strategyInfo 用于存储业务类型和业务类型标签的策略信息对象。
     */
    private void buildBizTypeAndTag(LendApplyCommitInput input, LightTradeStrategyInfo strategyInfo) {
        // 设置业务类型为输入业务类型的名称
        strategyInfo.setBizType(input.getBizType().name());
        // 如果业务类型标签非空，将其按逗号分隔并设置为策略信息的业务类型标签列表
        String bizTypeTag = input.getBizTypeTag();
        if (StringUtils.isNotEmpty(bizTypeTag)) {
            strategyInfo.setBizTypeTag(Arrays.asList(bizTypeTag.split(",")));
        }
    }


    /**
     * 构建渠道合约信息
     * 该方法根据用户的UID和渠道卡ID，获取渠道合约信息，并将这些信息填充到策略信息对象中。
     *
     * @param input        包含用户UID和其它必要信息的输入对象。
     * @param strategyInfo 需要填充渠道合约信息的策略信息对象。
     */
    private void buildChannelContractInfo(LendApplyCommitInput input, LightTradeStrategyInfo strategyInfo) {
        // 根据用户ID和渠道卡ID获取渠道合约信息响应对象
        ChannelContractInfoResp channelContractInfoResp = getChannelContractInfoResp(input.getUid(), getChannelCardId(input));
        // 检查获取的合约信息是否不为空且合约列表不为空
        if (null != channelContractInfoResp && CollectionUtils.isNotEmpty(channelContractInfoResp.getContractInfoList())) {
            List<String> contractNoList = channelContractInfoResp.getContractInfoList().stream().map(ChannelContractInfoResp.ContractInfo::getContractNo).collect(Collectors.toList());
            List<String> channelList = channelContractInfoResp.getContractInfoList().stream().map(ChannelContractInfoResp.ContractInfo::getThirdPartyChannel).collect(Collectors.toList());
            strategyInfo.setRepayNo(contractNoList);
            strategyInfo.setRepayCardNoSignChannels(channelList);
        }
    }


    /**
     * 根据输入的贷款申请信息，构建优惠券类型信息。
     * 该方法会根据输入的优惠券ID，查询优惠券详情，并将优惠券类型设置到策略信息中。
     *
     * @param input        提交的贷款申请信息，包含可能的优惠券ID。
     * @param strategyInfo 贷款策略信息，用于接收设置的优惠券类型。
     */
    private void buildCouponType(LendApplyCommitInput input, LightTradeStrategyInfo strategyInfo) {
        // 如果输入的优惠券ID不为空，尝试查询优惠券详情
        if (StringUtils.isNotEmpty(input.getCouponId())) {
            CouponVo couponDetails = couponFeignClient.getCouponDetails(input.getCouponId());
            // 如果查询到有效的优惠券详情，设置优惠券类型到策略信息中
            if (null != couponDetails) {
                strategyInfo.setCouponType(couponDetails.getType());
            }
        }
    }


    /**
     * 构建重转轻流程，重资产失败原因
     * <p>
     * 该方法用于根据特定的贷款路由方式和贷款申请状态，设置重贷轻还策略的失败原因。
     * 主要针对重贷转轻贷的路由方式，根据贷款申请是否被拒绝，设置不同的失败原因。
     *
     * @param lendRouteWay 贷款路由方式，用于判断是重贷转轻贷的方式
     * @param lendApplyBo  贷款申请对象，用于判断贷款申请是否被拒绝
     * @param strategyInfo 轻交易策略信息对象，用于设置失败原因
     */
    private void buildH2LFailReason(String lendRouteWay, LendApplyBo lendApplyBo, LightTradeStrategyInfo strategyInfo, Map<String, Object> facts) {
        if (isHeavyToLight(facts, lendRouteWay, lendApplyBo)) {
            // 如果贷款申请被拒绝，则设置失败原因为贷款申请被拒绝
            if (BizFlowFieldGetter.loanAuditRejected(lendApplyBo)) {
                strategyInfo.setHeavyFailReason(FundFlowSceneEnum.LOAN_LIGHT_HEAVY_REJECTED.name());
            } else {
                // 如果贷款申请未被拒绝，则设置失败原因为贷款申请失败
                strategyInfo.setHeavyFailReason(FundFlowSceneEnum.LOAN_LIGHT_HEAVY_LENDFIALED.name());
            }
        }
    }

    /**
     * 判断是否为重转轻场景。
     * 该方法用于确定当前贷款申请是否属于从重资产转换为轻资产的场景。通过检查一系列条件来作出判断。
     *
     * @param facts        业务事实集合，包含关键业务信息。
     * @param lendRouteWay 贷款路由方式，用于标识贷款申请的来源或处理路径。
     * @param lendApplyBo  贷款申请业务对象，包含贷款申请的详细信息。
     * @return 如果满足任一重转轻条件，则返回true；否则返回false。
     */
    private boolean isHeavyToLight(Map<String, Object> facts, String lendRouteWay, LendApplyBo lendApplyBo) {
        // 代表重转轻，重建轻资产订单进来的
        if (null != facts.get(BizFlowFactEnum.HEAVY_TO_LIGHT_F_REASON.getKey())) {
            return true;
        }

        // 代表首次重转轻
        if (LightLendRouteWayEnum.HVY_TO_LGT.name().equals(lendRouteWay)) {
            return true;
        }

        // 代表重转轻轮询
        return StringUtils.isNotEmpty(lendApplyBo.getHeavyActualAnnualFeeRate());
    }


    /**
     * 获取已做过协议的资方列表。
     *
     * @param input 输入参数，包含借记卡ID（lendCardId）和还款卡ID（repayCardId）。
     *              如果借记卡ID为空，则使用还款卡ID进行查询。
     * @return 返回已做过协议的银行列表。如果没有做过任何协议，或者查询失败，返回null。
     */
    private List<String> getAlreadyLightAgreementBanks(LendApplyCommitInput input) {
        try {
            String lendCardId = LEUtils.nvl(input.getLendCardId(), input.getRepayCardId());
            Map<String, String> resultMap;
            Object obj = featureQueryServiceDelegator.getFeatureValueCard(lendCardId, MagicQueryConstants.MAGIC_QUERY_ALREADY_LIGHT_FUND_ROUTE_KEY);
            if (EMPTY_MAGIC_VALUE.equals(obj)) {
                return null;
            }
            if (obj instanceof String) {
                resultMap = JSON.parseObject(obj.toString(), Map.class);
            } else {
                resultMap = (Map<String, String>) obj;
            }
            if (MapUtils.isEmpty(resultMap)) {
                return null;
            }
            List<String> resultList = resultMap.entrySet().stream()
                    .filter(entry -> "1".equals(entry.getValue()))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(resultList)) {
                return resultList;
            }
        } catch (Exception e) {
            log.warn("构建支持的轻资产协议资方列表异常: input-{}", JSON.toJSONString(input), e);
        }
        return null;
    }


    /**
     * 获取渠道卡ID。
     * 该方法会首先检查输入对象的还款卡ID是否为空，如果不为空，则返回还款卡ID；
     * 如果还款卡ID为空，则返回贷款卡ID。
     *
     * @param input 包含贷款申请信息的输入对象，其中包含了还款卡ID和贷款卡ID。
     * @return 返回非空的卡ID，优先返回还款卡ID，如果还款卡ID为空则返回贷款卡ID。
     */
    private String getChannelCardId(LendApplyCommitInput input) {
        // 检查并返回非空的还款卡ID，否则返回贷款卡ID
        if (StringUtils.isNotEmpty(input.getRepayCardId())) {
            return input.getRepayCardId();
        }
        return input.getLendCardId();
    }

    /**
     * 获取渠道合约信息响应
     *
     * @param uid    用户标识，用于指定查询的用户
     * @param cardId 卡标识，用于指定查询的卡
     * @return ChannelContractInfoResp 渠道合约信息的响应对象
     */
    public ChannelContractInfoResp getChannelContractInfoResp(String uid, String cardId) {
        // 构造查询合约状态的请求对象，并设置用户ID和卡ID
        QueryChannelContractStatusReq contractStatusReq = new QueryChannelContractStatusReq();
        contractStatusReq.setUid(uid);
        contractStatusReq.setCardId(cardId);

        // 调用远程服务，查询签约合约信息
        return validationFeignClient.querySignContractInfo(contractStatusReq);
    }


    /**
     * 构建LightLendRouteReq对象。
     *
     * @param input        包含贷款申请信息的输入参数。
     * @param strategyInfo 包含交易策略信息的对象。
     * @return 构建完成的LightLendRouteReq对象。
     */
    public LightLendRouteReq buildLightLendRouteReq(LendApplyCommitInput input, LightTradeStrategyInfo strategyInfo) {
        LightLendRouteReq lightLendRouteReq = new LightLendRouteReq();
        // 设置基础信息
        lightLendRouteReq.setBizSerial(input.getBizSerial());
        lightLendRouteReq.setAssetType(AssetTypeEnum.LIGHT.name());
        lightLendRouteReq.setUid(input.getUid());
        lightLendRouteReq.setBizType(input.getBizType().name());
        lightLendRouteReq.setLendSource(LendSourceService.transferToAlias(input.getLendSource()));
        lightLendRouteReq.setBank(input.getBank());
        lightLendRouteReq.setAssetId(input.getAssetId());
        // 设置特定字段
        lightLendRouteReq.setRejectLightPreLoan(false);
        lightLendRouteReq.setAllowPreLoan(1);
        lightLendRouteReq.setHasLightAccount(true);
        // 设置交易策略信息
        lightLendRouteReq.setTradeStrategyInfo(strategyInfo);
        return lightLendRouteReq;
    }


    /**
     * 执行轻资产交易路由
     *
     * @param lightLendRouteReq 轻资产交易路由请求对象，包含交易策略信息等
     * @return LendRouteV3Resp 轻资产交易路由响应对象，包含交易结果等
     */
    public LendRouteV3Resp doLightRoute(LightLendRouteReq lightLendRouteReq) {
        // 获取交易策略指定的路由方式
        String lendRouteWay = lightLendRouteReq.getTradeStrategyInfo().getLendRouteWay();
        // 调用服务进行交易路由处理
        LendRouteV3Resp lendRouteV3Resp = lightLendRouteService.lendRoute(lightLendRouteReq);

        // 非生产环境时，记录交易流程输出结果
        log.info(lendRouteWay + "轻资产交易流程输出结果:{}", JSONObject.toJSONString(lendRouteV3Resp, SerializerFeature.DisableCircularReferenceDetect));

        // 当交易路由处理失败时，记录警告信息
        if (!lendRouteV3Resp.isSuccess()) {
            log.warn(lendRouteWay + "过轻资产交易流程返回失败");
        }

        return lendRouteV3Resp;
    }


    /**
     * 从贷款路由响应中获取可用的银行信息。
     *
     * @param lendRouteV3Resp 贷款路由V3响应对象，包含银行信息列表。
     * @return BankInfoBo 银行信息业务对象。如果给定的贷款路由响应为null，或者其中的银行信息列表为空或不包含可用的银行信息，则返回null。
     */
    public BankInfoBo fetchBankInfo(LendRouteV3Resp lendRouteV3Resp, LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        // 检查输入的贷款路由响应对象是否为null
        if (null == lendRouteV3Resp) {
            return null;
        }
        // 获取银行信息列表
        List<BankInfoBo> banksInfo = lendRouteV3Resp.getBanksInfo();
        // 检查银行信息列表是否为空
        if (CollectionUtils.isEmpty(banksInfo)) {
            return null;
        }
        // 从银行信息列表中筛选出可用的银行信息，并返回第一个可用的银行信息，如果没有找到则返回null
        List<BankInfoBo> bankInfoBos = banksInfo.stream()
                .filter(BankInfoBo::isEnable)
                .filter(x -> isOriginalBank(input, x))
                .filter(x -> isPollingBank(lendApplyBo, x)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bankInfoBos)) {
            return null;
        }
        return bankInfoBos.get(0);
    }

    /**
     * 判断是否为原始资方
     * 该方法用于在贷款申请流程中，检查当前处理的银行是否是最初申请时的银行。如果申请人最初选择的银行和当前处理的银行不一致，
     * 表明出现了非预期的银行切换，这可能是一个异常情况。
     *
     * @param input      贷款申请的输入信息，包含申请人选择的银行信息。
     * @param bankInfoBo 当前处理的银行信息。
     * @return 如果当前处理的银行是申请人最初选择的银行，则返回false，表示出现异常；否则返回true，表示正常。
     */
    private boolean isOriginalBank(LendApplyCommitInput input, BankInfoBo bankInfoBo) {
        if (StringUtils.isEmpty(input.getBank())) {
            log.warn("轻资产轮询流程，策略异常，首次失败资方为空");
            return true;
        }
        if (input.getBank().equals(bankInfoBo.getBank())) {
            log.warn("轻资产轮询流程，策略异常，首次失败资方不应该出现在轮询资方列表里: 流水-{},当前资方信息-{}", input.getBizSerial(), JSON.toJSONString(bankInfoBo));
            return false;
        }
        return true;
    }


    /**
     * 检查当前银行信息是否已经被轮询过。
     * <p>
     * 该方法会从LendApplyBo中获取所有轮询中的银行信息，然后检查当前银行信息是否在这些轮询中的银行信息里。
     * 如果当前银行信息已经在轮询中，则返回false，表示不需要重复轮询；否则，返回true，表示可以进行轮询。
     * </p>
     *
     * @param lendApplyBo 提供轮询中的银行信息的对象。
     * @param bankInfoBo  当前需要检查的银行信息对象。
     * @return boolean 如果当前银行信息未被轮询过，则返回true；如果已经轮询过，则返回false。
     */
    private boolean isPollingBank(LendApplyBo lendApplyBo, BankInfoBo bankInfoBo) {
        List<PollingBanksBo> pollingBanksBos = lendApplyBo.fetchPollingBanksBos();
        // 检查是否有轮询中的银行信息
        if (CollectionUtils.isEmpty(pollingBanksBos)) {
            return true;
        }
        // 检查当前银行是否已经在轮询中的资方信息里
        boolean alreadyPolling = pollingBanksBos.stream().filter(PollingBanksBo::isPolling)
                .anyMatch(pollingBanksBo -> pollingBanksBo.getAssetId().equals(bankInfoBo.getAssetId()));
        if (alreadyPolling) {
            log.warn("轻资产轮询流程，策略异常，当前资方已经轮询过: 流水-{},当前资方信息-{}", lendApplyBo.getParentBizSerial(), JSON.toJSONString(bankInfoBo));
            return false;
        }
        return true;
    }


    /**
     * 重建银行信息
     * 该方法用于根据提供的上下文和银行信息对象，重建贷款申请中的银行路由信息。
     *
     * @param context    提供贷款申请业务上下文，包含贷款申请的具体信息。
     * @param bankInfoBo 银行信息业务对象，包含银行相关的详细信息。
     *                   该方法不返回任何值。
     */
    public void rebuildBankInfo(LendApplyCommitContext context, BankInfoBo bankInfoBo, LendRouteV3Resp result) {
        // 创建一个新的银行路由信息实例，并设置其基础属性
        LendApplyBo.BankRoute.RouteBankInfo routeBankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
        // 设置为有效
        routeBankInfo.setValid(Boolean.TRUE);
        routeBankInfo.setBizSerial(IDUtils.genId());
        routeBankInfo.setAssetId(bankInfoBo.getAssetId());
        routeBankInfo.setBank(bankInfoBo.getBank());
        routeBankInfo.setAnnualFeeRate(bankInfoBo.getAnnualFeeRate());
        routeBankInfo.setIsLightPreLoan(result.isLightPreLoan());
        // 将新创建的银行路由信息设置到贷款申请的银行路由中
        context.getLendApplyBo().fetchBankRoute().setBankInfo(routeBankInfo);
    }

    /**
     * 判断当前路由是否重转轻和轻资产轮询场景
     *
     * @param processContext 包含业务流程上下文的 ProcessContext 对象，用于获取事实数据和业务序列号。
     * @return boolean 如果当前路由方式为从重资产到轻资产，则返回 true；否则返回 false。
     */
    public boolean h2LAndPollingScene(ProcessContext<LightLendRouteContext> processContext) {
        try {
            Map<String, Object> facts = processContext.getFacts();
            if (MapUtils.isEmpty(facts)) {
                return false;
            }
            if (StringUtils.equalsAny(String.valueOf(facts.get("lendRouteWay")), LightLendRouteWayEnum.HVY_TO_LGT.name(), LightLendRouteWayEnum.POLL.name())) {
                return true;
            }
        } catch (Exception e) {
            log.warn("轻资产路由构建节点-h2LScene构建异常:bizSerial-{}", processContext.getBizSerial(), e);
        }
        return false;
    }

    /**
     * 构建当前银行的轮询设置
     * 该方法用于根据提供的银行信息和贷款申请信息，创建并设置一个轮询银行对象，然后将其添加到贷款申请的轮询银行列表中。
     *
     * @param bankInfoBo  银行信息对象，包含银行相关的基本信息，如银行名称和资产ID。
     * @param lendApplyBo 贷款申请对象，用于获取和保存轮询银行信息。
     */
    public void buildCurrentBankPolling(BankInfoBo bankInfoBo, LendApplyBo lendApplyBo) {
        // 从贷款申请对象中获取当前的轮询银行列表
        List<PollingBanksBo> pollingBanksBos = lendApplyBo.fetchPollingBanksBos();
        // 创建一个新的轮询银行对象，并设置为轮询状态，以及设置银行和资产ID
        PollingBanksBo pollingBanksBo = new PollingBanksBo();
        pollingBanksBo.setPolling(true);
        pollingBanksBo.setBank(bankInfoBo.getBank());
        pollingBanksBo.setAssetId(bankInfoBo.getAssetId());
        // 将新创建的轮询银行对象添加到贷款申请的轮询银行列表中
        pollingBanksBos.add(pollingBanksBo);
    }

}
