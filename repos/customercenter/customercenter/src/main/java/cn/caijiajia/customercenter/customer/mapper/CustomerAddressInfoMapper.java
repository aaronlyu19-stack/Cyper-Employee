package cn.caijiajia.customercenter.customer.mapper;


import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 客户所有地址的数据表操作mapper，原则上不允许在service里裸用mapper
 *
 * @author 林选伟
 * @date 2024/4/23 14:13
 */
public interface CustomerAddressInfoMapper extends BaseMapper<CustomerAddressInfo> {
}
