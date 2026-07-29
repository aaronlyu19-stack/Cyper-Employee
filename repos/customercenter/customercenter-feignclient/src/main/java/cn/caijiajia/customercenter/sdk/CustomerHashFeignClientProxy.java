package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerParseAddressInfoFeignClient;
import cn.caijiajia.personas.common.resp.UserHashResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 客户哈希请求代理
 *
 * @author chenjingxuan
 * @date 2024/10/16 15:47
 */
@Component
@Slf4j
public class CustomerHashFeignClientProxy {

    @Autowired
    private CustomerParseAddressInfoFeignClient customerParseAddressInfoFeignClient;

    @Autowired
    private CustomerFeignClient customerFeignClient;

    /**
     * 根据hash类型 + md5查询匹配的所有数据返回
     *
     * @param md5  上游加密后的md5
     * @param type hash的类型 {@link HashTypeEnum}
     * @return 返回查询到的所有结果返回
     */
    public List<UserHashResp> getUserHashByMd5(String md5, String type, String uid) {
        return customerHashPersonas(md5, type);
    }

    /**
     * Card系统中的撞库查询SDK
     *
     * @param md5  上游加密后的md5
     * @param type hash的类型 {@link HashTypeEnum}
     * @return 用户撞库信息
     */
    public UserCertificateHashResp getUserCertificateHashByMd5(String md5, String type, String uid) {
        return customerHashCard(md5, type);
    }

    /**
     * 客户中心系统撞库查询，返回类型同personas
     *
     * @param md5  上游加密后的md5
     * @param type hash的类型 {@link HashTypeEnum}
     * @return 返回查询到的所有结果返回
     */
    private List<UserHashResp> customerHashPersonas(String md5, String type) {
        ResponseData<List<CustomerHashDto>> ccResponse = customerFeignClient.getUserHashByMd5(md5, type);
        List<CustomerHashDto> ccResult = ProxyHelper.analysisCcResp(ccResponse);
        if(CollectionUtils.isEmpty(ccResult)){
            return new ArrayList<>();
        }
        return ccResult.stream()
                .map(PersonasRespConvertUtil::convertUserHash)
                .collect(Collectors.toList());
    }

    /**
     * 客户中心系统撞库查询，返回类型同card
     *
     * @param md5  上游加密后的md5
     * @param type hash的类型 {@link HashTypeEnum}
     * @return 返回查询到的所有结果返回
     */
    public UserCertificateHashResp customerHashCard(String md5, String type) {
        if(type.equals("mobileCertificateNo")){
            type = "mobile_certificateNo";
        }
        ResponseData<List<CustomerHashDto>> ccResponse = customerFeignClient.getUserHashByMd5(md5, type);
        List<CustomerHashDto> ccResult = ProxyHelper.analysisCcResp(ccResponse);
        if(CollectionUtils.isEmpty(ccResult)){
            return UserCertificateHashResp.builder().build();
        }
        CustomerHashDto ccOneResult = ccResult.get(0);
        return PersonasRespConvertUtil.convertUserCertificateHash(ccOneResult);
    }



}
