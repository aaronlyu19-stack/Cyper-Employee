package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.enums.MobileTypeEnum;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.resp.customer.CustomerAddressDto;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMobileInfo;

import java.util.List;

/**
 * 客户联系信息接口，包括用户地址信息和联系人信息处理
 *  联系人信息数据为客户第一、二、三、四等顺位联系人数据处理接口
 *  区别{@link ICustomerContactCollectionService}
 *  地址信息数据为用户使用过的地址信息，区别地址解析的数据及对应的处理接口：{@link ICustomerAddressParseService}
 *
 * @author 付晓飞
 * @date 2024/5/7 8:23 下午
 */
public interface ICustomerContactService {

    /**
     * 处理客户手机号信息 - 只在创建客户时调用
     * 会先将现有的所有手机号信息状态置为历史，然后写入新的手机号
     *
     * @param req      客户信息请求
     */
    void createCustomerMobileHandle(CustomerCreateReq req);

    /**
     * 添加客户联系方式
     * 一个渠道内不允许有重复的联系方式，但多个渠道可以重复
     *
     * @param req 用户ID
     */
    void addCustomerMobile(CustomerMobileReq req);

    /**
     * 查找客户手机号
     *
     * @param uid     用户ID
     * @param channel 渠道（非必传）
     * @return 客户手机号信息
     */
    List<CustomerMobileInfo> findMoblieList(String uid, String channel);

    /**
     * 查找客户手机号
     *
     * @param customerNo 客户编号
     * @param mobileType 手机类型
     * @return 客户手机号信息
     */
    List<CustomerMobileInfo> lastMobileInfo(String customerNo, MobileTypeEnum mobileType);

    /**
     * 查找客户联系人
     *
     * @param uid     用户ID
     * @param channel 渠道（非必传）
     * @param queryHistory  是否查询历史数据
     * @return 客户主要信息
     */
    List<CustomerContactInfo> findContactList(String uid, String channel, boolean queryHistory);

    /**
     * 处理客户联系人信息 - 只在进件时调用
     * 会先将现有的联系人状态置为历史，然后写入新的联系人
     *
     * @param req 客户信息请求
     * @param mainInfo  客户主信息
     */
    void createCustomerContactInfo(CustomerCreateReq req, CustomerMainInfo mainInfo);

    /**
     * 覆盖联系人信息
     *
     * @param req 新的联系人列表
     * @return 插入成功的联系人的数量
     */
    int overrideContactList(CustomerContactCreateReq req);

    /**
     * 追加地址信息
     *
     * @param req 新的地址信息
     * @return 插入成功的地址的地址类型及对应的地址id
     */
    Long addAddress(CustomerAddressCreateReq req);

    /**
     * 处理客户地址信息 - 只在进件时调用
     * 依次处理进件地址、联系地址、户籍地址
     *
     * @param req 客户信息请求
     * @param mainInfo  客户主信息
     */
    void createCustomerAddress(CustomerCreateReq req, CustomerMainInfo mainInfo);

    /**
     * 查找地址信息
     *
     * @param uid           用户ID
     * @param channel       渠道（非必传）
     * @param addressType   地址类型
     * @return 地址信息
     */
    List<CustomerAddressDto> findAddressList(String uid, String channel, String addressType);

    /**
     * 查找最新的lbs地址信息
     *
     * @param uid           用户ID
     * @return 地址信息
     */
    CustomerAddressDto findLastLBSAddress(String uid);

    /**
     * 查找用户地址信息（申请地址、居住地址、借款居住地址）
     *
     * @param customerMainInfo  客户主信息
     * @return 地址信息
     */
    List<CustomerAddressDto> findCustomerAddress(CustomerMainInfo customerMainInfo);

    /**
     * 删除客户联系人信息
     * 包括手机号码、联系人、地址信息
     *
     * @param uid 用户ID
     */
    void deleteByUid(String uid);
}
