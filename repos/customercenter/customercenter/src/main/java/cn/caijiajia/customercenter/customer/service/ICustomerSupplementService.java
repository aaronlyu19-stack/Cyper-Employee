package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.base.req.CustomerSupplementQueryReq;
import cn.caijiajia.customercenter.customer.po.CustomerSupplementInfo;

import java.util.List;

/**
 * 客户补件信息操作 Service
 *
 * @author 付晓飞
 * @date 2024/6/28 上午11:34
 */
public interface ICustomerSupplementService {

    /**
     * 补件信息添加
     * @param req   补件数据
     */
    void saveSupplementData(CustomerSupplementDto req);

    /**
     * 补件信息修改
     * @param req       补件信息修改请求
     */
    void updateSupplementData(CustomerSupplementDto req);

    /**
     * 补件信息查询
     * @param uid       用户ID
     * @param type      补件类型
     * @param scene     场景
     * @param secScene  子场景
     * @return  补件信息列表
     */
    List<CustomerSupplementInfo> querySupplementInfo(String uid, String type, String scene, String secScene);

    /**
     * 补件信息查询
     * @param req       补件信息查询请求
     * @return  补件信息列表
     */
    List<CustomerSupplementInfo> querySupplementInfo(CustomerSupplementQueryReq req);
}
