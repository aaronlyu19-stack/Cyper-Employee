package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerInfoBaseBo;
import cn.caijiajia.customercenter.customer.po.CustomerHash;

import java.util.List;

/**
 * 客户信息哈希服务接口
 *
 * @author 付晓飞
 * @date 2024/5/7 8:23 下午
 */
public interface ICustomerHashService {

    /**
     * 保存或者更新用户的hash信心
     *
     * @param customerInfoBaseBo 入参bo
     */
    void saveOrUpdateCustomerHash(CustomerInfoBaseBo customerInfoBaseBo);

    /**
     * 根据hash类型 + md5查询匹配的所有数据返回
     *
     * @param md5  上游加密后的md5
     * @param type hash的类型 {@link HashTypeEnum}
     * @return 返回查询到的所有结果返回
     */
    List<CustomerHash> getCustomerHashByMd5(String md5, String type);
}
