package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.ParamsMapConfigMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/4/21 15:43
 */
public interface ParamsMapConfigWrapMapper extends ParamsMapConfigMapper {
    @Select({"select * from params_map_config",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `interface_code` = #{interfaceCode,jdbcType=VARCHAR} "
                    + "and `param_type` = #{paramType,jdbcType=VARCHAR}"})
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.ParamsMapConfigMapper.BaseResultMap")
    List<ParamsMapConfig> queryByChannelAndInterfaceCodeAndParamType(@Param("channel") String channel,
                                                                     @Param("interfaceCode") String interfaceCode,
                                                                     @Param("paramType") String paramType);

    @Select({"select * from params_map_config",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `interface_code` = #{interfaceCode,jdbcType=VARCHAR} "})
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.ParamsMapConfigMapper.BaseResultMap")
    List<ParamsMapConfig> queryByChannelAndInterfaceCode(@Param("channel") String channel,
                                                         @Param("interfaceCode") String interfaceCode);
}
