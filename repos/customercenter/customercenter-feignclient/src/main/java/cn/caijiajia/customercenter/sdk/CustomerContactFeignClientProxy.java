package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionLatestReq;
import cn.caijiajia.customercenter.base.resp.CustomerCollectionDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerContactDto;
import cn.caijiajia.customercenter.feignclient.CustomerContactCollectionFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerContactFeignClient;
import cn.caijiajia.personas.common.req.QueryLatestForm;
import cn.caijiajia.personas.common.resp.ConstactResponse;
import cn.caijiajia.personas.common.resp.UserContactInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 客户号码服务双写接口
 *
 * @author 黄士民
 * @date 2024/7/25 16:00
 */
@Component
@Slf4j
public class CustomerContactFeignClientProxy {

    @Autowired
    private CustomerContactCollectionFeignClient customerContactCollectionFeignClient;

    @Autowired
    private CustomerContactFeignClient customerContactFeignClient;


    /**
     * 获取最新的第一到第四联系人信息
     *
     * @param uid 用户uid
     * @return UserContactInfoResp
     */
    public UserContactInfoResp getLastContactInfo(String uid) {
        return getLastContactInfoFromCC(uid);
    }

    /**
     * 从customercenter获取最新有效的联系人信息
     *
     * @param uid 用户uid
     * @return 联系人信息
     */
    private UserContactInfoResp getLastContactInfoFromCC(String uid) {
        // 查询所有渠道有效的联系人数据
        ResponseData<List<CustomerContactDto>> contactResponse = customerContactFeignClient.queryContactInfo(uid, null, false);
        List<CustomerContactDto> customerContactDtoList = ProxyHelper.analysisCcResp(contactResponse);
        return PersonasRespConvertUtil.handleContactListAndConvert(customerContactDtoList);
    }

    /**
     * 批量保存号码服务数据
     *
     * @param contactCollectionForms
     */
    public ResponseData<Boolean> saveContactCollectionBatch(List<ContactCollectionSaveReq> contactCollectionForms) {
        return customerContactCollectionFeignClient.saveContactBatch(contactCollectionForms);

    }

    /**
     * 保存号码服务接口
     *
     * @param contactCollectionSaveReq
     */
    public ResponseData<Boolean> saveContactCollection(ContactCollectionSaveReq contactCollectionSaveReq) {
        return customerContactCollectionFeignClient.saveContact(contactCollectionSaveReq);

    }

    /**
     * 查找客户手机号
     *
     * @param queryLatestForm 查询参数
     * @return 客户手机号信息
     */
    public Map<String, List<ConstactResponse>> queryLatest(@RequestBody QueryLatestForm queryLatestForm) {
        return ccQueryLatestContact(queryLatestForm);
    }

    /**
     * 新客户中心查找客户手机号，返回类型同personas
     *
     * @param queryLatestForm 查询参数
     * @return 客户手机号信息
     */
    private Map<String, List<ConstactResponse>> ccQueryLatestContact(QueryLatestForm queryLatestForm) {

        CustomerCollectionLatestReq ccQueryLatestReq = PersonasRespConvertUtil.convertQueryLatestForm(queryLatestForm);

        ResponseData<Map<String, List<CustomerCollectionDto>>> ccResponse = customerContactCollectionFeignClient.queryLatest(ccQueryLatestReq);
        Map<String, List<CustomerCollectionDto>> ccResult = ProxyHelper.analysisCcResp(ccResponse);
        if (CollectionUtils.isEmpty(ccResult)) {
            return new HashMap<>();
        }
        return ccResult.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(PersonasRespConvertUtil::convertQueryLatestResp)
                                .collect(Collectors.toList())
                ));
    }

}
