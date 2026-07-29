package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.InterfaceConfigMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

/**
 * @author wuxiaoxing
 * @date 2023/4/21 15:43
 */
public interface InterfaceConfigWrapMapper extends InterfaceConfigMapper {
    @Select({
            "select * from interface_config",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `interface_type` = #{interfaceType,jdbcType=VARCHAR} " +
                    "and `method_value` = #{methodValue,jdbcType=VARCHAR} limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.InterfaceConfigMapper.BaseResultMap")
    InterfaceConfig queryByChannelAndInterfaceTypeAndMethodValue(@Param("channel") String channel, @Param("interfaceType") String interfaceType, @Param("methodValue") String methodValue);

    @Select({
            "select * from interface_config",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `interface_code` = #{interfaceCode,jdbcType=VARCHAR} limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.InterfaceConfigMapper.BaseResultMap")
    InterfaceConfig queryByChannelAndInterfaceCode(@Param("channel") String channel, @Param("interfaceCode") String interfaceCode);
}
