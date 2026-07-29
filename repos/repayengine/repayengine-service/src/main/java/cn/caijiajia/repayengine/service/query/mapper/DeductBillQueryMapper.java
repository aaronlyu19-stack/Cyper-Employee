package cn.caijiajia.repayengine.service.query.mapper;

import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.repository.dto.TDeductBill;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REQ-34526 RE大表治理：扣款单归档数据 DTO → Vo 映射器。
 *
 * <p>同名字段由 MapStruct 自动复制；extInfo JSON 中的业务字段由
 * {@link #afterDeductBillMapping} 补填：
 * <ul>
 *   <li>repayChannel / rawMsg / repayDetailList / standardCode / standardMessage</li>
 *   <li>assetType：由 extInfo.lightAsset 推导（true → 轻资产，false/null → 重资产）</li>
 *   <li>merchId / merchSerial</li>
 * </ul>
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Mapper
public interface DeductBillQueryMapper {

    DeductBillQueryMapper INSTANCE = Mappers.getMapper(DeductBillQueryMapper.class);

    /**
     * 单条 TDeductBill → DeductBillVo，extInfo 字段由 {@link #afterDeductBillMapping} 补填。
     *
     * @param source 扣款单 DTO
     * @return 扣款单视图对象
     */
    @BeanMapping(builder = @Builder(disableBuilder = true))
    DeductBillVo toVo(TDeductBill source);

    /**
     * 批量 TDeductBill → DeductBillVo 列表。
     *
     * @param source 扣款单 DTO 列表
     * @return 扣款单视图对象列表
     */
    List<DeductBillVo> toVoList(List<TDeductBill> source);

    /**
     * IncomePlanTrialFeign + 父级 IncomeOrderTrialFeign → RepayDetailPlan。
     *
     * <p>adjustAmountInfoMap 中各费用分量（本金/利息/手续费等）由
     * {@link #afterRepayDetailPlanMapping} 补填，uid 由调用方手动回写。
     *
     * @param order loancore 还款订单（提供 billNo / loanTerm 等头部信息）
     * @param plan  还款计划项（提供 termId / repayAmount / adjustAmountInfoMap 等）
     * @return 还款明细计划对象
     */
    @Mapping(target = "orderNo", source = "order.billNo")
    @Mapping(target = "stageTotal", source = "order.loanTerm")
    @Mapping(target = "stagePlanNo", source = "plan.termId")
    @Mapping(target = "stageNo", expression = "java(Integer.valueOf(org.apache.commons.lang3.ObjectUtils.defaultIfNull(plan.getTermNo(), \"0\")))")
    @Mapping(target = "repayAmount", source = "plan.repayAmount")
    @Mapping(target = "realRepayAmount", source = "plan.repayAmount")
    @Mapping(target = "leftAmount", source = "plan.amount")
    @Mapping(target = "uid", ignore = true)
    @Mapping(target = "repayComponents", ignore = true)
    @Mapping(target = "principle", ignore = true)
    @Mapping(target = "fee", ignore = true)
    @Mapping(target = "warrantyFee", ignore = true)
    @Mapping(target = "lateFee", ignore = true)
    @Mapping(target = "interest", ignore = true)
    @Mapping(target = "merchantFee", ignore = true)
    @Mapping(target = "prepaymentFee", ignore = true)
    @Mapping(target = "compoundInterest", ignore = true)
    @Mapping(target = "amcFee", ignore = true)
    @BeanMapping(builder = @Builder(disableBuilder = true))
    RepayDetailBo.RepayDetailPlan toRepayDetailPlan(IncomeOrderTrialFeign order, IncomePlanTrialFeign plan);

    /**
     * 从 adjustAmountInfoMap 中提取各费用分量，回填到 RepayDetailPlan。
     *
     * <p>AMOUNT 枚举为总金额，不作为独立分量写入 repayComponents。
     */
    @AfterMapping
    default void afterRepayDetailPlanMapping(IncomeOrderTrialFeign order, IncomePlanTrialFeign plan,
                                              @MappingTarget RepayDetailBo.RepayDetailPlan target) {
        Map<String, AdjustAmountInfoBoFeign> map = plan.getAdjustAmountInfoMap();
        if (MapUtils.isEmpty(map)) {
            return;
        }
        target.setRepayComponents(map.keySet().stream()
                .map(ComponentsEnum::valueOf)
                .filter(e -> ComponentsEnum.AMOUNT != e)
                .collect(Collectors.toList()));
        target.setPrinciple(repayValueOf(map, ComponentsEnum.PRINCIPAL));
        target.setFee(repayValueOf(map, ComponentsEnum.FEE));
        target.setWarrantyFee(repayValueOf(map, ComponentsEnum.WARRANTY_FEE));
        target.setLateFee(repayValueOf(map, ComponentsEnum.LATE_FEE));
        target.setInterest(repayValueOf(map, ComponentsEnum.INTEREST));
        target.setMerchantFee(repayValueOf(map, ComponentsEnum.MERCHANT_FEE));
        target.setPrepaymentFee(repayValueOf(map, ComponentsEnum.EARLY_SETTLE_FEE));
        target.setCompoundInterest(repayValueOf(map, ComponentsEnum.COMPOUND_INTEREST));
        target.setAmcFee(repayValueOf(map, ComponentsEnum.AMC_FEE));
    }

    /**
     * 从 adjustAmountInfoMap 中取指定费用分量的 repayValue，map 中不存在时返回 0。
     *
     * @param map       费用分量 map，key 为 ComponentsEnum.name()
     * @param component 目标费用分量
     * @return 还款金额（分），不存在时为 0
     */
    default Integer repayValueOf(Map<String, AdjustAmountInfoBoFeign> map, ComponentsEnum component) {
        AdjustAmountInfoBoFeign info = map.get(component.name());
        return info == null ? 0 : info.getRepayValue();
    }

    /**
     * TDeductBill → DeductBillVo 后置处理：解析 extInfo JSON 并补填业务字段。
     *
     * <p>extInfo 解析失败（null 或格式异常）时静默跳过，Vo 中对应字段保持默认值。
     */
    @AfterMapping
    default void afterDeductBillMapping(TDeductBill source, @MappingTarget DeductBillVo target) {
        DeductBillExtInfo extInfo = JSON.parseObject(source.getExtInfo(), DeductBillExtInfo.class);
        if (extInfo == null) {
            return;
        }
        target.setRepayChannel(extInfo.getRepayChannel());
        target.setRawMsg(extInfo.getMessage());
        target.setRepayDetailList(extInfo.getRepayDetailList());
        target.setStandardCode(extInfo.getStandardCode());
        target.setStandardMessage(extInfo.getStandardMessage());
        target.setAssetType(ObjectUtils.defaultIfNull(extInfo.getLightAsset(), Boolean.FALSE)
                ? Constant.LIGHT_ASSET : Constant.HEAVY_ASSET);
        target.setMerchId(extInfo.getMerchId());
        target.setMerchSerial(extInfo.getMerchSerial());
    }
}