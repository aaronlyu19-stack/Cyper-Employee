package cn.caijiajia.channelcore.components.service.lend;

import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendTrialBo;
import cn.caijiajia.channelcore.req.LendApplyRequest;
import cn.caijiajia.channelcore.req.LendTrialRequest;
import cn.caijiajia.channelcore.resp.LendTrialResponse;
import cn.caijiajia.channelcore.vo.StagePlanVO;
import cn.caijiajia.channelcore.vo.SubStageOrderInfo;
import cn.caijiajia.channelcore.vo.SubStageOrderVO;
import cn.caijiajia.channelcore.vo.UserLendSubVo;
import cn.caijiajia.loancore.common.resp.SubLoanItem;
import cn.caijiajia.loancore.common.resp.SubTermItem;
import cn.caijiajia.tradengine.lend.common.req.SubLoanInfo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LendMapper {
    LendMapper INSTANCE = Mappers.getMapper(LendMapper.class);

    LendApplyInfoBo mapCreditApplyInfoInBo(LendApplyRequest orderPO);

    LendTrialBo convertTrialBo(LendTrialRequest trialRequest);

    LendTrialResponse convertRes(LendTrialBo lendTrialBo);

    @Mapping(source = "subBillNo", target = "subOrderNo")
    @Mapping(source = "loanPrin", target = "principle")
    SubStageOrderInfo convertSubOrder(SubLoanItem loanItem);

    @Mapping(source = "termStatus", target = "planStatus")
    @Mapping(source = "termNo", target = "stageNo")
    @Mapping(source = "scheduledAmount", target = "amount")
    @Mapping(source = "scheduledPrincipal", target = "principle")
    @Mapping(source = "scheduledInterest", target = "interest")
    @Mapping(source = "scheduledGuaranteeFee", target = "warrantyFee")
    @Mapping(source = "scheduledPen", target = "pen")
    @Mapping(source = "scheduledPreFee", target = "preFee")

    @Mapping(source = "couponPrincipal", target = "couponPrinciple")
    @Mapping(source = "couponInterest", target = "couponInterest")
    @Mapping(source = "couponGuaranteeFee", target = "couponWarrantyFee")

    @Mapping(source = "adjustPrincipal", target = "adjustPrinciple")
    @Mapping(source = "adjustInterest", target = "adjustInterest")
    @Mapping(source = "adjustGuaranteeFee", target = "adjustWarrantyFee")

    @Mapping(source = "paidAmount", target = "paidAmount")
    @Mapping(source = "paidPrincipal", target = "paidPrinciple")
    @Mapping(source = "paidInterest", target = "paidInterest")
    @Mapping(source = "paidGuaranteeFee", target = "paidWarrantyFee")
    @Mapping(source = "paidPen", target = "paidPen")
    @Mapping(source = "paidPreFee", target = "paidPreFee")

    @Mapping(source = "unpaidAmount", target = "unPaidAmount")
    @Mapping(source = "unpaidPrincipal", target = "unPaidPrinciple")
    @Mapping(source = "unpaidInterest", target = "unPaidInterest")
    @Mapping(source = "unpaidGuaranteeFee", target = "unPaidWarrantyFee")
    @Mapping(source = "unpaidPen", target = "unPaidPen")
    @Mapping(source = "unpaidPreFee", target = "unPaidPreFee")
    StagePlanVO subTermItemToStagePlanVO(SubTermItem subTermItem);

    List<StagePlanVO> convertSubTerm(List<SubTermItem> subTermList);

    List<SubLoanInfo> convert(List<UserLendSubVo> userLendSubVo);
}