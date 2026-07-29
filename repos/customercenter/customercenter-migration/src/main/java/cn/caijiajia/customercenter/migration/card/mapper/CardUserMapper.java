package cn.caijiajia.customercenter.migration.card.mapper;

import cn.caijiajia.customercenter.migration.card.po.User;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;

/**
 * 卡实名用户mapper
 *
 * @author 付晓飞
 * @date 2024/7/16 下午3:29
 */
public interface CardUserMapper extends BaseMapper<User> {

    @Select("select created_at from user where uid = #{uid}")
    Date findByUid(@Param(value = "uid") String uid);

}
