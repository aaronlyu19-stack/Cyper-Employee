package cn.caijiajia.customercenter.operation.mapper;


import cn.caijiajia.customercenter.operation.po.CustomerTemplateLog;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.customeroperation.common.vo.CustomerTemplateLogVo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 功能描述：客户信息模版表修改日志的数据表操作mapper
 *
 * @author 刘豪
 * @date 2024/4/30 16:00
 */
public interface CustomerTemplateLogMapper extends BaseMapper<CustomerTemplateLog> {

    /**
     * 查询模版日志，聚合模版变查出来模版字段名称
     *
     * @param customerTemplateQueryReq
     * @return
     */
    @Select({
            "<script>",
            "select log.template_type as templateType, log.created_by as createdBy, log.updated_at as updatedAt,log" +
                    ".last_info as lastInfo, ",
            "log.curr_info as currInfo, log.code, log.change_attr as changeAttr, log.action as action, log.biz_serial" +
                    " as bizSerial, base.name as name from",
            "customer_template_log log",
            "left join",
            "customer_template_properties base",
            "on log.`tenant_id`=base.`tenant_id`",
            "and log.`code`=base.`code`",
            "and log.`template_type`= base.`template_type`",
            "<where>",
            "<if test=\"tenantId!= null and tenantId != '' \">AND log.`tenant_id` = #{tenantId} </if>",
            "<if test=\"code!= null and code != '' \">AND log.`code` LIKE CONCAT('%', #{code}, '%')  </if>",
            "<if test=\"name!= null and name != '' \">AND base.`name` LIKE CONCAT('%', #{name}, '%') </if>",
            "<if test=\"templateType!= null and templateType != '' \">AND log.`template_type` = #{templateType} </if>",
            "<if test=\"startTime!= null \">AND log.`updated_at` &gt;= #{startTime} </if>",
            "<if test=\"endTime!= null \">AND log.`updated_at` &lt;= #{endTime}</if>",
            "</where>",
            "ORDER BY log.updated_at DESC",
            "</script>"
    })
    List<CustomerTemplateLogVo> getTemplateLogs(CustomerTemplateQueryReq customerTemplateQueryReq);
}
