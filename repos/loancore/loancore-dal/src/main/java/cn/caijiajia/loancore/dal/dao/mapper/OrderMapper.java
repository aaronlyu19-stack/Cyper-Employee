package cn.caijiajia.loancore.dal.dao.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsOrderEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 借据交易记录相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface OrderMapper {

    OrderMapper INSTANCE = Mappers.getMapper(OrderMapper.class);

    /**
     * 借据交易记录领域对象转实体对象
     *
     * @param orderDO 借据交易记录领域对象
     * @return 借据交易记录实体对象
     */
    ClsOrderEntity convertOrder(OrderDO orderDO);

    /**
     * 借据交易记录领域对象转实体对象-集合
     *
     * @param orderDOList 借据交易记录领域对象-集合
     * @return 借据交易记录实体对象-集合
     */
    List<ClsOrderEntity> convertOrder(List<OrderDO> orderDOList);

    /**
     * 借据交易记录实体对象转领域对象
     *
     * @param clsOrderEntity 借据交易记录实体对象
     * @return 借据交易记录领域对象
     */
    OrderDO convertOrderDomain(ClsOrderEntity clsOrderEntity);

    /**
     * 借据交易记录实体对象转领域对象-集合
     *
     * @param clsOrderEntityList 借据交易记录实体对象-集合
     * @return 借据交易记录领域对象-集合
     */
    List<OrderDO> convertOrderDomain(List<ClsOrderEntity> clsOrderEntityList);
}
