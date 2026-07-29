package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.lend.FeeCalculatorLoanTrialBO;
import cn.caijiajia.channelcoreapi.domain.lend.FeeCalculatorLoanTrialResultBO;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import com.alibaba.fastjson.JSON;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * 算费映射
 *
 * @author liuchenglong
 * @date 2025-06-25 16:49
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {JSON.class},
        uses = CommonMapping.class)
public interface FeeCalculatorMapping {

    FeeCalculatorMapping INSTANCE = Mappers.getMapper(FeeCalculatorMapping.class);

    /**
     * 转换为借款试算请求
     *
     * @param feeCalculatorLoanTrialBO 算费借款试算业务对象
     * @return 算费放款试算入参
     */
    LoanTrialReq convertToLoanTrialReq(FeeCalculatorLoanTrialBO feeCalculatorLoanTrialBO);

    /**
     * 转换为借款试算结果
     *
     * @param loanTrialResp 算费借款试算结果
     * @return 算费借款试算结果业务对象
     */
    FeeCalculatorLoanTrialResultBO convertToLoanTrialResultBO(LoanTrialResp loanTrialResp);

}
