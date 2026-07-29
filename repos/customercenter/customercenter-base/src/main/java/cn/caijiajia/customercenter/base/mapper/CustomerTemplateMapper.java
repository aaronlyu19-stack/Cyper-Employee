package cn.caijiajia.customercenter.base.mapper;

import cn.caijiajia.customercenter.base.po.CustomerTemplate;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

/**
 * 功能描述：客户信息模版表数据表操作mapper
 *
 * @author 刘豪
 * @date 2024/4/30 16:08
 */
public interface CustomerTemplateMapper extends BaseMapper<CustomerTemplate> {


    @Select({
            "<script>",
            "select count(distinct template_type) as total from",
            "customer_template_properties",
            "<where>",
            "<if test=\"tenantId!= null and tenantId != '' \">AND `tenant_id` = #{tenantId} </if>",
            "<if test=\"code!= null and code != '' \">AND `code` LIKE CONCAT('%', #{code}, '%')  </if>",
            "<if test=\"name!= null and name != '' \">AND `name` LIKE CONCAT('%', #{name}, '%') </if>",
            "<if test=\"templateType!= null and name != '' \">AND `template_type` = #{templateType} </if>",
            "<if test=\"startTime!= null \">AND `updated_at` &gt;= #{startTime} </if>",
            "<if test=\"endTime!= null \">AND `updated_at` &lt;= #{endTime}</if>",
            "</where>",
            "</script>"
    })
    long countTemplateTypeByCondition(CustomerTemplateQueryReq customerTemplateQueryReq);

}
