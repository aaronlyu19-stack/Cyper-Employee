package cn.caijiajia.channelcore.components.integration.loancore;

import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayStagePlanInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.req.RepayStagePlanInfo;
import cn.caijiajia.channelcore.resp.RepayIncomeOrderDetailSub;
import cn.caijiajia.channelcore.resp.RepayIncomeOrderVo;
import cn.caijiajia.channelcore.resp.RepayIncomeTermDetail;
import cn.caijiajia.channelcore.resp.RepayIncomeTermDetailSub;
import cn.caijiajia.loancore.common.req.TnqLoanQueryReq;
import cn.caijiajia.loancore.common.req.TnqLoanTermInfo;
import cn.caijiajia.loancore.common.resp.*;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;
import java.util.Objects;

/**
 * loancore 相关请求参数及响应参数转换，所有方法存在范围：当前包下，其他场景不会使用
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class LoanCoreConverter {

    /**
     * 转换订单查询请求参数
     *
     * @param repayTrialBo 还款试算业务对象
     */
    @Mapping(target = "loanTermInfoList", expression = "java(req2TnqLoanTermInfoList(repayTrialBo.getRepayOrderInfoBoList()))")
    abstract TnqLoanQueryReq req2TnqLoanQuery(RepayTrialBo repayTrialBo);


    /**
     * 转成订单查询参数
     *
     * @param uid                  用户id
     * @param repayOrderInfoBoList 订单信息
     * @return 订单信息
     */
    @Mapping(target = "loanStatusList", ignore = true)
    @Mapping(target = "uid", source = "uid")
    @Mapping(target = "loanTermInfoList", expression = "java(req2TnqLoanTermInfoList(repayOrderInfoBoList))")
    abstract TnqLoanQueryReq req2TnqLoanQuery(String uid, List<RepayOrderInfoBo> repayOrderInfoBoList);

    /**
     * 转成订单查询参数
     *
     * @param repayOrderInfoBoList 订单信息
     * @return 订单信息
     */
    abstract List<TnqLoanTermInfo> req2TnqLoanTermInfoList(List<RepayOrderInfoBo> repayOrderInfoBoList);

    /**
     * 从还款订单中提取还款计划
     *
     * @param repayOrderInfoBo 还款订单
     * @return 还款计划
     */
    @Mapping(target = "termIdList", ignore = true)
    @Mapping(target = "billNo", source = "orderNo")
    @Mapping(target = "termNoList", expression = "java(mapTermNoList(repayOrderInfoBo.getRepayStagePlanInfoBoList()))")
    abstract TnqLoanTermInfo req2TnqLoanTermInfo(RepayOrderInfoBo repayOrderInfoBo);

    /**
     * 从还款阶段计划列表中提取期数列表
     *
     * @param repayStagePlanInfoBoList 还款阶段计划列表
     * @return 期数列表
     */
    List<Integer> mapTermNoList(List<RepayStagePlanInfoBo> repayStagePlanInfoBoList) {
        if (repayStagePlanInfoBoList == null) {
            return null;
        }
        return repayStagePlanInfoBoList.stream()
                .map(RepayStagePlanInfoBo::getStageNo)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
    }

    abstract List<RepayOrderInfoBo> resp2RepayOrderInfoBoList(List<LoanItem> loanItemList);

    @Mapping(target = "orderNo", source = "billNo")
    @Mapping(target = "repayStagePlanInfoBoList", expression = "java(resp2RepayStagePlanInfoBoList(loanItem.getTermList()))")
    abstract RepayOrderInfoBo resp2RepayOrderInfoBo(LoanItem loanItem);

    /**
     * 还款计划信息
     *
     * @param termList
     * @return
     */
    abstract List<RepayStagePlanInfoBo> resp2RepayStagePlanInfoBoList(List<TermItem> termList);

    @Mapping(target = "amount", ignore = true)
    @Mapping(target = "stageNo", source = "termNo")
    @Mapping(target = "stagePlanNo", source = "termId")
    abstract RepayStagePlanInfoBo resp2RepayStagePlanInfoBo(TermItem term);

    public abstract List<RepayIncomeOrderVo> getRepayIncomeLoanDetails(List<RepayIncomeLoanDetail> repayIncomeLoanDetails);

    @Mapping(target = "orderNo", source = "billNo")
    @Mapping(target = "repayAmount", source = "repayAmount")
    @Mapping(target = "repayPrincipal", source = "repayPrincipal")
    @Mapping(target = "repayInterest", source = "repayInterest")
    @Mapping(target = "repayGuaranteeFee", source = "repayGuaranteeFee")
    @Mapping(target = "repayPen", source = "repayPen")
    @Mapping(target = "repayPreFee", source = "repayPreFee")
    @Mapping(target = "repayIncomeTermList", source = "repayIncomeTermList")
    @Mapping(target = "subRepayIncomeOrderDetail", source = "jointRepayIncomeLoanDetails")
    public abstract RepayIncomeOrderVo req2RepayStagePlanInfoBo(RepayIncomeLoanDetail repayIncomeLoanDetail);

    @Mapping(target = "stageNo", source = "termNo")
    @Mapping(target = "stagePlanNo", source = "termId")
    @Mapping(target = "repayAmount", source = "repayAmount")
    @Mapping(target = "repayPrincipal", source = "repayPrincipal")
    @Mapping(target = "repayInterest", source = "repayInterest")
    @Mapping(target = "repayGuaranteeFee", source = "repayGuaranteeFee")
    @Mapping(target = "repayPen", source = "repayPen")
    @Mapping(target = "repayPreFee", source = "repayPreFee")
    public abstract RepayIncomeTermDetail convertRepayIncomeTermDetail(cn.caijiajia.loancore.common.resp.RepayIncomeTermDetail repayIncomeLoanDetail);

    @Mapping(target = "subOrderNo", source = "subBillNo")
    @Mapping(target = "subAssetId", source = "subAssetId")
    @Mapping(target = "repayAmount", source = "repayAmount")
    @Mapping(target = "repayPrincipal", source = "repayPrincipal")
    @Mapping(target = "repayInterest", source = "repayInterest")
    @Mapping(target = "repayGuaranteeFee", source = "repayGuaranteeFee")
    @Mapping(target = "repayPen", source = "repayPen")
    @Mapping(target = "repayPreFee", source = "repayPreFee")
    @Mapping(target = "subRepayIncomeStageDetail", source = "repayIncomeTermList")
    public abstract RepayIncomeOrderDetailSub convertRepayIncomeTermDetail(JointRepayIncomeLoanDetail repayIncomeLoanDetail);

    @Mapping(target = "stageNo", source = "termNo")
    @Mapping(target = "stagePlanNo", source = "termId")
    @Mapping(target = "repayAmount", source = "repayAmount")
    @Mapping(target = "repayPrincipal", source = "repayPrincipal")
    @Mapping(target = "repayInterest", source = "repayInterest")
    @Mapping(target = "repayGuaranteeFee", source = "repayGuaranteeFee")
    @Mapping(target = "repayPen", source = "repayPen")
    @Mapping(target = "repayPreFee", source = "repayPreFee")
public abstract RepayIncomeTermDetailSub convertRepayIncomeTermDetailSub(JointRepayIncomeTermDetail jointRepayIncomeTermDetail);
}
