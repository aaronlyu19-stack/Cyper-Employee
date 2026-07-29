package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanRepayDetailFilePo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * LoanRepayDetailFileConvert
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanRepayDetailFileConvert {

    LoanRepayDetailFileConvert INSTANCE = Mappers.getMapper(LoanRepayDetailFileConvert.class);

    /**
     * LoanRepayDetailDO 转换 LoanRepayDetailFilePo
     *
     * @param loanRepayDetailDOList 领域对象
     * @return 数据库对象
     */
    List<LoanRepayDetailFilePo> convertRepayDetailFilePoList(List<LoanRepayDetailDO> loanRepayDetailDOList);

    /**
     * LoanRepayDetailFilePo 转换 LoanRepayDetailDO
     *
     * @param loanRepayDetailFilePoList 数据库对象
     * @return 领域对象
     */
    List<LoanRepayDetailDO> convertRepayDetailDOList(List<LoanRepayDetailFilePo> loanRepayDetailFilePoList);

}
