package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.customercenter.base.resp.CheckAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerOpenApiFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerParseAddressInfoFeignClient;
import cn.caijiajia.personas.common.req.MailRuleCheckReq;
import cn.caijiajia.personas.common.resp.UserAddressInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 客户OpenApi请求代理
 *
 * @author chenjingxuan
 * @date 2024/10/22 15:47
 */
@Component
@Slf4j
public class CustomerOpenApiFeignClientProxy {

    @Autowired
    private CustomerParseAddressInfoFeignClient customerParseAddressInfoFeignClient;

    @Autowired
    private CustomerFeignClient customerFeignClient;

    @Autowired
    private CustomerOpenApiFeignClient customerOpenApiFeignClient;

    /**
     * 根据身份证计算年龄
     *
     * @param uid 客户uid
     * @return 客户信息不存在 返回D#999
     */
    public String getAgeByPsptNo (String uid) {
        return ccGetAgeByPsptNo(uid);
    }

    /**
     * 获取用户身份证有效天数
     *
     * @param uid 客户uid
     * @return 返回具体有效天数
     */
    public int getIdNoValidityDay (String uid){
        return ccGetIdNoValidityDay(uid);
    }

    /**
     * 查找审核手机号重复数量
     *
     * @param uid        客户uid
     * @return 还呗和京东审核手机号重复数量
     */
    public Map<String, Object> getSameAuditMobileCount(String uid) {
        return ccGetSameAuditMobileCount(uid);
    }

    /**
     * 校验LBS定位是否在国外
     *
     * @param uid        客户uid
     * @return 字符串值为true: 在国外 false: 在国内
     */
    public String checkLbsIsAbroad (String uid) {
        return ccCheckLbsIsAbroad(uid);
    }

    /**
     * 校验地址是否同时含有乡镇村庄中的两个字及以上
     *
     * @param uid 客户uid
     * @return 身份证地址和LBS地址中的乡镇村庄的校验结果
     */
    public UserAddressInfoResp getUserAddressInfo(String uid) {
        return ccCheckAddressInfoVillage(uid);
    }

    /**
     * 校验公司名称敏感字段
     *
     * @param uid 客户uid
     * @return 1：存在 0：不存在，作为准入输入项使用
     */
    public Integer companyIsExistSensitiveWord (String uid) {
        return ccCheckCompanyName(uid);
    }

    /**
     * 根据当前uid使用的身份证查询未注销的uid个数
     *
     * @param uid 客户uid
     * @return 未注销uid个数
     */
    public Integer activeUserCountByIdCardNumber(String uid) {
        return ccActiveUserCountByIdCardNumber(uid);
    }

    /**
     * 根据身份证号查询uid状态
     *
     * @param idCardNumber 身份证号
     * @return key:uid value:客户状态
     * 状态解释：
     *  NO_PASSWORD      ： 正常状态
     *  空字符 “”         ： 正常状态
     *  CLOSED          ： 已注销
     *  CHANGE_MOBILE   ： 被修改手机号
     */
    public Map<String, String> queryUserStatusByIdCardNumber(String idCardNumber, String uid){
        return ccGetUserStatus(idCardNumber);
    }


    /**
     * 校验邮箱格式是否正确
     *
     * @param req 请求参数，包括邮箱和情景
     */
    public void mailRuleCheck(MailRuleCheckReq req, String uid) {
        ccCheckMailBox(req);
    }

    /**
     * 查询职业信息枚举列表
     *
     * @return 职业信息枚举
     */
    public Map<String,String> getOccupationInfoList(String uid) {
        return ccGetOccupationInfoList();
    }

    /**
     * 名字是否命中黑名单
     *
     * @param name 需要检查的名字
     * @return boolean 返回true表示名字合法，不在黑名单中；返回false表示名字不合法，存在于黑名单中。
     */
    public Boolean isValidName(String name, String uid) {
        return ccIsValidName(name);
    }

    /**
     * 新客户中心根据当前uid使用的身份证查询未注销的uid个数
     *
     * @param uid 客户uid
     * @return 未注销uid个数
     */
    private Integer ccActiveUserCountByIdCardNumber(String uid) {
        ResponseData<Integer> ccResponse = customerOpenApiFeignClient.getActiveCountByIdCardNumber(uid,null);
        return ProxyHelper.analysisCcResp(ccResponse);
    }

    /**
     * 新客户中心名字是否命中黑名单
     *
     * @param name 需要检查的名字
     * @return boolean 返回true表示名字合法，不在黑名单中；返回false表示名字不合法，存在于黑名单中。
     */
    private Boolean ccIsValidName(String name) {
        ResponseData<Boolean> ccResponse = customerOpenApiFeignClient.isValidName(name);
        return ProxyHelper.analysisCcResp(ccResponse);
    }

    /**
     * 新客户中心校验邮箱格式是否正确
     *
     * @param req 请求参数，包括邮箱和情景
     */
    private Boolean ccCheckMailBox(MailRuleCheckReq req) {
        ResponseData<Boolean> ccResponse = customerOpenApiFeignClient.checkMailBox(req.getMail(), req.getScene());
        return ProxyHelper.analysisCcResp(ccResponse);
    }

    /**
     * 新客户中心查询职业信息枚举列表
     *
     * @return 职业信息枚举
     */
    public Map<String,String> ccGetOccupationInfoList() {
        ResponseData<Map<String,String>> ccResponse = customerOpenApiFeignClient.getOccupationInfoList();
        return ProxyHelper.analysisCcResp(ccResponse);
    }
    /**
     * 从新客户中心根据身份证计算年龄
     *
     * @param uid 客户uid
     * @return 客户信息不存在 返回D#999
     */
    private String ccGetAgeByPsptNo(String uid) {
        ResponseData<String> ccResponse = customerOpenApiFeignClient.getAgeByCertificateNo(uid,null);
        return ProxyHelper.analysisCcResp(ccResponse);
    }

    /**
     * 从新客户中心根据身份证计算年龄
     *
     * @param uid 客户uid
     * @return 返回具体有效天数
     */
    private int ccGetIdNoValidityDay(String uid) {
        ResponseData<Integer> ccResponse = customerOpenApiFeignClient.getIdNoValidityDay(uid,null);
        return ProxyHelper.analysisCcResp(ccResponse);
    }

    /**
     * 新客户中心查找审核手机号重复数量
     *
     * @param uid        客户uid
     * @return 还呗和京东审核手机号重复数量
     */
    private Map<String, Object> ccGetSameAuditMobileCount(String uid) {
        ResponseData<Map<String, Integer>> ccResponse = customerOpenApiFeignClient.getSameAuditMobileCount(uid,null);
        Map<String,Integer> resultMap = ProxyHelper.analysisCcResp(ccResponse);
        if(CollectionUtils.isEmpty(resultMap)) return new HashMap<>();
        return resultMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,Map.Entry::getValue));
    }

    /**
     * 新客户中心校验LBS定位是否在国外
     *
     * @param uid        客户uid
     * @return 字符串值为true: 在国外 false: 在国内
     */
    private String ccCheckLbsIsAbroad(String uid) {
        ResponseData<String> ccResponse = customerOpenApiFeignClient.checkLbsIsAbroad(uid,null);
        return ProxyHelper.analysisCcResp(ccResponse);
    }

    /**
     * 新客户中心校验地址是否同时含有乡镇村庄中的两个字及以上
     *
     * @param uid 客户uid
     * @return 身份证地址和LBS地址中的乡镇村庄的校验结果
     */
    private UserAddressInfoResp ccCheckAddressInfoVillage(String uid) {
        ResponseData<CheckAddressInfoResp> ccResponse = customerOpenApiFeignClient.checkAddressInfoVillage(uid,null);
        CheckAddressInfoResp checkAddressInfoResp = ProxyHelper.analysisCcResp(ccResponse);
        if(Objects.isNull(checkAddressInfoResp)) return new UserAddressInfoResp();
        return PersonasRespConvertUtil.convertCheckAddressInfoResp(checkAddressInfoResp);
    }

    /**
     * 校验公司名称敏感字段
     *
     * @param uid 客户uid
     * @return 1：存在 0：不存在，作为准入输入项使用
     */
    private Integer ccCheckCompanyName(String uid) {
        ResponseData<Integer> ccResponse = customerOpenApiFeignClient.checkCompanyName(uid,null);
        return ProxyHelper.analysisCcResp(ccResponse);
    }

    /**
     * 新客户中心根据身份证号查询uid状态
     *
     * @param idCardNumber 身份证号
     * @return key:uid value:客户状态
     * 状态解释：
     *  NO_PASSWORD      ： 正常状态
     *  空字符 “”         ： 正常状态
     *  CLOSED          ： 已注销
     *  CHANGE_MOBILE   ： 被修改手机号
     */
    private Map<String, String> ccGetUserStatus(String idCardNumber) {
        ResponseData<Map<String, String>> ccResponse = customerOpenApiFeignClient.getUserStatus(idCardNumber);
        return ProxyHelper.analysisCcResp(ccResponse);
    }

    /**
     * 新客户中心查询用户实名信息
     *
     * @param uid 用户uid
     * @return 实名信息
     */
    private UserRealInfo ccGetUserInfoByUid(String uid) {
        ResponseData<CustomerMainDto> ccResponse = customerOpenApiFeignClient.getUserInfoByUid(uid,null);
        CustomerMainDto customerMainDto = ProxyHelper.analysisCcResp(ccResponse);
        if(Objects.isNull(customerMainDto)) return new UserRealInfo();
        return PersonasRespConvertUtil.convertUserRealInfo(customerMainDto);
    }

    /**
     * 新客户中心查询用户实名信息
     *
     * @param certificateNo 证件号
     * @param certificateType 证件类型
     * @return 实名信息
     */
    private UserRealInfo ccGetUserInfoByCertInfo(String certificateNo, Integer certificateType) {
        ResponseData<CustomerMainDto> ccResponse = customerOpenApiFeignClient.getUserInfoByCertInfo(certificateNo, certificateType);
        CustomerMainDto customerMainDto = ProxyHelper.analysisCcResp(ccResponse);
        if(Objects.isNull(customerMainDto)) return new UserRealInfo();
        return PersonasRespConvertUtil.convertUserRealInfo(customerMainDto);
    }

}
