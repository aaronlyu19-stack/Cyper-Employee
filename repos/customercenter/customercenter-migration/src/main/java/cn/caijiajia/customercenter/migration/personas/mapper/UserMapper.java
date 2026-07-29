package cn.caijiajia.customercenter.migration.personas.mapper;

import cn.caijiajia.customercenter.migration.personas.po.User;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

/**
 * @author 黄昊
 * @date 2024/6/28 10:44 AM
 */
public interface UserMapper extends BaseMapper<User> {

    @Select("select customer_no from user where uid = #{uid}")
    String selectCustomerNoByUid(String uid);

}
