package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.customer.CustomerBatchQueryReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCertificateUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerUpdateReq;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;

import java.util.Date;
import java.util.List;

/**
 * 客户主要信息服务接口
 *
 * @author 付晓飞
 * @date 2024/5/7 8:23 下午
 */
public interface ICustomerMainService {

    /**
     * 查找客户信息，优先以客户号为准查询，只要mainInfo存在即认为存在客户
     * 查询优先级：customerNo > uid > (certificateType + certificateNo)
     * 若有一个查询到数据，则返回该客户信息
     * 允许只传其中一个值，其他信息为空
     *
     * @param uid             用户ID
     * @param customerNo      客户ID
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    CustomerMainInfo findCustomer(String uid, String customerNo, CertificateType certificateType, String certificateNo);

    /**
     * 重载，查找一个客户，优先以客户号为准查询，只要mainInfo存在即认为存在客户
     * 查询优先级：customerNo > uid
     * 若有一个查询到数据，则返回该客户信息
     * 允许只传其中一个值，其他信息为空
     *
     * @param uid        用户ID
     * @param customerNo 客户ID
     * @return 客户主要信息
     */
    CustomerMainInfo findCustomer(String uid, String customerNo);

    /**
     * 重载，查找一个客户，优先以客户号为准查询，只要mainInfo存在即认为存在客户（不走缓存）
     * 查询优先级：customerNo > uid
     * 若有一个查询到数据，则返回该客户信息
     * 允许只传其中一个值，其他信息为空
     *
     * @param uid        用户ID
     * @param customerNo 客户ID
     * @return 客户主要信息
     */
    CustomerMainInfo findCustomerNotCache(String uid, String customerNo);

    /**
     * 重载，查找一个客户，优先以客户号为准查询，只要mainInfo存在即认为存在客户
     * 查询优先级：customerNo > uid
     * 若有一个查询到数据，则返回该客户信息
     * 允许只传其中一个值，其他信息为空
     *
     * @param uid 用户ID
     * @return 客户主要信息
     */
    CustomerMainInfo findCustomerByUid(String uid);

    /**
     * 重载，查找一个客户，优先以客户号为准查询，只要mainInfo存在即认为存在客户
     * 查询优先级：customerNo > uid
     * 若有一个查询到数据，则返回该客户信息
     * 允许只传其中一个值，其他信息为空
     *
     * @param customerNo 客户ID
     * @return 客户主要信息
     */
    CustomerMainInfo findCustomerByCustomerNo(String customerNo);

    /**
     * 根据证件号码和证件类型查询客户信息(实名)
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    CustomerMainInfo findCustomer(CertificateType certificateType, String certificateNo);

    /**
     * 根据证件号码和证件类型查询未注销客户信息
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    List<CustomerMainInfo> findCustomerNotClose(CertificateType certificateType, String certificateNo);

    /**
     * 根据证件号码和证件类型查询未注销客户信息(不区分是否实名)
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    List<CustomerMainInfo> findCustomerByCertificateNo(CertificateType certificateType, String certificateNo);



    /**
     * 根据证件号码和证件类型查询客户信息
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @return 客户主要信息
     */
    List<CustomerMainInfo> findCustomerListByIdCardNumber(CertificateType certificateType, String certificateNo);

    /**
     * 根据联系方式查询客户信息
     *
     * @param mobile 联系方式
     * @return 客户主要信息
     */
    List<CustomerMainInfo> findCustomerByMobile(String mobile);

    /**
     * 处理客户主要信息
     * 若客户主要信息存在，则进行更新；否则进行保存
     *
     * @param req 客户信息请求
     * @return 客户主要信息
     */
    CustomerMainInfo createCustomerMainInfo(CustomerCreateReq req);

    /**
     * 创建客户
     *
     * @param req            客户信息
     * @param realNameStatus 实名状态
     * @return 客户主要信息
     */
    CustomerMainInfo createCustomer(CustomerCreateReq req, CustomerRealnameStatus realNameStatus);

    /**
     * 更新客户信息
     *
     * @param updateReq 客户更新信息请求
     * @return 更新后的客户主要信息
     */
    CustomerMainInfo updateCustomer(CustomerUpdateReq updateReq);

    /**
     * 更新客户地址ID
     *
     * @param customerNo         客户号
     * @param uid                uid
     * @param applyAddressId     申请地址ID
     * @param residenceAddressId 居住地址ID
     */
    void updateAddressId(String customerNo, String uid, Long applyAddressId, Long residenceAddressId);

    /**
     * 更新客户证件信息
     *
     * @param certificateUpdateReq 客户证件信息更新请求
     * @return 更新后的客户主要信息
     */
    CustomerMainInfo updateCustomerCertificate(CustomerCertificateUpdateReq certificateUpdateReq);

    /**
     * 更新客户状态
     *
     * @param srcMainInfo  原客户主要信息
     * @param targetStatus 目标状态
     */
    void updateCustomerStatus(CustomerMainInfo srcMainInfo, CustomerStatusEnum targetStatus);

    /**
     * 更新客户实名状态
     *
     * @param srcMainInfo    原客户信息
     * @param realnameStatus 目标状态
     * @param realnameDate   实名时间
     */
    void updateCustomerRealnameStatus(CustomerMainInfo srcMainInfo, CustomerRealnameStatus realnameStatus, Date realnameDate);

    /**
     * 更新客户学位信息
     *
     * @param newDegree   新学位
     * @param newAcademic 新学历
     * @param srcMainInfo 原客户主要信息
     */
    void updateCustomerDegree(DegreeEnum newDegree, AcademicEnum newAcademic, CustomerMainInfo srcMainInfo);

    /**
     * 批量查询客户信息
     * @param queryReq  查询请求
     * @return  客户信息
     */
    List<CustomerMainInfo> findCustomerBatch(CustomerBatchQueryReq queryReq);

    /**
     * 删除客户信息
     * @param mainInfo 客户主信息
     */
    void delete(CustomerMainInfo mainInfo);

    /**
     * 根据uid查询客户号映射信息，如果uid对应客户号不存在，则生成
     *
     * @param uid 用户uid
     * @return uid-customerNo映射信息
     */
    String queryCustomerNo(String uid);

    /**
     * 将用户缓存置为失效
     *
     * @param customerNo 客户号
     * @param uid        客户id
     */
    void deleteCache(String customerNo, String uid);

    /**
     * 刷新缓存
     *
     * @param uid        客户id
     */
    void flashCache(String uid);

}
