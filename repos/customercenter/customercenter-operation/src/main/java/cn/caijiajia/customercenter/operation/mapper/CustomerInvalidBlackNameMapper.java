package cn.caijiajia.customercenter.operation.mapper;


import cn.caijiajia.customercenter.operation.po.CustomerInvalidBlackName;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 功能描述：客户名字黑名单数据表操作mapper
 *
 * @author 刘豪
 * @date 2024/4/30 16:00
 */
public interface CustomerInvalidBlackNameMapper extends BaseMapper<CustomerInvalidBlackName> {

    @Select({
            "<script>",
            "select distinct name as name from",
            "customer_invalid_black_name",
            "</script>"
    })
    List<String> findAllBlackNames();
}
