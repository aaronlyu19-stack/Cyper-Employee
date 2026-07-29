package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.base.req.address.CustomerParseAddressInfoReq;
import cn.caijiajia.customercenter.base.resp.address.CustomerParseAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerParseAddressInfoFeignClient;
import cn.caijiajia.personas.common.req.ParseAddressInfoReq;
import cn.caijiajia.personas.common.resp.ParseAddressInfoResp;
import cn.caijiajia.personas.common.resp.ParseUserAddressInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 地址解析SDK处理接口
 *
 * @author 黄士民
 * @date 2024/7/27 14:47
 */
@Component
@Slf4j
public class CustomerParseAddressFeignClientProxy {

    @Autowired
    private CustomerParseAddressInfoFeignClient customerParseAddressInfoFeignClient;


    /**
     * 查询用户地址信息
     *
     * @param uid         用户uid
     * @param addressType 地址类型 {@link  CustomerParseAddressTypeEnum}
     * @param online      true:在线解析, false:从数据查，查不到则在线解析并将结构保存到数据库
     * @return 返回客户地址省市区行政区信息
     */
    public ParseUserAddressInfoResp queryUserAddressInfo(String uid, Integer addressType, boolean online) {
        return ccQueryUserAddressInfo(uid, addressType, online);
    }


    /**
     * 解析用户地址信息
     *
     * @param req 地址请求的req
     * @return 返回客户的地址相关信息
     */
    public ParseAddressInfoResp parseAddressInfo(ParseAddressInfoReq req, String uid) {
        return ccParseAddressInfo(req);
    }


    /**
     * 批量查询用户地址信息 （实时计算）
     *
     * @param uid,         客户uid
     * @param addressTypes 地址类型 {@link CustomerParseAddressTypeEnum}
     * @return 返回客户的地址相关信息
     */
    public List<ParseUserAddressInfoResp> listUserAddressInfoOnline(String uid, List<Integer> addressTypes) {
        return ccListUserAddressInfoOnline(uid, addressTypes);
    }

    /**
     * 获取身份证地址所在城市
     *
     * @param uid 用户uid
     */
    public String getIdentAddressCity(String uid) {
        return ccGetIdCardAddressCity(uid);
    }

    /**
     * 新客户中心获取身份证地址所在城市
     *
     * @param uid 用户uid
     */
    private String ccGetIdCardAddressCity(String uid) {
        ResponseData<String> ccResponse = customerParseAddressInfoFeignClient.getIdCardAddressCity(uid);
        return ProxyHelper.analysisCcResp(ccResponse);
    }

    /**
     * 新客户中心查询用户地址信息，返回类型同原始personas
     *
     * @param uid         用户uid
     * @param addressType 地址类型 {@link  CustomerParseAddressTypeEnum}
     * @param online      true:在线解析, false:从数据查，查不到则在线解析并将结构保存到数据库
     * @return 返回客户地址省市区行政区信息
     */
    private ParseUserAddressInfoResp ccQueryUserAddressInfo(String uid, Integer addressType, boolean online) {
        ResponseData<CustomerParseAddressInfoResp> ccResponse = customerParseAddressInfoFeignClient.queryCustomerAddressInfo(uid, addressType, online);
        CustomerParseAddressInfoResp ccResult = ProxyHelper.analysisCcResp(ccResponse);
        if (Objects.isNull(ccResult)) {
            return new ParseUserAddressInfoResp();
        }
        return PersonasRespConvertUtil.convertParseAddressResp(ccResult);
    }

    /**
     * 新客户中心解析用户地址信息，返回类型同原始personas
     *
     * @param req 地址请求的req
     * @return 返回客户的地址相关信息
     */
    public ParseAddressInfoResp ccParseAddressInfo(ParseAddressInfoReq req) {
        CustomerParseAddressInfoReq ccParseAddressInfoReq = PersonasRespConvertUtil.convertParseAddressReq(req);
        ResponseData<CustomerParseAddressInfoResp> ccResponse = customerParseAddressInfoFeignClient.parseAddressInfo(ccParseAddressInfoReq);
        CustomerParseAddressInfoResp ccResult = ProxyHelper.analysisCcResp(ccResponse);
        if (Objects.isNull(ccResult)) return new ParseUserAddressInfoResp();
        return PersonasRespConvertUtil.convertParseAddressResp(ccResult);
    }

    /**
     * 新客户中心批量查询用户地址信息，返回类型同原始personas
     *
     * @param uid,         客户uid
     * @param addressTypes 地址类型 {@link CustomerParseAddressTypeEnum}
     * @return 返回客户的地址相关信息
     */
    private List<ParseUserAddressInfoResp> ccListUserAddressInfoOnline(String uid, List<Integer> addressTypes) {
        ResponseData<List<CustomerParseAddressInfoResp>> ccResponse = customerParseAddressInfoFeignClient.listCustomerAddressInfo(uid, addressTypes, true);
        List<CustomerParseAddressInfoResp> ccResult = ProxyHelper.analysisCcResp(ccResponse);
        if (CollectionUtils.isEmpty(ccResult)) return new ArrayList<>();
        return ccResult.stream()
                .map(PersonasRespConvertUtil::convertParseAddressResp)
                .collect(Collectors.toList());
    }

    /**
     * 将新客户中心的req转换成personas的请求
     *
     * @param customerParseAddressInfoReq 新客户中心的req
     * @return personas的req
     */
    private ParseAddressInfoReq covertParseAddressReq(CustomerParseAddressInfoReq customerParseAddressInfoReq) {
        ParseAddressInfoReq parseAddressInfoReq = new ParseAddressInfoReq();
        parseAddressInfoReq.setParseType(customerParseAddressInfoReq.getParseType());
        parseAddressInfoReq.setParseValue(customerParseAddressInfoReq.getParseValue());
        return parseAddressInfoReq;
    }

    /**
     * personas的返回转换新客户中心的返回
     *
     * @param parseAddressInfoResp
     * @return
     */
    private CustomerParseAddressInfoResp covertCustomerParseAddressResp(ParseAddressInfoResp parseAddressInfoResp) {
        CustomerParseAddressInfoResp customerParseAddressInfoResp = new CustomerParseAddressInfoResp();
        BeanUtils.copyProperties(parseAddressInfoResp, customerParseAddressInfoResp);
        return customerParseAddressInfoResp;
    }

}
