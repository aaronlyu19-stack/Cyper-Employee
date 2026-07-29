package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.ExceptionHandleConfigMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.ExceptionHandleConfig;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/4/28 16:13
 */
public interface ExceptionHandleConfigWrapMapper extends ExceptionHandleConfigMapper {
    @Select({"select * from exception_handle_config",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `interface_code` = #{interfaceCode,jdbcType=VARCHAR} "})
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.ExceptionHandleConfigMapper.BaseResultMap")
    List<ExceptionHandleConfig> queryByChannelAndInterfaceCode(@Param("channel") String channel,
                                                               @Param("interfaceCode") String interfaceCode);
}
