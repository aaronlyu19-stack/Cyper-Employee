package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanRepayFilePo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * LoanRepayFileConvert
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanRepayFileConvert {

    LoanRepayFileConvert INSTANCE = Mappers.getMapper(LoanRepayFileConvert.class);

    /**
     * LoanRepayFileDO 转换 LoanRepayFilePo
     *
     * @param loanRepayFileDOList 领域对象
     * @return 数据库对象
     */
    List<LoanRepayFilePo> convertLoanRepayFilePoList(List<LoanRepayFileDO> loanRepayFileDOList);

    /**
     * LoanRepayFilePo 转换 LoanRepayFileDO
     *
     * @param loanRepayFilePoList 数据库对象
     * @return 领域对象
     */
    List<LoanRepayFileDO> convertLoanRepayFileDOList(List<LoanRepayFilePo> loanRepayFilePoList);

    /**
     * LoanRepayFilePo 转换 LoanRepayFileDO
     *
     * @param loanRepayFilePo 数据库对象
     * @return 领域对象
     */
    LoanRepayFileDO convertLoanRepayFileDO(LoanRepayFilePo loanRepayFilePo);

    LoanRepayFileDO convertLoanRepayFileDO(LoanRepayFileDO loanRepayFileDO);

}
