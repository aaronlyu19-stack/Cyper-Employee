package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanFilePo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * LoanFileConvert
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanFileConvert {

    LoanFileConvert INSTANCE = Mappers.getMapper(LoanFileConvert.class);

    /**
     * LoanFileDO 转换 LoanFilePo
     *
     * @param loanFileDOList 领域对象
     * @return 数据库对象
     */
    List<LoanFilePo> convertLoanFilePoList(List<LoanFileDO> loanFileDOList);

    /**
     * LoanFilePo 转换 LoanFileDO
     *
     * @param loanFilePoList 数据库对象
     * @return 领域对象
     */
    List<LoanFileDO> convertLoanFileDOList(List<LoanFilePo> loanFilePoList);

    /**
     * LoanFilePo 转换 LoanFileDO
     *
     * @param loanFilePo 数据库对象
     * @return 领域对象
     */
    LoanFileDO convertLoanFileDO(LoanFilePo loanFilePo);

}
