package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.GuaranteeBankInfoDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.GuaranteeBankInfoPo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 合作资方对象转换
 *
 * @author zfl
 * @date 2025/5/14 11:33
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        uses = DateMapper.class)
public interface GuaranteeBankInfoConvert {
    GuaranteeBankInfoConvert INSTANCE = Mappers.getMapper(GuaranteeBankInfoConvert.class);

    /**
     * 转换合作资方对象
     *
     * @param guaranteeBankInfoDO 担保方合作资方DO
     * @return 担保方合作资方Po
     */
    GuaranteeBankInfoPo convertGuaranteeBankInfo(GuaranteeBankInfoDO guaranteeBankInfoDO);

    /**
     * 转换合作资方对象
     *
     * @param guaranteeBankInfoPo 担保方合作资方Po
     * @return 担保方合作资方DO
     */
    GuaranteeBankInfoDO convertGuaranteeBankInfo(GuaranteeBankInfoPo guaranteeBankInfoPo);

    /**
     * 批量转换合作资方对象
     *
     * @param guaranteeBankInfoDOs 担保方合作资方DO
     * @return 担保方合作资方Po
     */
    List<GuaranteeBankInfoPo> convertGuaranteeBankInfoPos(List<GuaranteeBankInfoDO> guaranteeBankInfoDOs);

    /**
     * 批量转换合作资方对象
     *
     * @param guaranteeBankInfoPos 担保方合作资方Po
     * @return 担保方合作资方DO
     */
    List<GuaranteeBankInfoDO> convertGuaranteeBankInfoDos(List<GuaranteeBankInfoPo> guaranteeBankInfoPos);

    /**
     * 合并合作资方对象
     *
     * @param source 担保方合作资方DO
     * @param target 担保方合作资方DO
     */
    void mergeGuaranteeBankInfoDO(GuaranteeBankInfoDO source, @MappingTarget GuaranteeBankInfoDO target);
}
