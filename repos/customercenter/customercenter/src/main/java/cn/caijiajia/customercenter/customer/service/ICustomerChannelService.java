package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;

import java.util.List;

/**
 * 客户渠道信息服务接口
 *
 * @author 付晓飞
 * @date 2024/5/7 8:23 下午
 */
public interface ICustomerChannelService {

    /**
     * 查找渠道客户
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 客户主要信息
     */
    CustomerChannelInfo findChannelCustomer(String uid, String channel);

    /**
     * 查找渠道客户列表
     *
     * @param uid     用户ID
     * @return 客户渠道信息列表
     */
    List<CustomerChannelInfo> channelInfoList(String uid);

    /**
     * 查找最近修改的渠道客户信息
     *
     * @param customerNo     客户号
     * @return 最近修改的客户渠道信息
     */
    CustomerChannelInfo lastChannelInfo(String customerNo);

    /**
     * 处理客户渠道信息
     * 若客户渠道信息已存在，则进行更新；否则进行创建
     *
     * @param req 客户信息请求
     * @return 最新的客户渠道信息
     */
    CustomerChannelInfo createCustomerChannelInfo(CustomerCreateReq req);

    /**
     * 更新客户渠道信息
     *
     * @param customerChannelInfo 客户渠道信息
     * @return 是否更新成功
     */
    CustomerChannelInfo updateChannelCustomer(CustomerChannelInfo customerChannelInfo);

    /**
     * 更新客户支付宝账户信息
     *
     * @param uid 客户uid
     * @param account 支付宝账户
     */
    void updateCustomerAlipayAccount(String uid, String account);

    /**
     * 根据uid删除客户渠道信息
     * @param uid 用户ID
     */
    void deleteByUid(String uid);
}
