package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserWechatDataDetail;
import cn.caijiajia.user.domain.UserWechatDataDetailExample;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface UserWechatDataDetailMapper {
    int countByExample(UserWechatDataDetailExample example);

    int deleteByExample(UserWechatDataDetailExample example);

    @Delete({
        "delete from `user_wechat_data_detail`",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int deleteByPrimaryKey(Long id);

    @Insert({
        "insert into `user_wechat_data_detail` (`batch_no`, `uid`, ",
        "`openid`, `status`, ",
        "`bind_status`, `created_at`, ",
        "`updated_at`)",
        "values (#{batchNo,jdbcType=VARCHAR}, #{uid,jdbcType=VARCHAR}, ",
        "#{openid,jdbcType=VARCHAR}, #{status,jdbcType=VARCHAR}, ",
        "#{bindStatus,jdbcType=VARCHAR}, #{createdAt,jdbcType=TIMESTAMP}, ",
        "#{updatedAt,jdbcType=TIMESTAMP})"
    })
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(UserWechatDataDetail record);

    int insertSelective(UserWechatDataDetail record);

    List<UserWechatDataDetail> selectByExample(UserWechatDataDetailExample example);

    @Select({
        "select",
        "`id`, `batch_no`, `uid`, `openid`, `status`, `bind_status`, `created_at`, `updated_at`",
        "from `user_wechat_data_detail`",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("BaseResultMap")
    UserWechatDataDetail selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UserWechatDataDetail record, @Param("example") UserWechatDataDetailExample example);

    int updateByExample(@Param("record") UserWechatDataDetail record, @Param("example") UserWechatDataDetailExample example);

    int updateByPrimaryKeySelective(UserWechatDataDetail record);

    @Update({
        "update `user_wechat_data_detail`",
        "set `batch_no` = #{batchNo,jdbcType=VARCHAR},",
          "`uid` = #{uid,jdbcType=VARCHAR},",
          "`openid` = #{openid,jdbcType=VARCHAR},",
          "`status` = #{status,jdbcType=VARCHAR},",
          "`bind_status` = #{bindStatus,jdbcType=VARCHAR},",
          "`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
          "`updated_at` = #{updatedAt,jdbcType=TIMESTAMP}",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(UserWechatDataDetail record);
}