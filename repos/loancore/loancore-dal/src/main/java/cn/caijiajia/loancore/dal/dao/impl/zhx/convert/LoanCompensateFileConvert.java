package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;


import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCompensateFilePo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 代偿文件转换
 * @description: LoanCompensateFileConvert
 * @author: zfl
 * @create: 2025-09-05 10:31
 **/

@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanCompensateFileConvert {

    LoanCompensateFileConvert INSTANCE = Mappers.getMapper(LoanCompensateFileConvert.class);

    /**
     * LoanCompensateFileDO 转换 LoanCompensateFilePo
     *
     * @param loanCompensateFileDOList 领域对象
     * @return 数据库对象
     */
    List<LoanCompensateFilePo> convertLoanCompensateFilePoList(List<LoanCompensateFileDO> loanCompensateFileDOList);

    /**
     * LoanCompensateFilePo 转换 LoanCompensateFileDO
     *
     * @param loanCompensateFilePoList 数据库对象
     * @return 领域对象
     */
    List<LoanCompensateFileDO> convertLoanCompensateFileDOList(List<LoanCompensateFilePo> loanCompensateFilePoList);

    /**
     * LoanCompensateFilePo 转换 LoanCompensateFileDO
     *
     * @param loanCompensateFilePo 数据库对象
     * @return 领域对象
     */
    LoanCompensateFileDO convertLoanCompensateFileDO(LoanCompensateFilePo loanCompensateFilePo);

}
