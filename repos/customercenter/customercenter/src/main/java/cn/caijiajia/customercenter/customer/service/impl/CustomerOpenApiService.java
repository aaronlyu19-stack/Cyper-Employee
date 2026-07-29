package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.enums.CustomerInfoType;
import cn.caijiajia.customercenter.base.req.customer.CustomerBatchQueryReq;
import cn.caijiajia.customercenter.base.resp.CheckAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.CheckIdCardValidDateResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerAddressDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.base.util.IdCardUtil;
import cn.caijiajia.customercenter.base.util.MD5Util;
import cn.caijiajia.customercenter.customer.bo.IdCardCheckBo;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.configuration.MailRulesConfig;
import cn.caijiajia.customercenter.customer.feignclient.HiveDataFeignClient;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.service.ICustomerContactService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.ICustomerOpenApiService;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.customercenter.customer.util.CustomerConvertUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;


/**
 * 客户信息OPENAPI接口实现
 *
 * @author 付晓飞
 * @date 2024/11/13 15:54
 */
@Slf4j
@Service
public class CustomerOpenApiService implements ICustomerOpenApiService {

    private static final String DEFAULT_RESPONSE = "D#999";
    @Resource
    private ICustomerMainService customerMainService;
    @Resource
    private HiveDataFeignClient hivedataFeignClient;
    @Resource
    private CustomerConfigs configs;
    @Autowired
    private UserFeignClient userFeignClient;

    @Resource
    private ICustomerContactService customerContactService;

    @Resource
    private ICustomerService customerService;

    public static final Set<CustomerInfoType> ALL_TYPE = ImmutableSet.of(CustomerInfoType.MAIN_INFO, CustomerInfoType.CONTACT_INFO,
            CustomerInfoType.ADDRESS_INFO, CustomerInfoType.MOBILE_INFO, CustomerInfoType.IMAGE_INFO, CustomerInfoType.CHANNEL_INFO);
    /**
     * 判断是否为内部员工
     * 通过调用hivedata的接口，判断是否是内部员工
     * true：是
     * false：否
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 客户信息不存在 默认返回N，Y代表是内部员工
     */
    @Override
    public String isInternalStaff(String uid, String customerNo) {

        CustomerMainInfo customer = customerMainService.findCustomer(uid, customerNo);

        return Optional.ofNullable(customer).map(customerMainInfo -> {
            String certificateNo = customer.getCertificateNo();
            String idNoMd5 = MD5Util.md5Encode(certificateNo, null);
            // 根据身份证md5，查询客户是否为内部员工
            boolean internalStaff = hivedataFeignClient.isInternalStaff(idNoMd5);
            return internalStaff ? "Y" : "N";
        }).orElse("N");
    }

    /**
     * 根据身份证计算年龄
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 客户信息不存在 返回D#999
     */
    @Override
    public String getAgeByCertificateNo(String uid, String customerNo) {

        CustomerMainInfo customer = customerMainService.findCustomerByUid(uid);
        if(Objects.isNull(customer)){
            return DEFAULT_RESPONSE;
        }
        return Optional.of(customer).map(this::calculateAge)
                .orElse(DEFAULT_RESPONSE);
    }

    /**
     * 开始计算年龄
     *
     * @param customerMainInfo 客户信息
     * @return 解析身份证异常返回D#999, 正常返回计算后的数值
     */
    private String calculateAge(CustomerMainInfo customerMainInfo) {
        // 身份证类型不是身份证，返回默认值
        if (!StringUtils.equals(customerMainInfo.getCertificateType(), CertificateType.ID_CARD.getDesc())) {
            return DEFAULT_RESPONSE;
        }
        return Optional.ofNullable(customerMainInfo.getCertificateNo())
                .map(idNo -> {
                    // 防止解析抛错，这里捕获异常，返回一个默认值
                    try {
                        return IdCardUtil.getAgeByIdCardNo(idNo).toString();
                    } catch (Exception v) {
                        log.warn("解析身份证年龄异常", v);
                        return DEFAULT_RESPONSE;
                    }
                }).orElse(DEFAULT_RESPONSE);
    }

    /**
     * 获取客户身份证有效天数
     * 计算异常，返回-1
     * 客户信息不存在 或者 身份证有效期不存在 返回 0
     * 长期的身份证 返回999999
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 返回计算后的数据
     */
    @Override
    public int getIdNoValidityDay(String uid, String customerNo) {
        //获取客户主要信息
        CustomerMainInfo customer = customerMainService.findCustomerByUid(uid);
        if(Objects.isNull(customer)){
            return 0;
        }
        //获取客户身份证有效天数
        return Optional.of(customer).map(this::calculateIdNoValidityDay).orElse(0);
    }

    /**
     * 计算身份证有效天数， 拿用户身份证到期日-用户申请日期 = 剩余的有效天数
     *
     * @param customerMainInfo 客户主信息
     * @return 返回计算后的数据
     */
    private int calculateIdNoValidityDay(CustomerMainInfo customerMainInfo) {
        return Optional.ofNullable(customerMainInfo.getCertificateValidTo()).map(certificateValidTo -> {
            LocalDateTime applyTime = DateUtil.dateToLocalDateTime(customerMainInfo.getUpdatedAt());
            try {
                if ("长期".equals(certificateValidTo)) {
                    return 999999;
                }
                // 拿当前时间与身份证有效期的差值
                LocalDateTime certificateValidToTime = DateUtil.stringToLocalDateTime(certificateValidTo, DateStyle.YYYY_MM_DD1);
                return DateUtil.calculateDiffDays(applyTime, certificateValidToTime);
            } catch (Exception e) {
                log.warn("计算相差天数异常", e);
                return -1;
            }
        }).orElse(0);
    }

    /**
     * 判断姓名是否包含敏感词
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 1：存在 0：不存在 D#999: 未知
     */
    @Override
    public String userNameIsExistSensitiveWord(String uid, String customerNo) {
        CustomerMainInfo customer = customerMainService.findCustomer(uid, customerNo);
        return Optional.ofNullable(customer)
                .map(this::nameIsExistSensitiveWord)
                .orElse(DEFAULT_RESPONSE);

    }

    /**
     * 校验身份证有效期
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 验证结果及相关原因
     */
    @Override
    public CheckIdCardValidDateResp checkIdCardInvalidDate(String uid, String customerNo) {

        //1.获取客户信息
        CustomerMainInfo customerMainInfo = customerMainService.findCustomer(uid, customerNo);

        //2.验证身份证有效期
        CheckIdCardValidDateResp resp = CheckIdCardValidDateResp.builder()
                .invalid(false)
                .build();
        if (Objects.isNull(customerMainInfo)) {
            //如果客户信息不存在，设置错误描述和代码
            resp.setReason(CodeEnum.CUSTOMER_NOT_EXIST.getDesc());
            resp.setReasonCode(CodeEnum.CUSTOMER_NOT_EXIST.getCode());
        } else {
            //如果客户信息存在，检查身份证有效期是否过期
            IdCardCheckBo idCardCheckBo = checkIdCardValidDateOverdue(uid,customerMainInfo.getCertificateValidFrom(),customerMainInfo.getCertificateValidTo());
            //设置验证结果、原因、原因代码
            resp.setInvalid(idCardCheckBo.isInvalid());
            resp.setReason(idCardCheckBo.getReason());
            resp.setReasonCode(idCardCheckBo.getReasonCode());
        }
        return resp;
    }

    /**
     * 查找审核手机号重复数量
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 还呗和京东审核手机号重复数量
     */
    @Override
    public Map<String, Integer> getSameAuditMobileCount(String uid, String customerNo) {
        // 创建一个HashMap来存储结果
        Map<String, Integer> map = Maps.newHashMap();

        //查询客户审核手机号
        CustomerMainInfo customerMainInfo = customerMainService.findCustomer(uid, customerNo);
        if (Objects.isNull(customerMainInfo)) {
            return map;
        }
        String latestMobile = customerMainInfo.getLatestMobile();

        // 初始化变量hbCount和jxdCount，用于统计不同类型的客户数量
        int hbCount = 0;
        int jxdCount = 0;

        List<CustomerMainInfo> customerMainInfoList = customerMainService.findCustomerByMobile(latestMobile);
        if (!CollectionUtils.isEmpty(customerMainInfoList)) {
            for (CustomerMainInfo customer :customerMainInfoList) {
                if(StringUtils.isBlank(customer.getUid())) break;
                if (hbFlag(customer.getUid())){
                    hbCount = hbCount + 1;
                } else {
                    jxdCount = jxdCount + 1;
                }
            }
        }
        // 根据uid前缀判断客户类型，并在map中存入统计结果
        if (hbFlag(uid)) {
            map.put("sameAuditMobileCount", hbCount);
        } else {
            map.put("sameAuditMobileCount", jxdCount);
        }

        return map;
    }

    /**
     * 校验LBS定位是否在国外
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 字符串值为true: 在国外 false: 在国内
     */
    @Override
    public String checkLbsIsAbroad(String uid, String customerNo) {
        String result = DEFAULT_RESPONSE;

        //查找LBS地址，并获得省份、经纬度信息
        CustomerAddressDto customerAddress = customerContactService.findLastLBSAddress(uid);
        if(Objects.isNull(customerAddress)){
            return result;
        }

        String longitude = customerAddress.getLongitude();
        String latitude = customerAddress.getLatitude();
        String province = customerAddress.getProvince();

        if (!StringUtils.isBlank(province)) {
            province = province.toLowerCase();
            result = "true";
            //省份如在配置列表中则在国内
            for (String configProvince : configs.getLbsProvinceList()) {
                if (province.contains(configProvince)) {
                    result = "false";
                    break;
                }
            }
        } else {
            //省份缺失时使用经纬度判断
            if (StringUtils.isBlank(longitude) || StringUtils.isBlank(latitude)) {
                return result;
            }
            if(Double.valueOf(latitude).compareTo(18.17d) > 0
                    && Double.valueOf(latitude).compareTo(53.55d) < 0
                    && Double.valueOf(longitude).compareTo(90d) > 0
                    && Double.valueOf(longitude).compareTo(135d) < 0) {
                result = "false";
            } else {
                result = "true";
            }
        }

        return result;
    }

    /**
     * 校验身份证地址地址是否同时含有乡镇村庄中的两个字及以上
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 身份证地址中的乡镇村庄的校验结果
     */
    @Override
    public CheckAddressInfoResp checkAddressInfoVillage(String uid, String customerNo) {
        //获取身份证地址
        CustomerMainInfo customer = customerMainService.findCustomerByUid(uid);
        CheckAddressInfoResp resp = CheckAddressInfoResp.builder().build();
        if(Objects.isNull(customer)){
            return resp;
        }
        String idCardAddress = customer.getIdentificationAddress();

        //分别校验身份证地址中的乡镇村庄包含情况
        resp.setIdCardIsVillage(IdCardUtil.addressIsVillage(idCardAddress));

        return resp;

    }

    /**
     * 校验公司名称敏感字段
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 1：存在 0：不存在，作为准入输入项使用
     */
    @Override
    public Integer checkCompanyName(String uid, String customerNo) {
        //获取公司名称
        CustomerMainInfo customer = customerMainService.findCustomerByUid(uid);
        if(Objects.isNull(customer)||StringUtils.isBlank(customer.getWorkCompanyName())){
            return 0;
        }
        String companyName = customer.getWorkCompanyName();

        //判断是否包含敏感词
        List<String> sensitiveWordList = configs.getCompanySensitiveWordList();
        return sensitiveWordList.stream()
                .anyMatch(companyName::contains)
                ? 1
                : 0;

    }

    /**
     * 根据当前uid使用的身份证查询未注销的uid个数
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 未注销uid个数
     */
    @Override
    public Integer getActiveCount(String uid, String customerNo) {
        //获取uid证件号码
        CustomerMainInfo customerMainInfo = customerMainService.findCustomer(uid, customerNo);
        if( Objects.isNull(customerMainInfo) || StringUtils.isBlank(customerMainInfo.getCertificateNo())){
            return 0;
        }
        String idCardNumber = customerMainInfo.getCertificateNo();

        // 根据身份证号码查询实名信息。
        List<CustomerMainInfo> customerMainInfoList = customerMainService.findCustomerNotClose(CertificateType.ID_CARD,idCardNumber);

        if (CollectionUtils.isEmpty(customerMainInfoList)) {
            return 0;
        }

        return customerMainInfoList.size();
    }

    /**
     * 根据身份证号查询uid状态
     *
     * @param idCardNumber 身份证号
     * @return key:uid value:客户状态
     * 状态解释：
     * NO_PASSWORD      ： 正常状态
     * 空字符 “”         ： 正常状态
     * CLOSED          ： 已注销
     * CHANGE_MOBILE   ： 被修改手机号
     */
    @Override
    public Map<String, String> getUserStatus(String idCardNumber) {
        //查找客户信息by身份证号
        List<CustomerMainInfo> customerMainInfoList = customerMainService.findCustomerListByIdCardNumber(CertificateType.ID_CARD, idCardNumber);
        if(Objects.isNull(customerMainInfoList) || CollectionUtils.isEmpty(customerMainInfoList)){
            return new HashMap<>();
        }

        HashMap<String, String> resultMap = new HashMap<>();
        for(CustomerMainInfo customerMainInfo : customerMainInfoList){
            try {
                UserVo userInfo = userFeignClient.getUserInfo(customerMainInfo.getUid());
                resultMap.put(userInfo.getUid(), userInfo.getStatus() == null ? "" : userInfo.getStatus().name());
            } catch (Exception e) {
                log.info("客户状态获取异常", e);
            }
        }
        return resultMap;
    }

    /**
     * 查询用户实名信息
     *
     * @param uid 用户uid
     * @return 实名信息
     */
    @Override
    public CustomerMainDto getUserInfo(String uid, String customerNo) {
        CustomerMainInfo customerMainInfo = customerMainService.findCustomer(uid, customerNo);
        if (Objects.isNull(customerMainInfo)) {
            return null;
        }
        CustomerMainDto customerMainDto = new CustomerMainDto();
        BeanUtils.copyProperties(customerMainInfo, customerMainDto);
        customerMainDto.setRealname(customerMainInfo.hasRealName());
        return customerMainDto;
    }

    /**
     * 查询用户实名信息
     *
     * @param certificateNo
     * @param certificateType
     * @return 实名信息
     */
    @Override
    public CustomerMainDto getUserInfo(String certificateNo, Integer certificateType) {
        //查询客户信息by身份证号，personas逻辑中只有身份证
        CustomerMainInfo customerMainInfo = customerMainService.findCustomer(CertificateType.ID_CARD,certificateNo);
        if (Objects.isNull(customerMainInfo)) {
            return null;
        }
        CustomerMainDto customerMainDto = new CustomerMainDto();
        BeanUtils.copyProperties(customerMainInfo, customerMainDto);
        customerMainDto.setRealname(customerMainInfo.hasRealName());
        return customerMainDto;
    }

    /**
     * 校验姓是否合法
     *
     * @param name 姓名
     * @return true:合法 false:不合法
     */
    @Override
    public Boolean isValidLastName(String name) {
        if(StringUtils.isBlank(name)){
            return null;
        }
        String lastName = name.split("")[0];
        List<String> validLastNameList = configs.getValidLastNameList();
        return validLastNameList.contains(lastName);
    }


    /**
     * 校验邮箱格式是否正确
     *
     * @param mail  邮箱
     * @param scene 场景
     * @return true:格式正确 false:格式错误
     */
    @Override
    public void checkMailBox(String mail, String scene) {
        // 获取邮箱规则配置
        Map<String, MailRulesConfig> mailRules = configs.getMailRules();
        MailRulesConfig mailRulesConfig = mailRules.get(scene);
        // 如果特定场景的规则配置为空，则尝试获取默认规则配置
        if(Objects.isNull(mailRulesConfig)){
            mailRulesConfig = mailRules.get("DEFAULT");
        }

        // 遍历黑名单规则列表，检查当前邮件是否匹配任何黑名单规则
        List<MailRulesConfig.Rule> ruleList = mailRulesConfig.getRuleList();
        if(CollectionUtils.isEmpty(ruleList)){
            ruleList = Collections.emptyList();
        }
        // 遍历一般规则列表，检查当前邮件是否匹配所有一般规则
        for(MailRulesConfig.Rule rule : ruleList){
            if(!mail.matches(rule.getRegex())){
                log.info("邮箱反向规则校验：{}", rule.getMessage());
                throw new CjjClientException(422, rule.getMessage());
            }
        }

        List<MailRulesConfig.Rule> blackRuleList = mailRulesConfig.getBlackRuleList();
        if(CollectionUtils.isEmpty(blackRuleList)) return;

        for(MailRulesConfig.Rule rule : blackRuleList){
            if(mail.matches(rule.getRegex())){
                log.info("邮箱正向规则校验：{}", rule.getMessage());
                throw new CjjClientException(422, rule.getMessage());
            }
        }

    }

    /**
     * 查询职业信息枚举列表
     *
     * @return 职业信息枚举
     */
    @Override
    public Map<String, String> getOccupationInfoList() {
        return configs.getOccupationInfo();
    }

    /**
     * hb标识
     * @param uid 客户uid
     * @return 布尔值，true：hb，false：jxd
     */
    private boolean hbFlag (String uid) {
        return !uid.startsWith("jxd");
    }

    /**
     * 校验身份证有效期具体逻辑
     *
     * @param uid 客户uid
     * @param validFrom 有效期开始时间
     * @param validTo 有效期结束时间
     * @return 校验身份证有效期业务实体类
     */
    private IdCardCheckBo checkIdCardValidDateOverdue(String uid, String validFrom, String validTo ) {

        IdCardCheckBo idCardCheckBo = IdCardCheckBo.builder().invalid(false).build();
        if (StringUtils.isBlank(validFrom) || StringUtils.isBlank(validTo)) {
            idCardCheckBo.setInvalid(true);
            idCardCheckBo.setReason(CodeEnum.CUSTOMER_NOT_EXIST.getDesc());
            idCardCheckBo.setReasonCode(CodeEnum.CUSTOMER_NOT_EXIST.getCode());
            return idCardCheckBo;
        }

        if (validFrom.contains(".")) {
            idCardCheckBo = checkIdValidDate(validFrom, "yyyy.MM.dd", idCardCheckBo,true);
        } else {
            idCardCheckBo = checkIdValidDate(validFrom, "yyyyMMdd", idCardCheckBo,true);
        }

        if (idCardCheckBo.isInvalid()) {
            return idCardCheckBo;
        }

        validTo = validTo.replace("长期", "20991231");
        if (validTo.contains(".")) {
            idCardCheckBo = checkIdValidDate(validTo, "yyyy.MM.dd", idCardCheckBo,false);
        } else {
            idCardCheckBo = checkIdValidDate(validTo, "yyyyMMdd", idCardCheckBo,false);
        }
        return idCardCheckBo;
    }

    /**
     * 校验身份证有效期具体逻辑
     *
     * @param validDate 有效期时间
     * @param dateFormat 日期格式
     * @param idCardCheckBo 校验身份证有效期业务实体类
     * @param isFrom 是否是开始时间
     * @return 校验身份证有效期业务实体类
     */
    private IdCardCheckBo checkIdValidDate(String validDate, String dateFormat, IdCardCheckBo idCardCheckBo,Boolean isFrom) {
//        Date validDateParsed = null;
//        try {
//            SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
//            validDateParsed = sdf.parse(validDate);
//        } catch (Exception e) {
//            idCardCheckBo.setInvalid(true);
//            idCardCheckBo.setReason(CodeEnum.);
//            idCardCheckBo.setReasonCode();
//        }
//
//        if (idCardCheckBo.isInvalid() || isFrom) {
//            return idCardCheckBo;
//        }
//
//        Date today = DateUtils.ceiling(new Date(), Calendar.DATE);
//        if (today.after(validDateParsed)) {
//            idCardCheckBo.setInvalid(true);
//            idCardCheckBo.setReason();
//            idCardCheckBo.setReasonCode();
//        } else if (DateUtils.addDays(today, configs.getIdCardCheckConfig()).after(validDateParsed)) {
//            idCardCheckBo.setInvalid(true);
//            idCardCheckBo.setReason(String.format(ErrorResponseConstants.ID_CARD_APPROCHING_EXPIRED_MSG, configs.getIdCardCheckConfig()));
//            idCardCheckBo.setReasonCode(ErrorResponseConstants.ID_CARD_APPROCHING_EXPIRED_CODE);
//        } else if (DateUtils.addYears(today, 100).before(validDateParsed) /*身份证有效期一般不超过30年，大于100年一般意味扫描出错*/) {
//            idCardCheckBo.setInvalid(true);
//            idCardCheckBo.setReason();
//            idCardCheckBo.setReasonCode();
//        }
//        return idCardCheckBo;
        return null;
    }

    /**
     * 根据配置判断，姓名是否包含敏感词
     *
     * @param customerMainInfo 客户信息
     * @return 1：存在 0：不存在 D#999: 未知
     */
    private String nameIsExistSensitiveWord(CustomerMainInfo customerMainInfo) {
        Map<String, List<String>> sensitiveNames = configs.getSensitiveNames();
        AtomicBoolean isExist = new AtomicBoolean(false);
        return Optional.ofNullable(customerMainInfo.getName()).map(name -> {
            try {
                // 遍历配置的敏感词列表
                for (Map.Entry<String, List<String>> entry : sensitiveNames.entrySet()) {
                    List<String> sensitiveList = entry.getValue();
                    // 判断当前为false && 姓名包含了敏感词
                    if (!isExist.get() && sensitiveList.stream().anyMatch(sensitive -> customerMainInfo.getName().contains(sensitive))) {
                        isExist.set(true);
                    }
                }
            } catch (Exception e) {
                log.warn("判断姓名:{} 是否包含敏感词异常", customerMainInfo.getName(), e);
            }
            return isExist.get() ? "1" : "0";
        }).orElse(DEFAULT_RESPONSE);

    }

    /**
     * 调用新客户中心获取客户信息并转换为老客户中心响应(仅输入项使用)
     *
     * @param userApplyInfoReq 客户信息查询参数
     * @return 客户信息
     */
    public List<UserApplyInfoResp> getCustomer(UserApplyInfoReq userApplyInfoReq) {
        //1.构造查询参数
        CustomerBatchQueryReq batchQueryReq = buildBatchReq(userApplyInfoReq.getUid(), userApplyInfoReq.getMobile(), userApplyInfoReq.getIdCard(), null, true);
        if (BooleanUtils.isFalse(userApplyInfoReq.getNeedIdcardInfo()) && org.apache.commons.collections4.CollectionUtils.isNotEmpty(batchQueryReq.getCustomerInfoTypeSet())) {
            batchQueryReq.getCustomerInfoTypeSet().remove(CustomerInfoType.IMAGE_INFO);
        }
        //2.查询新客户中心信息
        List<CustomerInfoDto> customers = customerService.findCustomerBatch(batchQueryReq);
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(customers)) {
            return Collections.emptyList();
        }
        //3.转换为老客户中心返回对象
        return customers.stream().map(CustomerConvertUtil::convertToApplyInfoResp).collect(Collectors.toList());
    }

    /**
     * 构建批量查询条件
     *
     * @param uid 客户uid
     * @param mobile 手机号
     * @param idCard 身份证
     * @param customerNo 客户号
     * @param queryAll 是否查询全部信息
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

