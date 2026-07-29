package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.ThirdPartyPlatformUserFollow;
import cn.caijiajia.user.domain.ThirdPartyPlatformUserFollowExample;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface ThirdPartyPlatformUserFollowMapper {
	int countByExample(ThirdPartyPlatformUserFollowExample example);

	int deleteByExample(ThirdPartyPlatformUserFollowExample example);

	@Delete({
			"delete from `third_party_platform_user_follow`",
			"where `id` = #{id,jdbcType=BIGINT}"
	})
	int deleteByPrimaryKey(Long id);

	@Insert({
			"insert into `third_party_platform_user_follow` (`open_id`, `follow_status`, ",
			"`first_follow_at`, `last_unfollow_at`, ",
			"`created_at`, `updated_at`)",
			"values (#{openId,jdbcType=VARCHAR}, #{followStatus,jdbcType=VARCHAR}, ",
			"#{firstFollowAt,jdbcType=TIMESTAMP}, #{lastUnfollowAt,jdbcType=TIMESTAMP}, ",
			"#{createdAt,jdbcType=TIMESTAMP}, #{updatedAt,jdbcType=TIMESTAMP})"
	})
	@Options(useGeneratedKeys=true,keyProperty="id")
	int insert(ThirdPartyPlatformUserFollow record);

	int insertSelective(ThirdPartyPlatformUserFollow record);

	List<ThirdPartyPlatformUserFollow> selectByExample(ThirdPartyPlatformUserFollowExample example);

	@Select({
			"select",
			"`id`, `open_id`, `follow_status`, `first_follow_at`, `last_unfollow_at`, `created_at`, ",
			"`updated_at`",
			"from `third_party_platform_user_follow`",
			"where `id` = #{id,jdbcType=BIGINT}"
	})
	@ResultMap("BaseResultMap")
	ThirdPartyPlatformUserFollow selectByPrimaryKey(Long id);

	int updateByExampleSelective(@Param("record") ThirdPartyPlatformUserFollow record, @Param("example") ThirdPartyPlatformUserFollowExample example);

	int updateByExample(@Param("record") ThirdPartyPlatformUserFollow record, @Param("example") ThirdPartyPlatformUserFollowExample example);

	int updateByPrimaryKeySelective(ThirdPartyPlatformUserFollow record);

	@Update({
			"update `third_party_platform_user_follow`",
			"set `open_id` = #{openId,jdbcType=VARCHAR},",
			"`follow_status` = #{followStatus,jdbcType=VARCHAR},",
			"`first_follow_at` = #{firstFollowAt,jdbcType=TIMESTAMP},",
			"`last_unfollow_at` = #{lastUnfollowAt,jdbcType=TIMESTAMP},",
			"`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
			"`updated_at` = #{updatedAt,jdbcType=TIMESTAMP}",
			"where `id` = #{id,jdbcType=BIGINT}"
	})
	int updateByPrimaryKey(ThirdPartyPlatformUserFollow record);
}