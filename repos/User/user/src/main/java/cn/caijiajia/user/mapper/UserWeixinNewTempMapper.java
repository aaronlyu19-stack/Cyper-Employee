package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserWeixinNewTemp;
import cn.caijiajia.user.domain.UserWeixinNewTempExample;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface UserWeixinNewTempMapper {
    int countByExample(UserWeixinNewTempExample example);

    int deleteByExample(UserWeixinNewTempExample example);

    @Delete({
            "delete from `user_weixin_new_temp`",
            "where `id` = #{id,jdbcType=BIGINT}"
    })
    int deleteByPrimaryKey(Long id);

    @Insert({
            "insert into `user_weixin_new_temp` (`open_id`, `union_id`, ",
            "`bind_from`, `status`, ",
            "`created_at`, `updated_at`)",
            "values (#{openId,jdbcType=VARCHAR}, #{unionId,jdbcType=VARCHAR}, ",
            "#{bindFrom,jdbcType=VARCHAR}, #{status,jdbcType=VARCHAR}, ",
            "#{createdAt,jdbcType=TIMESTAMP}, #{updatedAt,jdbcType=TIMESTAMP})"
    })
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(UserWeixinNewTemp record);

    int insertSelective(UserWeixinNewTemp record);

    List<UserWeixinNewTemp> selectByExample(UserWeixinNewTempExample example);

    @Select({
            "select",
            "`id`, `open_id`, `union_id`, `bind_from`, `status`, `created_at`, `updated_at`",
            "from `user_weixin_new_temp`",
            "where `id` = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("BaseResultMap")
    UserWeixinNewTemp selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UserWeixinNewTemp record, @Param("example") UserWeixinNewTempExample example);

    int updateByExample(@Param("record") UserWeixinNewTemp record, @Param("example") UserWeixinNewTempExample example);

    int updateByPrimaryKeySelective(UserWeixinNewTemp record);

    @Update({
            "update `user_weixin_new_temp`",
            "set `open_id` = #{openId,jdbcType=VARCHAR},",
            "`union_id` = #{unionId,jdbcType=VARCHAR},",
            "`bind_from` = #{bindFrom,jdbcType=VARCHAR},",
            "`status` = #{status,jdbcType=VARCHAR},",
            "`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
            "`updated_at` = #{updatedAt,jdbcType=TIMESTAMP}",
            "where `id` = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(UserWeixinNewTemp record);
}