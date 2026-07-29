package cn.caijiajia.customercenter.customer.mapper;


import cn.caijiajia.customercenter.customer.po.CustomerCompanyInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 客户名下公司表的数据表操作mapper，原则上不允许在service里裸用mapper
 *
 * @author 林选伟
 * @date 2024/4/23 12:01
 */
public interface CustomerCompanyInfoMapper extends BaseMapper<CustomerCompanyInfo> {
}
