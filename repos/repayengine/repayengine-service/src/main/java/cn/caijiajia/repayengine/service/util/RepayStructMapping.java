package cn.caijiajia.repayengine.service.util;

import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.master.dto.TRepayApplyStagePlanItemMaster;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 *
 * @author: wqw
 * @date: 2025/12/12 16:13
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {ComponentsEnum.class, TermComponentType.class, PayType.class},
        uses = RepayStructMapping.class)
public interface RepayStructMapping {


    RepayStructMapping INSTANCE = Mappers.getMapper(RepayStructMapping.class);

    List<TRepayApplyStagePlanItem> convertStagePlanItems(List<TRepayApplyStagePlanItemMaster> tRepayApplyStagePlanItemMasters);


    @Mapping(target = "id", ignore = true)
    TRepayApplyStagePlanItem convertStagePlanItem(TRepayApplyStagePlanItemMaster tRepayApplyStagePlanItemMaster);

    List<EntryNotifyDto.StagePlanItem> convertRepaymentStagePlanItems(List<RepaymentStagePlanItem> stagePlanItemList);

    List<EntryNotifyDto.DeductBillReq> convertDeductBillReqs(List<DeductBill> deductBillList);

    @Mapping(target = "deductAmount", source = "realDeductAmount")
    @Mapping(target = "deductMerchantNo", expression = "java(PayType.isAoOfflinePay(deductBill.getPayType()) ? deductBill.fetchExtInfo().getChargeUpChannel() : deductBill.fetchExtInfo().getMerchId())")
    @Mapping(target = "deductChannel", source = "extInfo.repayChannel")
    @Mapping(target = "deductSuccessTime", expression = "java(deductBill.fetchExtInfo().getTransChannelFinalTime() != null ? deductBill.fetchExtInfo().getTransChannelFinalTime() : deductBill.getUpdateAt())")
    EntryNotifyDto.DeductBillReq convertDeductBillReq(DeductBill deductBill);
}
