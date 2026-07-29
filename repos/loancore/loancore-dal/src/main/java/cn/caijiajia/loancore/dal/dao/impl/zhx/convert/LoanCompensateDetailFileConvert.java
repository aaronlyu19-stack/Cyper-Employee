package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;


import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateDetailFileDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanCompensateDetailFilePo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 代偿文件转换
 * @description: LoanCompensateDetailFileConvert
 * @author: zfl
 * @create: 2025-09-05 10:31
 **/

@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanCompensateDetailFileConvert {

    LoanCompensateDetailFileConvert INSTANCE = Mappers.getMapper(LoanCompensateDetailFileConvert.class);

    /**
     * LoanCompensateDetailFileDo 转换 LoanCompensateDetailFilePo
     *
     * @param loanCompensateDetailFileDOList 领域对象
     * @return 数据库对象
     */
    List<LoanCompensateDetailFilePo> convertLoanCompensateDetailFilePoList(List<LoanCompensateDetailFileDO> loanCompensateDetailFileDOList);

    /**
     * LoanCompensateDetailFilePo 转换 LoanCompensateDetailFileDo
     *
     * @param loanCompensateDetailFilePoList 数据库对象
     * @return 领域对象
     */
    List<LoanCompensateDetailFileDO> convertLoanCompensateDetailFileDoList(List<LoanCompensateDetailFilePo> loanCompensateDetailFilePoList);

    /**
     * LoanCompensateDetailFilePo 转换 LoanCompensateDetailFileDo
     *
     * @param loanCompensateDetailFilePo 数据库对象
     * @return 领域对象
     */
    LoanCompensateDetailFileDO convertLoanCompensateDetailFileDo(LoanCompensateDetailFilePo loanCompensateDetailFilePo);

}
