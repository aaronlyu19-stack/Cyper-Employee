package cn.sunline.cls.base.facility.datafix.mapstruct;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 账户对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/21
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TermRepairMapping {

    TermRepairMapping INSTANCE = Mappers.getMapper(TermRepairMapping.class);

    /**
     * 分期扩展数据映射
     * @param preClsTermExt
     * @param clsTermExt
     */
    @Mappings({
            @Mapping(source = "schdTotalRebateAmt", target = "schdTotalRebateAmt"),
    })
    void setPreTermExtData(ClsTermExt preClsTermExt, @MappingTarget ClsTermExt clsTermExt);

    /**
     * 分期数据映射
     * @param preClsTerm
     * @param clsTerm
     */
    @Mappings({
            @Mapping(source = "overDueStage", target = "overDueStage"),
    })
    void setPreTermData(ClsTerm preClsTerm, @MappingTarget ClsTerm clsTerm);

    /**
     * 订单数据映射
     * @param preClsLoan
     * @param clsLoan
     */
    @Mappings({
            @Mapping(source = "overDueStage", target = "overDueStage"),
            @Mapping(source = "cutOverDueStage", target = "cutOverDueStage"),
    })
    void setPreLoanData(ClsLoan preClsLoan, @MappingTarget ClsLoan clsLoan);
}
