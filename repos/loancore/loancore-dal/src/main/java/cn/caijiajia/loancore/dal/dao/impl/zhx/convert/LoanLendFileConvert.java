package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanLendFilePo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * LoanLendFileConvert
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanLendFileConvert {

    LoanLendFileConvert INSTANCE = Mappers.getMapper(LoanLendFileConvert.class);

    /**
     * LoanLendFileDO 转换 LoanLendFilePo
     *
     * @param loanLendFileDOList 领域对象
     * @return 数据库对象
     */
    List<LoanLendFilePo> convertLoanLendFilePoList(List<LoanLendFileDO> loanLendFileDOList);

    /**
     * LoanLendFilePo 转换 LoanLendFileDO
     *
     * @param loanLendFilePoList 数据库对象
     * @return 领域对象
     */
    List<LoanLendFileDO> convertLoanLendFileDOList(List<LoanLendFilePo> loanLendFilePoList);

    /**
     * LoanLendFilePo 转换 LoanLendFileDO
     *
     * @param loanLendFilePo 数据库对象
     * @return 领域对象
     */
    LoanLendFileDO convertLoanLendFileDO(LoanLendFilePo loanLendFilePo);

}
