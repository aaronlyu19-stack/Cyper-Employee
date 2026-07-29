package cn.sunline.cls.base.facility.arch.mapstruct;

import cn.sunline.cls.base.facility.infrastructure.shared.model.*;
import cn.sunline.cls.infrastructure.shared.model.*;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 订单相关对象映射成不自动生成id的实体对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/29
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LoanInfoWithAssignedIdMapping {

    LoanInfoWithAssignedIdMapping INSTANCE = Mappers.getMapper(LoanInfoWithAssignedIdMapping.class);

    /**
     * clsLoan转换ClsLoanWithAssignedId
     *
     * @param clsLoan
     * @return
     */
    ClsLoanWithAssignedId toClsLoanWithAssignedId(ClsLoan clsLoan);
    /**
     * clsLoanTag转换clsLoanTagWithAssignedId
     *
     * @param clsLoanTag
     * @return
     */
    ClsLoanTagWithAssignedId toClsLoanTagWithAssignedId(ClsLoanTag clsLoanTag);
    /**
     * ClsLoanReg转换ClsLoanRegWithAssignedId
     *
     * @param clsLoanReg
     * @return
     */
    ClsLoanRegWithAssignedId toClsLoanRegWithAssignedId(ClsLoanReg clsLoanReg);
    /**
     * ClsLoanDef转换ClsLoanDefWithAssignedId
     *
     * @param clsLoanDef
     * @return
     */
    ClsLoanDefWithAssignedId toClsLoanDefWithAssignedId(ClsLoanDef clsLoanDef);
    /**
     * ClsLoanAcct转换ClsLoanAcctWithAssignedId
     *
     * @param clsLoanAcct
     * @return
     */
    ClsLoanAcctWithAssignedId toClsLoanAcctWithAssignedId(ClsLoanAcct clsLoanAcct);
    /**
     * ClsLoanExt转换ClsLoanExtWithAssignedId
     *
     * @param clsLoanExt
     * @return
     */
    ClsLoanExtWithAssignedId toClsLoanExtWithAssignedId(ClsLoanExt clsLoanExt);
    /**
     * ClsTerm转换ClsTermWithAssignedId
     *
     * @param clsTerm
     * @return
     */
    ClsTermWithAssignedId toClsTermWithAssignedId(ClsTerm clsTerm);
    /**
     * ClsTermTag转换ClsTermTagWithAssignedId
     *
     * @param clsTermTag
     * @return
     */
    ClsTermTagWithAssignedId toClsTermTagWithAssignedId(ClsTermTag clsTermTag);
    /**
     * ClsTermExt转换ClsTermExtWithAssignedId
     *
     * @param clsTermExt
     * @return
     */
    ClsTermExtWithAssignedId toClsTermExtWithAssignedId(ClsTermExt clsTermExt);
}
