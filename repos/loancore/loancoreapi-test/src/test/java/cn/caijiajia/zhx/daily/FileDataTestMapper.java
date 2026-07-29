package cn.caijiajia.zhx.daily;

import cn.caijiajia.loancore.common.req.DeductInfo;
import cn.caijiajia.loancore.common.req.RechargeTerm;
import cn.caijiajia.loancore.common.req.WithdrawInfo;
import cn.caijiajia.loancore.common.req.fund.FundWithdrawInfo;
import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermRechargeBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 文件对象转换
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface FileDataTestMapper {
    FileDataTestMapper INSTANCE = Mappers.getMapper(FileDataTestMapper.class);

    @Mappings({
            @Mapping(source = "outBillNo", target = "outOrderNo"),
            @Mapping(source = "fundBillNo", target = "fundOrderNo")
    })
    LoanLendFileDO convert(WithdrawInfo withdrawInfo);

    @Mappings({
            @Mapping(source = "termNo", target = "termNo"),
            @Mapping(source = "pmtDueDate", target = "pmtDueDate"),
            @Mapping(source = "principal", target = "schdTotalPrin"),
            @Mapping(source = "interest", target = "schdTotalInt"),
            @Mapping(source = "guaranteeFee", target = "schdTotalGuarFee"),
    })
    LoanTermFileDO convert(RechargeTerm rechargeTerm);

    List<LoanTermFileDO> convertList(List<RechargeTerm> rechargeTermList);
}
