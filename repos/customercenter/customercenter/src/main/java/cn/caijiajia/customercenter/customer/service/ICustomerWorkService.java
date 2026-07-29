package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.req.customer.work.CustomerWorkCreateReq;
import cn.caijiajia.customercenter.customer.po.CustomerWorkInfo;

import java.util.List;

/**
 * 用户职业服务接口
 *      处理用户的职业、公司等信息数据
 *
 * @author 付晓飞
 * @date 2024/5/7 8:19 下午
 */
public interface ICustomerWorkService {

    /**
     * 保存用户职业信息
     * @param workCreateReq     工作创建请求
     * @return 保存数据条数
     */
    int saveCustomerWork(CustomerWorkCreateReq workCreateReq);

    /**
     * 查询用户职业信息
     * @param uid           用户id
     * @param channel       渠道
     * @param queryHistory   是否查询历史数据
     */
    List<CustomerWorkInfo> findWorkInfo(String uid, String channel, boolean queryHistory);

    /**
     * 处理用户职业信息
     * @param req   客户创建请求
     * @return  客户工作信息
     */
    CustomerWorkInfo createCustomerWorkInfo(CustomerCreateReq req);
}
