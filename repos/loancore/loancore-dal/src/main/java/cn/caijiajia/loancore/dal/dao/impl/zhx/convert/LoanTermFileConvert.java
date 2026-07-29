package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanTermFilePo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * LoanTermFileConvert
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanTermFileConvert {

    LoanTermFileConvert INSTANCE = Mappers.getMapper(LoanTermFileConvert.class);

    /**
     * LoanTermFileDO 转换 LoanTermFilePo
     *
     * @param loanTermFileDOList 领域对象
     * @return 数据库对象
     */
    List<LoanTermFilePo> convertLoanTermFilePoList(List<LoanTermFileDO> loanTermFileDOList);

    /**
     * LoanTermFilePo 转换 LoanTermFileDO
     *
     * @param loanTermFilePoList 数据库对象
     * @return 领域对象
     */
    List<LoanTermFileDO> convertLoanTermFileDOList(List<LoanTermFilePo> loanTermFilePoList);

}
