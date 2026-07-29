package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.base.req.address.CustomerParseAddressInfoReq;
import cn.caijiajia.customercenter.base.resp.address.CustomerParseAddressInfoResp;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;

import java.util.List;

/**
 * 客户地址解析服务接口
 *
 * @author 付晓飞
 * @date 2024/5/7 8:21 下午
 */
public interface ICustomerAddressParseService {

    /**
     * 查询用户地址信息
     *
     * @param uid         用户uid
     * @param addressType 地址类型 {@link  CustomerParseAddressTypeEnum}
     * @param online      true:在线解析, false:从数据查，查不到则在线解析并将结构保存到数据库
     * @return 返回客户的地址相关信息
     */
    CustomerParseAddressInfoResp queryCustomerAddressInfo(String uid, Integer addressType, boolean online);

    /**
     * 批量查询用户地址信息
     *
     * @param uid          用户uid
     * @param addressTypes @see cn.caijiajia.customercenter.common.enums.ParseTypeEnum
     * @param online       true:在线解析, false:从数据查，查不到则在线解析并将结构保存到数据库
     * @return 返回客户的地址相关信息
     */
    List<CustomerParseAddressInfoResp> listCustomerAddressInfo(String uid, List<Integer> addressTypes, boolean online);

    /**
     * 解析用户地址信息
     *
     * @param req 地址请求的req
     * @return 返回客户的地址相关信息
     */
    CustomerParseAddressInfoResp parseAddressInfo(CustomerParseAddressInfoReq req);

    /**
     * 批量解析用户地址信息
     *
     * @param req 地址请求的req
     * @return 返回客户的地址相关信息
     */
    List<CustomerParseAddressInfoResp> batchParseAddressInfo(List<CustomerParseAddressInfoReq> req);

    /**
     * 异步保存地址解析后的结果
     *
     * @param customerAddressParseInfoBo 地址解析信息
     */
    void saveOrUpdateUserAddressParseInfo(CustomerAddressParseInfoBo customerAddressParseInfoBo);

    /**
     * 获取身份证地址所在城市
     *
     * @param uid 用户uid
     */
    String getIdCardAddressCity(String uid);

}
