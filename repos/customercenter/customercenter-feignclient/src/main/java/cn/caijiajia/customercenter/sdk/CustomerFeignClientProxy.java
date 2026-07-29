package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CustomerInfoType;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerBatchQueryReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCertificateUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.sdk.config.CustomerFeignClientConfig;
import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoChangeLogResp;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.common.resp.UserOccupationInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import com.google.common.collect.ImmutableSet;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.base.enums.CodeEnum.CUSTOMER_NOT_EXIST;
import static cn.caijiajia.customercenter.sdk.config.ConfigKeyConstant.CUSTOMER;

/**
 * 客户中心feign请求代理
 *
 * @author 付晓飞
 * @date 2024/7/20 下午3:06
 */
@Slf4j
@Component
public class CustomerFeignClientProxy {

    @Autowired
    private CustomerFeignClient customerFeignClient;

    @Autowired
    private CustomerFeignClientConfig customerFeignClientConfig;

    public static final Set<CustomerInfoType> ALL_TYPE = ImmutableSet.of(CustomerInfoType.MAIN_INFO, CustomerInfoType.CONTACT_INFO,
            CustomerInfoType.ADDRESS_INFO, CustomerInfoType.MOBILE_INFO, CustomerInfoType.IMAGE_INFO, CustomerInfoType.CHANNEL_INFO);

    /**
     * 创建客户。
     * 通过调用customerFeignClient的createCustomer接口来实现客户创建。
     * @param customerCreateReq 客户创建请求对象，包含客户的相关信息。需要传入客户号。
     * @return 返回创建客户的结果，客户号。
     */
    public ResponseData<String> createCustomer(CustomerCreateReq customerCreateReq) {
        return customerFeignClient.createCustomer(customerCreateReq);
    }

    /**
     * 更新客户信息。
     * @param req 客户更新请求对象，包含客户的相关信息。
     * @return 返回更新客户的结果，true表示成功，false表示失败。
     */
    public ResponseData<Boolean> updateCommonInfo(CustomerUpdateReq req) {
        return customerFeignClient.updateCommonInfo(req);
    }

    /**
     * 更新客户证件信息。
     *
     * @param req 客户证件更新请求对象，包含客户的相关信息。
     * @return 返回更新客户的结果，true表示成功，false表示失败。
     */
    public ResponseData<Boolean> updateCertificate(CustomerCertificateUpdateReq req) {
        return customerFeignClient.updateCertificate(req);
    }

    /**
     * 添加客户联系人。
     *
     * @param contactCreateReq 客户联系人创建请求对象，包含客户的相关信息。
     * @return 返回添加联系人的结果，联系人ID。
     */
    public ResponseData<Integer> addContact(CustomerContactCreateReq contactCreateReq) {
        return customerFeignClient.addContact(contactCreateReq);
    }

    /**
     * 添加客户手机号。
     *
     * @param req 客户手机号创建请求对象，包含客户的相关信息。
     * @return 返回添加手机号的结果，true表示成功，false表示失败。
     */
    public ResponseData<Boolean> addMobile(CustomerMobileReq req) {
        return customerFeignClient.addMobile(req);
    }

    /**
     * 添加客户地址
     *
     * @param req 客户地址创建请求对象，包含客户的相关信息。
     * @return 返回添加地址的结果，地址ID。
     */
    public ResponseData<Integer> addAddress(CustomerAddressCreateReq req) {
        return customerFeignClient.addAddress(req);
    }

    /**
     * 删除用户信息
     * 代替接口：{@link PersonasFeignClient#delTestUserInfo(String)}
     * @param uid 用户ID
     * @return 删除结果
     */
    public Boolean delTestUserInfo(String uid) {
        ResponseData<String> responseData = customerFeignClient.deleteAllInfoByUid(uid);
        if (responseData.isSuccess() || responseData.getCode() == CUSTOMER_NOT_EXIST.getCode()) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 查询客户信息
     * 替换方法：{@link PersonasFeignClient#queryCustomerInfo(CustomerInfoReq)}
     * 替换接口：/personas/queryCustomer
     *
     * @param customerInfoReq 客户信息查询请求对象，包含客户的相关信息。
     * @return 返回客户信息
     */
    public CustomerInfoRes queryCustomerInfo(CustomerInfoReq customerInfoReq) {
        AtomicReference<ResponseData<List<CustomerInfoDto>>> responseDataAtomicReference = new AtomicReference<>();
        CustomerBatchQueryReq batchQueryReq = buildBatchReq(customerInfoReq.getUid(), customerInfoReq.getMobile(), null , customerInfoReq.getCustomerNo(), false);
        return getCustomerInfoCustomer(customerInfoReq, responseDataAtomicReference, batchQueryReq);
    }

    /**
     * 批量查询客户信息
     * 替换方法：{@link PersonasFeignClient#queryCustomerInfoList(CustomerInfoListReq)}
     * 替换接口：/personas/queryCustomerInfoList
     * 过期的方法：使用 {@link CustomerFeignClientProxy#queryCustomerInfo(CustomerInfoReq)} 代替
     *
     * @param req 客户信息查询请求对象，包含客户的相关信息。
     * @return 返回客户信息
     */
    @Deprecated
    public List<CustomerInfoRes> queryCustomerInfoList(CustomerInfoListReq req) {
        List<String> uids = req.getUids();
        CustomerBatchQueryReq batchQueryReq = CustomerBatchQueryReq.builder()
                .mobiles(req.getMobiles())
                .customerNos(req.getCustomerNos())
                .uids(uids)
                .build();
        List<CustomerInfoDto> data = customerFeignClient.queryInfoBatch(batchQueryReq).getData();
        if (CollectionUtils.isEmpty(data)) {
            return new ArrayList<>();
        }
        List<CustomerMainDto> mainDtos = data.stream()
                .map(CustomerInfoDto::getCustomerMainDto)
                .filter(customerMainDto -> !StringUtils.equals(customerMainDto.getStatus(), CustomerStatusEnum.CLOSED.name()) || req.isQueryAllStatus()).collect(Collectors.toList());
        return mainDtos.stream().map(PersonasRespConvertUtil::convertToCustomerInfoRes).collect(Collectors.toList());
    }

    /**
     * 查询客户实名信息
     * 替换方法：{@link CardUserFeignClient#getUserInfoByUid(String)}
     * 替换接口：/card/users/{uid}
     *
     * @param uid 用户uid
     * @return 返回客户实名信息
     */
    public UserRealInfo getUserRealInfoByUid(String uid) {
        ResponseData<CustomerMainDto> mainInfo = customerFeignClient.queryMainInfo(uid);
        return PersonasRespConvertUtil.convertToUserRealInfo(mainInfo.getData());
    }

    /**
     * 查询客户实名信息
     * 替换方法：{@link CardUserFeignClient#getUserInfoByCertInfo(String, Integer)}
     * 替换接口：/card/users
     *
     * @param certificateNo    证件号
     * @param certificateType  证件类型，枚举参照：{@link CertificateType#getCode()}
     * @return 返回客户实名信息
     */
    public UserRealInfo getUserRealInfoByCertInfo(String certificateNo, Integer certificateType) {
        ResponseData<List<CustomerInfoDto>> mainInfo = customerFeignClient.queryInfoBatch(CustomerBatchQueryReq.builder().certificateNos(Collections.singletonList(certificateNo)).build());
        return customerUserRealInfo(mainInfo);
    }

    /**
     * 客户实名信息处理（personas使用，会下线，禁止外部使用）
     * @param mainInfo      主信息
     * @return  实名信息
     */
    public UserRealInfo customerUserRealInfo(ResponseData<List<CustomerInfoDto>> mainInfo) {
        List<CustomerInfoDto> data = mainInfo.getData();
        CustomerInfoDto customerInfoDto = data.stream()
                .filter(x -> !StringUtils.equals(x.getCustomerMainDto().getStatus(), CustomerStatusEnum.CLOSED.name()))
                .filter(x -> BooleanUtils.isTrue(x.getCustomerMainDto().getRealname()))
                .findFirst().orElse(null);
        return PersonasRespConvertUtil.convertToUserRealInfo(customerInfoDto);
    }

    /**
     * 查询客户进件信息
     * 替换方法：{@link PersonasFeignClient#getUserApplyInfo(UserApplyInfoReq)}
     * 替换接口：/personas/userApply/getUserApplyInfo
     *
     * @param req 用户查询条件
     * @return 返回客户进件信息
     */
    public List<UserApplyInfoResp> getUserApplyInfo(UserApplyInfoReq req) {
        AtomicReference<ResponseData<List<CustomerInfoDto>>> responseDataAtomicReference = new AtomicReference<>();
        CustomerBatchQueryReq batchQueryReq = buildBatchReq(req.getUid(), req.getMobile(), req.getIdCard(), null, true);
        // 查询客户信息类型参数处理
        if (CollectionUtils.isNotEmpty(req.getCustomerInfoTypeSet())) {
            Set<String> typeSet = req.getCustomerInfoTypeSet();
            Set<CustomerInfoType> infoTypes = typeSet.stream().map(type -> {
                try {
                    return CustomerInfoType.valueOf(type);
                } catch (Exception e) {
                    log.warn("查询客户信息类型错误，使用默认类型，异常类型：{}", type);
                    return CustomerInfoType.MAIN_INFO;
                }
            }).collect(Collectors.toSet());
            infoTypes.add(CustomerInfoType.MAIN_INFO);
            batchQueryReq.setCustomerInfoTypeSet(infoTypes);
        }
        if (BooleanUtils.isFalse(req.getNeedIdcardInfo()) && CollectionUtils.isNotEmpty(batchQueryReq.getCustomerInfoTypeSet())) {
            batchQueryReq.getCustomerInfoTypeSet().remove(CustomerInfoType.IMAGE_INFO);
        }
        return getUserApplyInfoRespsCustomer(responseDataAtomicReference, batchQueryReq);
    }

    /**
     * 查询客户职业信息
     * 替换方法：{@link PersonasFeignClient#getUserOccupationInfo(String)}
     * 替换接口：/personas/getUserOccupationInfo
     *
     * @param uid 用户uid
     * @return 返回客户职业信息
     */
    public UserOccupationInfoResp getUserOccupationInfo(String uid) {
        ResponseData<CustomerMainDto> customerInfo = customerFeignClient.queryMainInfo(uid);
        if (customerInfo == null || customerInfo.getData() == null) {
            return null;
        }
        if (StringUtils.isBlank(customerInfo.getData().getProfessionCode())) {
            return null;
        }
        UserOccupationInfoResp.UserOccupationInfoRespBuilder builder = UserOccupationInfoResp.builder().uid(uid)
                .occupationDesc(customerInfo.getData().getProfessionCode());
        Map<String, String> occupationInfo = customerFeignClientConfig.getOccupationInfo();
        if (occupationInfo == null || occupationInfo.isEmpty()) {
            LogUtil.warn("客户中心-职业信息对应配置未关联", CUSTOMER, uid);
        } else {
            occupationInfo.forEach((k, v) -> {
                if (v.equals(customerInfo.getData().getProfessionCode())) {
                    builder.occupationCode(k);
                }
            });
        }
        UserOccupationInfoResp occupationInfoResp = builder.build();
        if (CollectionUtils.size(occupationInfo) > 0 && StringUtils.isBlank(occupationInfoResp.getOccupationCode())) {
            LogUtil.warn("客户中心-职业信息对应关系未找到", CUSTOMER, occupationInfoResp.getOccupationDesc());
        }
        return occupationInfoResp;
    }

    /**
     * 查询客户变更日志
     * 替换方法：{@link PersonasFeignClient#getUserApplyInfoChangeLog(String)}
     * 替换接口：/userApply/listUserApplyInfo/changeLog/{uid}
     *
     * @param uid 用户uid
     * @return 返回客户变更日志
     */
    public UserApplyInfoChangeLogResp getUserApplyInfoChangeLog(String uid) {
        ResponseData<UserApplyInfoChangeLogResp> data = customerFeignClient.queryChangeLogByUid(uid);
        return data.getData();
    }


    /**
     * 客户中心获取进件信息（personas使用，会下线，禁止外部使用）
     * @param responseDataAtomicReference   数据
     * @param batchQueryReq     查询req
     * @return  客户进件信息
     */
    public List<UserApplyInfoResp> getUserApplyInfoRespsCustomer(AtomicReference<ResponseData<List<CustomerInfoDto>>> responseDataAtomicReference, CustomerBatchQueryReq batchQueryReq) {
        List<CustomerInfoDto> result;
        ResponseData<List<CustomerInfoDto>> responseData = responseDataAtomicReference.get();
        if (responseData == null) {
            result = customerFeignClient.queryInfoBatch(batchQueryReq).getData();
        } else {
            result = responseData.getData();
        }
        if (CollectionUtils.isEmpty(result)) {
            return Collections.emptyList();
        }
        return result.stream().map(PersonasRespConvertUtil::convertToApplyInfoResp).collect(Collectors.toList());
    }

    /**
     * 客户中心查询实名信息（personas使用，会下线，禁止外部使用）
     * @param customerInfoReq
     * @param responseDataAtomicReference
     * @param batchQueryReq
     * @return
     */
    public CustomerInfoRes getCustomerInfoCustomer(CustomerInfoReq customerInfoReq, AtomicReference<ResponseData<List<CustomerInfoDto>>> responseDataAtomicReference, CustomerBatchQueryReq batchQueryReq) {
        CustomerMainDto mainInfo;
        ResponseData<List<CustomerInfoDto>> responseData = responseDataAtomicReference.get();
        List<CustomerInfoDto> data;
        if (responseData != null) {
            data = responseData.getData();
        } else {
            data = customerFeignClient.queryInfoBatch(batchQueryReq).getData();
        }
        if (CollectionUtils.isEmpty(data)) {
            return null;
        }
        mainInfo = data.stream().filter(x -> !StringUtils.equals(x.getCustomerMainDto().getStatus(), CustomerStatusEnum.CLOSED.name())
                || customerInfoReq.isQueryAllStatus()).findFirst().orElse(new CustomerInfoDto()).getCustomerMainDto();
        // 注销用户不返回
        if (mainInfo == null) {
            return null;
        }
        return PersonasRespConvertUtil.convertToCustomerInfoRes(mainInfo);
    }

    /**
     * 获取客户uid
     *
     * @param batchQueryReq 客户查询条件
     * @return 客户uid
     */
    private String getUid(CustomerBatchQueryReq batchQueryReq,
                          AtomicReference<ResponseData<List<CustomerInfoDto>>> responseDataAtomicReference) {
        if (CollectionUtils.isNotEmpty(batchQueryReq.getUids())) {
            return batchQueryReq.getUids().get(0);
        }
        ResponseData<List<CustomerInfoDto>> responseData = customerFeignClient.queryInfoBatch(batchQueryReq);
        if (responseData == null || responseData.getData() == null || CollectionUtils.isEmpty(responseData.getData())) {
            return null;
        }
        responseDataAtomicReference.set(responseData);
        String uid = responseData.getData().stream().filter(x -> !StringUtils.equals(x.getCustomerMainDto().getStatus(), CustomerStatusEnum.CLOSED.name()))
                .findFirst().orElse(new CustomerInfoDto()).getUid();
        if (StringUtils.isBlank(uid)) {
            uid = responseData.getData().stream().findFirst().orElse(new CustomerInfoDto()).getUid();
        }
        return uid;
    }

    /**
     * 构建批量查询条件
     * @return CustomerBatchQueryReq
     */
    private static CustomerBatchQueryReq buildBatchReq(String uid, String mobile, String idCard, String customerNo, boolean queryAll) {
        CustomerBatchQueryReq.CustomerBatchQueryReqBuilder reqBuilder = CustomerBatchQueryReq.builder();
        if (StringUtils.isNotBlank(uid)) {
            reqBuilder.uids(Collections.singletonList(uid));
        }
        if (StringUtils.isNotBlank(mobile)) {
            reqBuilder.mobiles(Collections.singletonList(mobile));
        }
        if (StringUtils.isNotBlank(idCard)) {
            reqBuilder.certificateNos(Collections.singletonList(idCard));
        }
        if (StringUtils.isNotBlank(customerNo)) {
            reqBuilder.customerNos(Collections.singletonList(customerNo));
        }
        if (queryAll) {
            reqBuilder.customerInfoTypeSet(new HashSet<>(ALL_TYPE));
        }
        return reqBuilder.build();
    }

}