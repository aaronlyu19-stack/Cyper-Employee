package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionLatestReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionQueryForm;
import cn.caijiajia.customercenter.base.resp.CustomerCollectionDto;

import java.util.List;
import java.util.Map;

/**
 * 客户号码服务接口
 * 该数据为客户的所有关联的联系人
 *
 * @author 付晓飞
 * @date 2024/5/7 7:30 下午
 */
public interface ICustomerContactCollectionService {

    /**
     * 添加联系人
     *
     * @param contactCollectionBo
     */
    void addContactCollection(ContactCollectionSaveReq contactCollectionBo);

    /**
     * 根据uid删除号码记录
     *
     * @param uid
     */
    void deleteContactCollection(String uid);

    /**
     * 查询多个uid最新的号码服务列表
     *
     * @param customerCollectionLatestReq 请求参数
     * @return
     */
    Map<String, List<CustomerCollectionDto>> queryCustomerCollectionLatest(CustomerCollectionLatestReq customerCollectionLatestReq);

    /**
     * 根据时间区间，查询多个uid的号码类型数据
     *
     * @param queryForm 请求参数
     * @return
     */
    Map<String, List<CustomerCollectionDto>> queryCustomerCollectionList(CustomerCollectionQueryForm queryForm);

    /**
     * 批量保存号码服务数据
     *
     * @param contactCollectionForms
     */
    void batchSaveContactCollection(List<ContactCollectionSaveReq> contactCollectionForms);

}
