package cn.caijiajia.customercenter.customer.mapper;

import cn.caijiajia.customercenter.customer.po.CustomerAddressParseInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 用户地址解析信息表操作mapper，原则上不允许在service里裸用mapper
 *
 * @author 黄士民
 * @date 2024/5/13 20:31
 */
public interface CustomerAddressParseInfoMapper extends BaseMapper<CustomerAddressParseInfo> {
}