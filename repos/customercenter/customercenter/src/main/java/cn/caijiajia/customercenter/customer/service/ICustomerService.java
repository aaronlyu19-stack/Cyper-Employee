package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.enums.CustomerEventType;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.req.customer.*;
import cn.caijiajia.customercenter.base.resp.customer.CustomerCloseActionResult;
import cn.caijiajia.customercenter.base.resp.customer.CustomerImageDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;

import java.util.List;

/**
 * 客户信息管理服务接口
 * 主要对用户信息的增删改查进行操作
 *
 * @author 付晓飞
 * @date 2024/5/7 7:15 下午
 */
public interface ICustomerService {

    /**
     * 创建交易客户
     *
     * @param req 客户信息
     * @return 客户号，若创建失败，为空
     */
    String preCreate(CustomerPreCreateReq req);

    /**
     * 创建客户(只能由applycenter写入)
     * 进件：插入
     * 重申：覆盖更新
     *
     * @param req 客户信息
     * @return 客户号，若创建失败，为空
     */
    String create(CustomerCreateReq req);

    /**
     * 客户实名处理
     *
     * @param realNameReq 客户实名信息
     */
    String realName(CustomerRealNameReq realNameReq);

    /**
     * 查询客户信息
     * 可以根据需要查询的信息类型查询不同的客户信息，可以查询多种类型
     *
     * @param customerQueryReq 客户信息查询请求
     * @return 客户信息
     */
    CustomerInfoDto findCustomer(CustomerQueryReq customerQueryReq);

    /**
     * 注销执行，没有校验
     *
     * @param closeActionReq 客户信息查询请求
     * @return 客户信息
     */
    CustomerCloseActionResult customerCloseAction(CustomerCloseActionReq closeActionReq);

    /**
     * 批量查询客户信息
     * 可以根据需要查询的信息类型查询不同的客户信息，可以查询多种类型
     *
     * @param batchQueryReq 客户信息批量查询请求
     * @return 客户信息
     */
    List<CustomerInfoDto> findCustomerBatch(CustomerBatchQueryReq batchQueryReq);

    /**
     * 更新个人信息
     * 先写主表信息，再写渠道表信息
     *
     * @param req 新的个人信息
     * @return 是否成功
     */
    boolean updateInfo(CustomerUpdateReq req);

    /**
     * 更新客户证件信息
     * 更新内容包括：更新主表信息，更新渠道表
     *
     * @param req 客户证件信息
     * @return 是否成功
     * @throws cn.caijiajia.mvc.exceptions.CjjClientException 数据校验失败时异常
     */
    boolean updateCustomerCertificate(CustomerCertificateUpdateReq req);

    /**
     * 注销客户
     *
     * @param req 注销请求
     * @return 是否成功
     */
    boolean close(CustomerStatusReq req);

    /**
     * 客户管制
     *
     * @param req 管制请求
     * @return 是否成功
     */
    boolean block(CustomerStatusReq req);

    /**
     * 客户解除管制
     *
     * @param req 管制请求
     * @return 是否成功
     */
    boolean unblock(CustomerStatusReq req);

    /**
     * 客户学历信息信息处理
     *
     * @param req 客户学历信息
     * @return 是否成功
     */
    boolean educationProcess(CustomerEducationReq req);

    /**
     * 更换手机号
     *
     * @param bizSerial 流水号
     * @param newMobile 新手机号
     * @param uid       修改手机号的uid
     * @return 变更结果：true 变更成功，false 变更失败
     */
    boolean changeMobile(String bizSerial, String newMobile, String uid);

    /**
     * by uid删除所有信息
     * 包括卡信息和客户信息
     *
     * @param req 删除请求
     * @return 是否成功
     */
    String deleteAllInfoByUid(BaseReq req);

    /**
     * 查询客户影像信息
     *
     * @param uid             uid
     * @param customerNo      客户号
     * @param certificateNo   证件号
     * @param certificateType 证件类型
     * @param queryScore      是否查询分数
     * @param queryBase64     是否查询base64
     * @return 客户影像信息
     */
    List<CustomerImageDto> queryCustomerImageInfo(String uid, String customerNo, String certificateNo, String certificateType, boolean queryScore, boolean queryBase64);

    /**
     * 发送客户变更消息
     *
     * @param req               客户变更信息
     * @param customerEventType 客户消息类型
     * @param customerMainInfo  客户信息
     */
    void sendCustomerMsg(BaseReq req, CustomerMainInfo customerMainInfo, CustomerEventType customerEventType);
}
