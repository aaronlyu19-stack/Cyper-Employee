package cn.caijiajia.channelcore.components.integration.repayengine;

import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.common.DeductBillInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayStagePlanInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayTrialOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayTrialStagePlanInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.DeductBillBO;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.CardTypeEnum;
import cn.caijiajia.channelcore.constants.enums.DeductWayEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.resp.RepayOrderSub;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.api.req.CreateCardReq;
import cn.caijiajia.repayengine.common.api.req.DeductBillReq;
import cn.caijiajia.repayengine.common.api.req.RepaySubmitReq;
import cn.caijiajia.repayengine.common.api.req.RepayTrialApiReq;
import cn.caijiajia.repayengine.common.api.resp.RepayTrialApiResp;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.mapstruct.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * repayengine 相关请求参数及响应参数转换
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class RepayEngineConverter {

    /**
     * 成功，小贷场景中不存在部分成功-PART_SUCCESS，如果返回部分成功则当作处理中
     */
    public static final List<String> REPAY_STATUS_SUCCESS_LIST = Lists.newArrayList("SUCCESS");

    /**
     * 失败
     */
    public static final List<String> REPAY_STATUS_FAIL_LIST = Lists.newArrayList("FAILURE", "INIT_ABORT");

    /**
     * 绑卡请求参数组装
     *
     * @param userCardInfoBo
     * @return
     */
    @Mapping(target = "bankMobile", source = "reservedMobile")
    @Mapping(target = "cardType", expression = "java(req2CardTypeEnum(userCardInfoBo.getCardType()))")
    @Mapping(target = "certificateType", expression = "java(req2CertificateType())")
    @Mapping(target = "cardChannel", expression = "java(req2CardChannel())")
    @Mapping(target = "sceneCode", expression = "java(req2SceneCodeEnum(userCardInfoBo.getSceneCode()))")
    abstract CreateCardReq req2CreateCard(UserCardInfoBo userCardInfoBo);

    /**
     * 还款试算请求参数组装
     * 注意点，试算时不需要传还款金额
     *
     * @param repayTrialBo
     * @return
     */
    @Mapping(target = "trialOrderList", expression = "java(req2TrialOrderList(repayTrialBo.getRepayOrderInfoBoList()))")
    @Mapping(target = "repayAmount", ignore = true)
    @Mapping(target = "inputAmount", expression = "java(req2InputAmount())")
    @Mapping(target = "repayDate", source = "repayApplyTime")
    abstract RepayTrialApiReq req2RepayTrialApiIgnoreRepayAmount(RepayTrialBo repayTrialBo);

    /**
     * 还款提交请求参数组装
     *
     * @param repayApplyBo 还款申请业务对象
     * @return repaySubmitReq
     */
    RepaySubmitReq convertRepaySubmitReq(RepayApplyBo repayApplyBo, RepayTrialBo repayTrialBo) {
        if (repayTrialBo != null) {
            return req2RepaySubmitReq(repayApplyBo, repayTrialBo);
        } else {
            return req2RepaySubmitReq(repayApplyBo);
        }
    }

    /**
     * 还款提交请求参数组装
     *
     * @param repayApplyBo 还款申请业务对象
     * @param repayTrialBo 还款试算业务对象
     * @return repaySubmitReq
     */
    @Mapping(target = "bizSerial", source = "repayApplyBo.bizSerial")
    @Mapping(target = "uid", source = "repayApplyBo.uid")
    @Mapping(target = "repayAmount", source = "repayApplyBo.repayTotalAmount")
    @Mapping(target = "stagePlanItemList", expression = "java(req2RepaySubmitStagePlanItemList(repayApplyBo.getRepayOrderInfoBoList(), repayTrialBo.getRepayTrialOrderInfoBoList()))")
    @Mapping(target = "payItemList", expression = "java(req2RepaySubmitPayItemList(repayApplyBo))")
    @Mapping(target = "deductInfo", expression = "java(req2RepaySubmitDeductInfo(repayApplyBo.getDeductBillInfoBo()))")
    @Mapping(target = "repayDate", source = "repayApplyBo.repayApplyTime")
    @Mapping(target = "requestSource", expression = "java(req2RequestSource())")
    @Mapping(target = "deductBills", source = "repayApplyBo.deductBillBOList")
    @Mapping(target = "extInfoMap", ignore = true)
    abstract RepaySubmitReq req2RepaySubmitReq(RepayApplyBo repayApplyBo, RepayTrialBo repayTrialBo);

    /**
     * 还款提交请求参数组装
     *
     * @param repayApplyBo 还款申请业务对象
     * @return repaySubmitReq
     */
    @Mapping(target = "deductInfo", ignore = true)
    @Mapping(target = "extInfoMap", ignore = true)
    @Mapping(target = "bizSerial", source = "repayApplyBo.bizSerial")
    @Mapping(target = "uid", source = "repayApplyBo.uid")
    @Mapping(target = "repayAmount", source = "repayApplyBo.repayTotalAmount")
    @Mapping(target = "stagePlanItemList", source = "repayApplyBo.repayOrderInfoBoList", qualifiedByName = "convertStagePlanItemList")
    @Mapping(target = "payItemList", source = "repayApplyBo.deductBillBOList", qualifiedByName = "convertPayItemList")
    @Mapping(target = "repayDate", source = "repayApplyBo.repayApplyTime")
    @Mapping(target = "requestSource", expression = "java(req2RequestSource())")
    @Mapping(target = "deductBills", source = "repayApplyBo.deductBillBOList")
    abstract RepaySubmitReq req2RepaySubmitReq(RepayApplyBo repayApplyBo);

    /**
     * 转换扣款单对象
     * 将DeductBillBO转换为还款引擎的DeductBillReq
     *
     * @param deductBillBO 扣款单业务对象
     * @return 还款引擎扣款单请求对象
     */
    @Mapping(target = "deductWayEnum", expression = "java(convertDeductWayEnum(deductBillBO.getDeductWayEnum()))")
    @Mapping(target = "payType", expression = "java(convertPayType(deductBillBO.getPayType()))")
    @Mapping(target = "payChannel", expression = "java(convertPayChannel(deductBillBO.getPayChannel()))")
    abstract DeductBillReq convertDeductBillReq(DeductBillBO deductBillBO);

    /**
     * 构建还款订单分期信息
     *
     * @param repayOrderInfoBo     还款订单业务对象
     * @param repayStagePlanInfoBo 订单分期信息业务对象
     * @return repaySubmitReq.StagePlanItem
     */
    @Mapping(target = "stageOrderNo", source = "repayOrderInfoBo.orderNo")
    @Mapping(target = "stagePlanNo", source = "repayStagePlanInfoBo.stagePlanNo")
    @Mapping(target = "stageNo", source = "repayStagePlanInfoBo.stageNo")
    @Mapping(target = "amount", source = "repayStagePlanInfoBo.amount")
    abstract RepaySubmitReq.StagePlanItem convertStagePlanItem(RepayOrderInfoBo repayOrderInfoBo, RepayStagePlanInfoBo repayStagePlanInfoBo);

    /**
     * 构建还款支付信息
     *
     * @param deductBillBOList 扣款单业务对象列表
     * @return RepaySubmitReq.PayItem
     */
    @Named("convertPayItemList")
    List<RepaySubmitReq.PayItem> convertPayItemList(List<DeductBillBO> deductBillBOList) {
        if (CollectionUtils.isEmpty(deductBillBOList)) {
            return Collections.emptyList();
        }
        // 按支付方式分组聚合
        final Map<cn.caijiajia.channelcore.enums.repay.PayType, List<DeductBillBO>> payTypeMap = deductBillBOList.stream()
                .filter(deductBillBO -> deductBillBO != null && deductBillBO.getPayType() != null)
                .collect(Collectors.groupingBy(DeductBillBO::getPayType));

        return payTypeMap.entrySet().stream()
                .map(entry -> {
                    final cn.caijiajia.channelcore.enums.repay.PayType payType = entry.getKey();
                    final List<DeductBillBO> deductBillList = entry.getValue();

                    // 安全获取支付工具号（取第一个非空值）
                    String payInstrumentNo = deductBillList.stream()
                            .filter(Objects::nonNull)
                            .map(DeductBillBO::getPayInstrumentNo)
                            .filter(StringUtils::isNotBlank)
                            .findFirst()
                            .orElse(null);

                    // 计算支付金额总和
                    int payAmount = deductBillList.stream()
                            .filter(Objects::nonNull)
                            .mapToInt(deductBill -> deductBill.getDeductAmount() != null ? deductBill.getDeductAmount() : 0)
                            .sum();

                    return RepaySubmitReq.PayItem.builder()
                            .payType(PayType.valueOf(payType.name()))
                            .payInstrumentNo(payInstrumentNo)
                            .payAmount(payAmount)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * 构建还款订单分期信息
     *
     * @param repayOrderInfoBo         还款订单业务对象
     * @param repayStagePlanInfoBoList 订单分期信息业务对象列表
     * @return repaySubmitReq.StagePlanItem列表
     */
    List<RepaySubmitReq.StagePlanItem> convertStagePlanItemList(RepayOrderInfoBo repayOrderInfoBo, List<RepayStagePlanInfoBo> repayStagePlanInfoBoList) {
        if (repayOrderInfoBo == null || CollectionUtils.isEmpty(repayStagePlanInfoBoList)) {
            return Collections.emptyList();
        }
        return repayStagePlanInfoBoList.stream()
                .map(repayStagePlanInfoBo -> convertStagePlanItem(repayOrderInfoBo, repayStagePlanInfoBo))
                .collect(Collectors.toList());
    }

    /**
     * 构建还款订单分期信息
     *
     * @param repayOrderInfoBoList 订单信息业务对象列表
     * @return repaySubmitReq.StagePlanItem列表
     */
    @Named("convertStagePlanItemList")
    List<RepaySubmitReq.StagePlanItem> convertStagePlanItemList(List<RepayOrderInfoBo> repayOrderInfoBoList) {
        if (CollectionUtils.isEmpty(repayOrderInfoBoList)) {
            return Collections.emptyList();
        }
        return repayOrderInfoBoList.stream()
                .map(repayOrderInfoBo -> convertStagePlanItemList(repayOrderInfoBo, repayOrderInfoBo.getRepayStagePlanInfoBoList()))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    @Mapping(target = "deductWayEnum", expression = "java(req2DeductWay(deductBillInfoBo.getDeductWayEnum()))")
    abstract RepaySubmitReq.DeductInfo req2RepaySubmitDeductInfo(DeductBillInfoBo deductBillInfoBo);

    public String req2RequestSource() {
        return "xdchannelcore";
    }

    public DeductWay req2DeductWay(DeductWayEnum deductWayEnum) {
        return EnumUtils.getEnum(DeductWay.class, deductWayEnum.name());
    }

   /**
     * 构建还款订单支付信息
     *
     * @param repayApplyBo 还款申请业务对象
     * @return repaySubmitReq.PayItem列表
     */
    public List<RepaySubmitReq.PayItem> req2RepaySubmitPayItemList(RepayApplyBo repayApplyBo) {
        DeductBillInfoBo deductBillInfoBo = repayApplyBo.getDeductBillInfoBo();

        RepaySubmitReq.PayItem payItem = RepaySubmitReq.PayItem.builder()
                .payType(Optional.ofNullable(deductBillInfoBo).map(DeductBillInfoBo::getDeductWayEnum).map(this::req2PayType).orElse(null))
                .payInstrumentNo(req2PayInstrumentNo(repayApplyBo.getUserCardInfoBo()))
                .payAmount(repayApplyBo.getRepayTotalAmount())
                .build();
        return Lists.newArrayList(payItem);
    }

    private PayType req2PayType(DeductWayEnum deductWayEnum) {
        return deductWayEnum.getOnline() ? PayType.DEBIT_CARD : PayType.AO_OFFLINE_PAY;
    }

    public String req2PayInstrumentNo(UserCardInfoBo userCardInfoBo) {
        return Optional.ofNullable(userCardInfoBo).map(UserCardInfoBo::getCardNo).orElse(UUID.randomUUID().toString());
    }

    /**
     * 还款请求分期信息
     *
     * @param repayOrderInfoBoList
     * @param repayTrialOrderInfoBoList
     * @return
     */
    public List<RepaySubmitReq.StagePlanItem> req2RepaySubmitStagePlanItemList(List<RepayOrderInfoBo> repayOrderInfoBoList, List<RepayTrialOrderInfoBo> repayTrialOrderInfoBoList) {
        // <stageNo, RepayTrialStagePlanInfoBo>
        Map<String, RepayTrialStagePlanInfoBo> repayTrialStagePlanInfoBoMap = Maps.newHashMap();
        repayTrialOrderInfoBoList.forEach(repayTrialOrderInfoBo -> {
            repayTrialOrderInfoBo.getRepayTrialStagePlanInfoBoList().forEach(e -> {
                String orderStageKey = getOrderStageKey(repayTrialOrderInfoBo.getOrderNo(), e.getStageNo());
                repayTrialStagePlanInfoBoMap.put(orderStageKey, e);
            });
        });
        return repayOrderInfoBoList.stream()
                .map(repayOrderInfoBo -> {
                    String orderNo = repayOrderInfoBo.getOrderNo();
                    List<RepayStagePlanInfoBo> repayStagePlanInfoBoList = repayOrderInfoBo.getRepayStagePlanInfoBoList();
                    return repayStagePlanInfoBoList.stream()
                            .map(repayStagePlanInfoBo -> {
                                String orderStageKey = getOrderStageKey(orderNo, repayStagePlanInfoBo.getStageNo());
                                // 还款试算结果
                                        RepayTrialStagePlanInfoBo repayTrialStagePlanInfoBo = repayTrialStagePlanInfoBoMap.get(orderStageKey);
                                        return RepaySubmitReq.StagePlanItem.builder()
                                                .stageOrderNo(orderNo)
                                                .stagePlanNo(repayTrialStagePlanInfoBo.getStagePlanNo())
                                                .stageNo(repayStagePlanInfoBo.getStageNo())
                                                .amount(repayTrialStagePlanInfoBo.getPlanRepayAmount())
                                                .build();
                                    }
                            )
                            .collect(Collectors.toList());
                })
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    private String getOrderStageKey(String orderNo, Integer stage) {
        return String.format("%s_%s", orderNo, stage);
    }

    /**
     * 还款试算结果响应
     *
     * @param trialOrderList
     * @return
     */
    abstract List<RepayTrialOrderInfoBo> resp2RepayTrialOrderInfoBoList(List<RepayTrialApiResp.TrialOrder> trialOrderList);

    @Mapping(target = "repayTrialStagePlanInfoBoList", source = "trialPlanList")
    @Mapping(target = "repayOrderSub", source = "subOrderList")
    abstract RepayTrialOrderInfoBo resp2RepayTrialOrderInfoBo(RepayTrialApiResp.TrialOrder trialOrder);

    @Mapping(target = "stagePlanNo", source = "planNo")
    abstract RepayTrialStagePlanInfoBo resp2RepayTrialStagePlanInfoBo(RepayTrialApiResp.TrialPlan trialPlan);

    @Mapping(target = "repayAmount", source = "orderRepayAmount")
    abstract RepayOrderSub resp2RepayTrialOrderInfoBo(RepayTrialApiResp.SubOrder subOrder);


    /**
     * 还款结果判断
     *
     * @param repayStatus
     * @param errorCode
     * @return
     */
    public RepayOrderStatusEnum resp2RepayOrderStatusEnum(String repayStatus, String errorCode) {
        if (REPAY_STATUS_SUCCESS_LIST.contains(repayStatus)) {
            return RepayOrderStatusEnum.REPAY_SUCCESS;
        } else if (REPAY_STATUS_FAIL_LIST.contains(repayStatus)) {
            return RepayOrderStatusEnum.REPAY_FAIL;
        }

        if (StringUtils.isBlank(repayStatus)) {
            if ("1000".equals(errorCode)) {
                // repayengine 交易不存在时会返回 repayStatus == null && errorCode=1000
                return RepayOrderStatusEnum.REPAY_FAIL;
            }
        }

        return RepayOrderStatusEnum.PROCESSING;
    }

    /**
     * 分期信息
     *
     * @param repayOrderInfoBoList
     * @return
     */
    public List<RepayTrialApiReq.TrialOrder> req2TrialOrderList(List<RepayOrderInfoBo> repayOrderInfoBoList) {
        return repayOrderInfoBoList.stream()
                .map(repayOrderInfoBo -> {
                    String orderNo = repayOrderInfoBo.getOrderNo();
                    List<RepayStagePlanInfoBo> repayStagePlanInfoBoList = repayOrderInfoBo.getRepayStagePlanInfoBoList();
                    List<String> stagePlanNoList = repayStagePlanInfoBoList.stream().map(RepayStagePlanInfoBo::getStagePlanNo).collect(Collectors.toList());
                    return RepayTrialApiReq.TrialOrder.builder()
                            .orderNo(orderNo)
                            .planNoList(stagePlanNoList)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * 绑卡场景
     *
     * @param bizSceneEnum
     * @return
     */
    public String req2SceneCodeEnum(BizSceneEnum bizSceneEnum) {
        switch (bizSceneEnum) {
            case APPLY:
                return SceneEnum.APPLY_BIND_CARD.name();
            case LEND:
                return SceneEnum.LEND_BIND_CARD.name();
            case REPAY:
                return SceneEnum.REPAY_BIND_CARD.name();
            default:
                return null;
        }
    }

    /**
     * 卡渠道
     *
     * @return
     */
    public String req2CardChannel() {
        return "SHHB";
    }

    /**
     * 是否按照金额试算，Y、N
     * 小贷场景均不是按金额
     *
     * @return
     */
    public String req2InputAmount() {
        return "N";
    }

    /**
     * 银行卡类型
     *
     * @param cardTypeEnum
     * @return
     */
    public String req2CardTypeEnum(CardTypeEnum cardTypeEnum) {
        return cardTypeEnum == null ? null : cardTypeEnum.name();
    }

    /**
     * 证件类型
     *
     * @return
     */
    public Integer req2CertificateType() {
        // 证件类型，1: 身份证
        return 1;
    }

    /**
     * 转换扣款方式枚举
     * 将channelcore的DeductWay枚举转换为还款引擎的DeductWay枚举
     *
     * @param sourceDeductWay 源扣款方式枚举
     * @return 目标扣款方式枚举
     */
    public DeductWay convertDeductWayEnum(cn.caijiajia.channelcore.enums.repay.DeductWay sourceDeductWay) {
        if (sourceDeductWay == null) {
            return null;
        }

        // 尝试通过名称匹配转换
        return EnumUtils.getEnum(DeductWay.class, sourceDeductWay.name());
    }

    /**
     * 转换支付类型枚举
     * 将channelcore的PayType枚举转换为还款引擎的PayType枚举
     *
     * @param sourcePayType 源支付类型枚举
     * @return 目标支付类型枚举
     */
    public PayType convertPayType(cn.caijiajia.channelcore.enums.repay.PayType sourcePayType) {
        if (sourcePayType == null) {
            return null;
        }

        // 尝试通过名称匹配转换
        return EnumUtils.getEnum(PayType.class, sourcePayType.name());
    }

    /**
     * 转换支付渠道
     * 将channelcore的支付渠道转换为还款引擎的支付渠道
     *
     * @param sourcePayChannel 源支付渠道
     * @return 目标支付渠道
     */
    public PayChannel convertPayChannel(cn.caijiajia.channelcore.enums.repay.PayChannel sourcePayChannel) {
        if (sourcePayChannel == null) {
            return null;
        }
        // 尝试通过名称匹配转换
        return EnumUtils.getEnum(PayChannel.class, sourcePayChannel.name());
    }

}
