package cn.caijiajia.customercenter.customer.mapper;

import cn.caijiajia.customercenter.customer.bo.ImageQueryConfig;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 客户核心数据主表的数据操作mapper，原则上不允许在service里裸用mapper
 *
 * @author 林选伟
 * @date 2024/4/23 12:01
 */
public interface CustomerMainInfoMapper extends BaseMapper<CustomerMainInfo> {

    @Update("update customer_main_info set realname_time = null where uid = #{uid}")
    void updateRealnameTimeEmpty(@Param("uid") String uid);

    List<CustomerMainInfo> findCustomerByImageQueryConfig(ImageQueryConfig imageQueryConfig);

    @Select("<script>" +
            "select  id as Id, uid as Uid, updated_at as UpdatedAt, face_ids as FaceIds, certificate_front_id as CertificateFrontId, certificate_back_id as CertificateBackId " +
            "from customer_main_info " +
            "where 1= 1 " +
            "<if test=\"minId!= null and minId != '' \"> AND id &gt;= #{minId} </if>" +
            "<if test=\"maxId!= null and maxId != '' \"> AND id &lt; #{maxId} </if>" +
            "order by id asc " +
            "limit #{pageSize}" +
            "</script>")
    List<CustomerMainInfo> findCustomerByImageQueryConfig(@Param("pageSize") int pageSize,
                                               @Param("minId") Integer minId, @Param("maxId") Integer maxId
    );

    /**
     * 更新客户收入上下限
     *
     * @param uid 用户ID
     * @param incomeLowerLimit 收入下限
     * @param incomeUpperLimit 收入上限
     */
    @Update("update customer_main_info set income_lower_limit = #{incomeLowerLimit}, income_upper_limit = #{incomeUpperLimit} where uid = #{uid}")
    void updateIncomeRange(@Param("uid") String uid,
                          @Param("incomeLowerLimit") Integer incomeLowerLimit,
                          @Param("incomeUpperLimit") Integer incomeUpperLimit);

}
