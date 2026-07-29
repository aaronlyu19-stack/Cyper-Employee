package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.resp.GetGuaranteePlansResponse;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.domain.repay.ChannelRepayGuaranteePlansBO;
import cn.caijiajia.channelcoreapi.domain.repay.ChannelRepayGuaranteePlansBO.LoanPlanInfo;
import cn.caijiajia.channelcoreapi.domain.repay.ChannelRepayGuaranteePlansBO.StagePlanInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayIncomeDetailBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse.LoanInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse.StagePlan;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 借款试算记录转换器
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {ResponseEnum.class, JSON.class, Optional.class},
        uses = CommonMapping.class)
public interface RepayRecordMapper {
    RepayRecordMapper INSTANCE = Mappers.getMapper(RepayRecordMapper.class);

    /**
     * repayRecord 转换 repayOrder
     * id不转换
     *
     * @param repayRecord repayRecord
     * @return repayOrder
     */
    @Mappings({
            @Mapping(target = "serial", source = "channelRepaySerial"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "cuid", source = "cuid"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "orderNo", source = "orderNo"),
            @Mapping(target = "stages", source = "stages"),
            @Mapping(target = "repayType", source = "repayMode"),
            @Mapping(target = "innerSerial", source = "repaySerial"),
            @Mapping(target = "resultInfo", source = "repayResult"),
            @Mapping(target = "message", source = "message"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "repayFrom", expression = "java(mapRepayFrom(repayRecord.getRepayWay()))"),
            @Mapping(target = "status", expression = "java(mapRepayStatus(repayRecord.getRepayStatus()))")
    })
    @BeanMapping(ignoreByDefault = true)
    RepayOrder repayRecordToRepayOrder(RepayRecord repayRecord);

    /**
     * repayRecord 转换 repayOrder
     *
     * @param repayRecord repayRecord
     * @param repayOrder  repayOrder
     */
    @InheritConfiguration(name = "repayRecordToRepayOrder")
    void updateRepayOrder(@MappingTarget RepayOrder repayOrder, RepayRecord repayRecord);

    /**
     * repayOrder 转换为 repayRecord
     *
     * @param repayOrder 还款订单
     * @param lendOrder  放款订单
     * @return 还款记录
     */
    @Mapping(target = "channelRepaySerial", source = "repayOrder.serial")
    @Mapping(target = "repaySerial", source = "repayOrder.innerSerial")
    @Mapping(target = "channel", source = "repayOrder.channel")
    @Mapping(target = "cuid", source = "repayOrder.cuid")
    @Mapping(target = "uid", source = "repayOrder.uid")
    @Mapping(target = "channelLoanId", source = "lendOrder.serial")
    @Mapping(target = "orderNo", source = "repayOrder.orderNo")
    @Mapping(target = "stages", source = "repayOrder.stages")
    @Mapping(target = "repayAmount", source = "repayOrder.extInfo", qualifiedByName = "mapRepayAmount")
    @Mapping(target = "incomeAmount", source = "repayOrder.extInfo", qualifiedByName = "mapRepayAmount")
    @Mapping(target = "repayWay", source = "repayOrder.repayFrom", qualifiedByName = "mapRepayWayEnum")
    @Mapping(target = "requestSource", source = "repayOrder.channel")
    @Mapping(target = "repayStatus", source = "repayOrder.status", qualifiedByName = "mapRepayStatusEnum")
    @Mapping(target = "code", expression = "java(ResponseEnum.SUCCESS)")
    @Mapping(target = "message", source = "repayOrder.message")
    @Mapping(target = "repayInfo", constant = "{}")
    @Mapping(target = "repayResult", expression = "java(Optional.ofNullable(mapRepayApplyResultBO(repayOrder, lendOrder)).map(JSON::toJSONString).orElse(\"{}\"))")
    @Mapping(target = "createdAt", source = "repayOrder.createdAt")
    @Mapping(target = "updatedAt", source = "repayOrder.updatedAt")
    @BeanMapping(ignoreByDefault = true)
    RepayRecord repayOrderToRepayRecord(RepayOrder repayOrder, LendOrder lendOrder);

    /**
     * 还款结果映射
     *
     * @param repayOrder 还款订单
     * @param lendOrder  放款订单
     * @return 还款结果
     */
    @Named("mapRepayApplyResultBO")
    default RepayQueryResultBO mapRepayApplyResultBO(RepayOrder repayOrder, LendOrder lendOrder) {
        if (repayOrder == null && lendOrder == null) {
            return null;
        }

        RepayQueryResultBO repayApplyResultBO = null;

        if (repayOrder != null && StringUtils.isNotBlank(repayOrder.getResultInfo())) {
            RepayApplyResultResp applyResultResp = JSON.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);
            repayApplyResultBO = RepayMapping.INSTANCE.convertRepayQueryResultBO(applyResultResp);
        }

        if (repayApplyResultBO == null) {
            repayApplyResultBO = new RepayQueryResultBO();
        }

        final String channelLoanId = Optional.ofNullable(lendOrder).map(LendOrder::getSerial).orElse(null);
        repayApplyResultBO.setChannelLoanId(channelLoanId);

        if (repayOrder != null) {
            repayApplyResultBO.setChannelRepaySerial(repayOrder.getSerial());
            repayApplyResultBO.setOrderNo(repayOrder.getOrderNo());
        }
        List<RepayIncomeDetailBO> repayDetailList = repayApplyResultBO.getRepayDetailList();
        if (CollectionUtils.isNotEmpty(repayDetailList)) {
            repayDetailList.forEach(item -> item.setChannelLoanId(channelLoanId));
        }

        return repayApplyResultBO;
    }

    /**
     * 映射还款状态枚举
     *
     * @param repayStatus 还款状态
     * @return 映射后的还款状态枚举
     */
    @Named("mapRepayStatusEnum")
    default RepayStatusEnum mapRepayStatusEnum(String repayStatus) {
        if (StringUtils.isBlank(repayStatus)) {
            return null;
        }
        switch (repayStatus) {
            case "REPAY_SUCCESS":
                return RepayStatusEnum.SUCCESS;
            case "REPAY_FAIL":
                return RepayStatusEnum.FAILED;
            case "SUBMIT_FAIL":
                return RepayStatusEnum.SUBMIT_FAILED;
            case "PROCESSING":
                return RepayStatusEnum.PROCESSING;
            case "CREATED":
                return RepayStatusEnum.INIT;
            default:
        }
        return null;
    }

    /**
     * 还款状态转换
     * CREATED("还款提交"),
     * SUBMIT_FAIL("提交失败"),
     * PROCESSING("处理中"),
     * REPAY_SUCCESS("还款成功"),
     * REPAY_FAIL("还款失败"),
     * NOT_FOUND("交易不存在");
     *
     * @param repayStatus 还款状态
     * @return String
     */
    default String mapRepayStatus(RepayStatusEnum repayStatus) {
        if (repayStatus != null) {
            switch (repayStatus) {
                case INIT:
                    return "CREATED";
                case PRE_PROCESSING:
                case PROCESSING:
                case SUBMIT_SUCCESS:
                    return "PROCESSING";
                case SUBMIT_FAILED:
                    return "SUBMIT_FAIL";
                case SUCCESS:
                case PART_SUCCESS:
                    return "REPAY_SUCCESS";
                case FAILED:
                    return "REPAY_FAIL";
                default:
                    return "NOT_FOUND";
            }
        }
        return null;
    }

    /**
     * repayWay 转换为 string
     *
     * @param repayWay repayWay
     * @return String
     */
    default String mapRepayFrom(RepayWayEnum repayWay) {
        if (repayWay != null) {
            return repayWay.name();
        }
        return null;
    }

    /**
     * repayFrom 映射为 repayWay
     *
     * @param repayFrom repayFrom
     * @return RepayWayEnum
     */
    @Named("mapRepayWayEnum")
    default RepayWayEnum mapRepayWayEnum(String repayFrom) {
        if (repayFrom != null) {
            switch (repayFrom) {
                case "AUTO_DEDUCT":
                    return RepayWayEnum.AUTO_DEDUCT;
                case "MANUAL_REPAY":
                    return RepayWayEnum.MANUAL_REPAY;
                case "MANUAL_DEDUCT":
                    return RepayWayEnum.MANUAL_DEDUCT;
                case "AO_OFFLINE":
                    return RepayWayEnum.AO_OFFLINE;
                default:
            }
        }
        return null;
    }

    /**
     * 转换还款金额
     *
     * @param extInfo 扩展信息
     * @return 返回转换后的金额
     */
    @Named("mapRepayAmount")
    default Integer mapRepayAmount(String extInfo) {
        if (StringUtils.isBlank(extInfo)) {
            return null;
        }
        JSONObject extInfoJson = JSON.parseObject(extInfo);
        if (extInfoJson == null) {
            return null;
        }
        return extInfoJson.getInteger("repayAmount");
    }

    /**
     * 转换渠道分期计划BO到DTO
     *
     * @param guaranteePlansBo 分期计划BO
     * @return DTO
     */
    default GetGuaranteePlansResponse converGuaranteePlansBO2Dto(ChannelRepayGuaranteePlansBO guaranteePlansBo) {
        GetGuaranteePlansResponse response = new GetGuaranteePlansResponse();
        response.setCode(guaranteePlansBo.getCode().getCode()).setMsg(guaranteePlansBo.getMsg());
        List<LoanPlanInfo> loanPlanInfo = guaranteePlansBo.getLoanPlans();
        if (CollectionUtils.isNotEmpty(loanPlanInfo)) {
            response.setLoanPlans(
            loanPlanInfo.stream().map(loan -> {
                GetGuaranteePlansResponse.LoanPlanInfo loanResp = new 
                        GetGuaranteePlansResponse.LoanPlanInfo();
                loanResp.setOrderNo(loan.getOrderNo())
                .setUid(loan.getUid())
                .setChannelLendSerial(loan.getChannelLendSerial())
                .setChannelLoanId(loan.getChannelLoanId())
                .setTotalStage(loan.getTotalStage())
                .setLendAmount(loan.getLendAmount())
                .setOrderStatus(loan.getOrderStatus())
                .setOverDueDays(loan.getOverDueDays());
                List<StagePlanInfo> stagePlanList = loan.getStagePlanList();
                if (CollectionUtils.isNotEmpty(stagePlanList)) {
                    loanResp.setStagePlanList(stagePlanList.stream().map(stage -> {
                        return new GetGuaranteePlansResponse.StagePlanInfo()
                                .setStageNo(stage.getStageNo())
                                .setPlanStatus(stage.getPlanStatus())
                                .setRepaymentDate(stage.getRepaymentDate())
                                .setPaidOutTime(stage.getPaidOutTime())
                                .setOverdueDays(stage.getOverdueDays())
                                .setAmount(stage.getAmount())
                                .setPrincipal(stage.getPrincipal())
                                .setInterest(stage.getInterest())
                                .setGuaranteeFee(stage.getGuaranteeFee())
                                .setPen(stage.getPen())
                                .setPreFee(stage.getPreFee())
                                .setPaidAmount(stage.getPaidAmount())
                                .setPaidPrincipal(stage.getPaidPrincipal())
                                .setPaidInterest(stage.getPaidInterest())
                                .setPaidGuaranteeFee(stage.getPaidGuaranteeFee())
                                .setPaidPen(stage.getPaidPen())
                                .setPaidPreFee(stage.getPaidPreFee())
                                .setUnpaidAmount(stage.getUnpaidAmount())
                                .setUnpaidPrincipal(stage.getUnpaidPrincipal())
                                .setUnpaidInterest(stage.getUnpaidInterest())
                                .setUnpaidGuaranteeFee(stage.getUnpaidGuaranteeFee())
                                .setUnpaidPen(stage.getUnpaidPen())
                                .setUnpaidPreFee(stage.getUnpaidPreFee())
                                .setOrderStartDate(stage.getOrderStartDate())
                                .setOrderEndDate(stage.getOrderEndDate())
                                ;
                    }).collect(Collectors.toList()));                
                }
                return loanResp;
            }).collect(Collectors.toList())
            );
        }
        return response;
    }
    
    /**
     * 转换渠道分期计划BO对象
     * 
     * @param loanList 渠道分期计划
     * @return 分期计划BO对象
     */
    default List<ChannelRepayGuaranteePlansBO.LoanPlanInfo> convertGuaranteePlanBO (List<LoanInfo> loanList){
        if (CollectionUtils.isNotEmpty(loanList)) {
            return 
            loanList.stream().map(loan -> {
                ChannelRepayGuaranteePlansBO.LoanPlanInfo loanPlanInfo = new ChannelRepayGuaranteePlansBO.LoanPlanInfo()
                .setChannelLoanId(loan.getChannelLoanId())
                .setChannelLendSerial(loan.getChannelLendSerial())
                .setTotalStage(loan.getTotalStage())
                .setLendAmount(loan.getLendAmount())
                .setOrderStatus(Optional.ofNullable(loan.getOrderStatus())
                        .map(Enum::name).orElse(null))
                .setOverDueDays(loan.getOverDueDays());
                List<StagePlan> stagePlanList = loan.getStagePlanList();
                if (CollectionUtils.isNotEmpty(stagePlanList)) {
                    loanPlanInfo.setStagePlanList(stagePlanList.stream().map(stage -> {
                        return new ChannelRepayGuaranteePlansBO.StagePlanInfo()
                                .setStageNo(stage.getStageNo())
                                .setPlanStatus(Optional.ofNullable(stage.getPlanStatus())
                                        .map(Enum::name).orElse(null))
                                .setRepaymentDate(stage.getRepaymentDate())
                                .setPaidOutTime(stage.getPaidOutTime())
                                .setOverdueDays(stage.getOverdueDays())
                                .setAmount(stage.getAmount())
                                .setPrincipal(stage.getPrincipal())
                                .setInterest(stage.getInterest())
                                .setGuaranteeFee(stage.getGuaranteeFee())
                                .setPen(stage.getPen())
                                .setPreFee(stage.getPreFee())
                                .setPaidAmount(stage.getPaidAmount())
                                .setPaidPrincipal(stage.getPaidPrincipal())
                                .setPaidInterest(stage.getPaidInterest())
                                .setPaidGuaranteeFee(stage.getPaidGuaranteeFee())
                                .setPaidPen(stage.getPaidPen())
                                .setPaidPreFee(stage.getPaidPreFee())
                                .setUnpaidAmount(stage.getUnpaidAmount())
                                .setUnpaidPrincipal(stage.getUnpaidPrincipal())
                                .setUnpaidInterest(stage.getUnpaidInterest())
                                .setUnpaidGuaranteeFee(stage.getUnpaidGuaranteeFee())
                                .setUnpaidPen(stage.getUnpaidPen())
                                .setUnpaidPreFee(stage.getUnpaidPreFee())
                                .setOrderStartDate(stage.getOrderStartDate())
                                .setOrderEndDate(stage.getOrderEndDate())
                                ;
                    }).collect(Collectors.toList()));
                }
                return loanPlanInfo;
                
            }).collect(Collectors.toList());
        }
        return null;
    }
    

}