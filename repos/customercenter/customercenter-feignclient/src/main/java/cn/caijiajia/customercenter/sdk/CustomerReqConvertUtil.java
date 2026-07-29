package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCertificateUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressForm;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactForm;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import cn.caijiajia.personas.common.req.UserContactInfoSaveReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 类型转换工具类
 *
 * @author 付晓飞
 * @date 2024/7/29 下午2:54
 */
@Slf4j
class CustomerReqConvertUtil {

    /**
     * 将CustomerUpdateReq对象转换为UserApplyInfoSaveReq对象。
     *
     * @param req 客户更新请求对象，包含需要更新的客户信息。
     * @return UserApplyInfoSaveReq对象，包含从customerUpdateReq转换而来的用户申请信息。
     */
    static UserApplyInfoSaveReq convert(CustomerUpdateReq req) {
        UserApplyInfoSaveReq.UserApplyInfoSaveReqBuilder reqBuilder = UserApplyInfoSaveReq.builder()
                .uid(req.getUid())
                .channel(req.getChannel())
                .email(req.getEmail())
                .marriage(req.getMarriage())
                .mobile(req.getMobile())
                .operator(req.getOperator())
                .companyName(req.getWorkCompanyName())
                .auditMobile(req.getAuditMobile())
                .occupationDesc(req.getProfessionCode());
        if (!CollectionUtils.isEmpty(req.getAddressForms())) {
            for (CustomerAddressForm addressForm : req.getAddressForms()) {
                String countryTown = addressForm.getCountryTown();
                String province = addressForm.getProvince();
                String city = addressForm.getCity();
                String address = addressForm.getAddress();
                switch (addressForm.getAddressType()) {
                    case APPLY_LBS_ADDRESS:
                    case SUPPLEMENT_LBS_ADDRESS:
                        reqBuilder.province(province)
                                .city(city)
                                .countryTown(countryTown)
                                .meridian(addressForm.getLongitude())
                                .parallel(addressForm.getLatitude())
                                .address(address);
                        break;
                    case LEND_RESIDENCE_ADDRESS:
                        reqBuilder.residence(StringUtils.join(province, city, countryTown, address));
                        break;
                }
            }
        }
        UserApplyInfoSaveReq personasReq = reqBuilder.build();
        if (req.getAcademic() != null) {
            personasReq.setAcademic(req.getAcademic().getDesc());
        }
        if (req.getPersonasUserApplyReq() != null) {
            BeanUtils.copyProperties(req.getPersonasUserApplyReq(), personasReq);
        }
        return personasReq;
    }

    static void buildThirdApplyInfo(String srcThirdApplyInfo, UserApplyInfoSaveReq targetReq, CustomerUpdateReq req) {
        JSONArray jsonArray = JSON.parseArray(srcThirdApplyInfo);
        if (Objects.isNull(jsonArray)) {
            jsonArray = new JSONArray();
        }
        // 收入
        if (req.getPersonasUserApplyReq() != null && StringUtils.isNotBlank(req.getPersonasUserApplyReq().getIncomeEnum())) {
            processIncome(req.getPersonasUserApplyReq().getIncomeEnum(), jsonArray);
        }
        // 居住情况（房屋信息）
        if (StringUtils.isNotBlank(req.getResidenceStatus())) {
            processResidenceStatus(req.getResidenceStatus(), jsonArray);
        }
        // 居住地址
        List<CustomerAddressForm> addressForms = req.getAddressForms();
        if (!CollectionUtils.isEmpty(addressForms)) {
            for (CustomerAddressForm addressForm : addressForms) {
                if (addressForm.getAddressType() == CustomerAddressType.RESIDENCE_ADDRESS) {
                    String countryTown = addressForm.getCountryTown();
                    String province = addressForm.getProvince();
                    String city = addressForm.getCity();
                    String addressDetail = addressForm.getAddress();
                    String address = StringUtils.join(new String[]{province, city, countryTown}, " ");
                    if (StringUtils.isNotBlank(address)) {
                        processAddress(address, jsonArray);
                    }
                    // 详细地址
                    if (StringUtils.isNotBlank(addressDetail)) {
                        processDetailAddress(addressDetail, jsonArray);
                    }
                }
            }
        }
        targetReq.setThirdApplyInfo(jsonArray.toJSONString());
    }

    /**
     * 将CustomerCertificateUpdateReq对象转换为UserApplyInfoSaveReq对象。
     *
     * @param req 证件更新请求对象，包含需要更新的证件信息。
     * @return UserApplyInfoSaveReq对象，包含从certificateUpdateReq转换而来的用户申请信息。
     */
    static UserApplyInfoSaveReq convert(CustomerCertificateUpdateReq req) {
        UserApplyInfoSaveReq personasReq = UserApplyInfoSaveReq.builder()
                .uid(req.getUid())
                .channel(req.getChannel())
                .name(req.getName())
                .identificationNo(req.getCertificateNo())
                .sex(req.getGender())
                .identAddress(req.getIdentificationAddress())
                .issueGroup(req.getIssueGroup())
                .nation(req.getNation())
                .build();
        if (req.getBirthday() != null) {
            try {
                personasReq.setBirthday(parseDate(req.getBirthday()));
            } catch (Exception e) {
                LogUtil.warn("生日传参异常", "convertUserApplyInfoSaveReq", e, req.getBirthday());
            }
        }
        if (StringUtils.isNotBlank(req.getCertificateValidFrom()) && StringUtils.isNotBlank(req.getCertificateValidTo())) {
            // 现格式为 2011.03.08, 原有效期字符，格式为：2011.03.08-2031.03.08
            String to = req.getCertificateValidTo();
            String from = req.getCertificateValidFrom();
            personasReq.setCardValidDateBegin(from);
            personasReq.setCardValidDateEnd(to);
            personasReq.setCardValidDate(from + "-" + to);
        }
        return personasReq;
    }

    /**
     * 将CustomerMobileReq对象转换为UserApplyInfoSaveReq对象。
     *
     * @param req 手机号更新请求对象，包含需要更新的手机号信息。
     * @return UserApplyInfoSaveReq对象，包含从customerMobileReq转换而来的用户申请信息。
     */
    static UserApplyInfoSaveReq convert(CustomerMobileReq req) {
        UserApplyInfoSaveReq personasReq = new UserApplyInfoSaveReq();
        personasReq.setUid(req.getUid());
        personasReq.setChannel(req.getChannel());
        personasReq.setMobile(req.getMobile());
        return personasReq;
    }

    /**
     * 将CustomerAddressCreateReq对象转换为UserApplyInfoSaveReq对象。
     *
     * @param req 地址创建请求对象，包含需要创建的地址信息。
     * @return UserApplyInfoSaveReq对象，包含从customerAddressCreateReq转换而来的用户申请信息。
     */
    static UserApplyInfoSaveReq convert(CustomerAddressCreateReq req) {
        UserApplyInfoSaveReq personasReq = new UserApplyInfoSaveReq();
        switch (req.getAddressType()) {
            case LEND_RESIDENCE_ADDRESS:
                personasReq.setResidence(req.getAddress());
                break;
            case RESIDENCE_ADDRESS:
                String[] s = {req.getProvince(), req.getCity(), req.getCountryTown()};
                personasReq.setResidentialAddress(StringUtils.join(s));
                personasReq.setResidentialDetailAddress(req.getAddress());
                break;
        }
        personasReq.setUid(req.getUid());
        personasReq.setChannel(req.getChannel());
        return personasReq;
    }

    /**
     * 将CustomerContactCreateReq对象转换为UserApplyInfoSaveReq对象。
     *
     * @param req 联系人创建请求对象，包含需要创建的联系人信息。
     * @return UserApplyInfoSaveReq对象，包含从customerAddressCreateReq转换而来的用户申请信息。
     */
    static UserContactInfoSaveReq convert(CustomerContactCreateReq req) {
        UserContactInfoSaveReq personasReq = UserContactInfoSaveReq.builder()
                .uid(req.getUid())
                .channel(req.getChannel())
                .build();
        List<CustomerContactForm> contactList = req.getContactList();
        for (CustomerContactForm form : contactList) {
            switch (form.getContactOrder()) {
                case 1:
                    personasReq.setContactNameFst(form.getContactName());
                    personasReq.setContactNbrFst(form.getContactMobile());
                    personasReq.setContactRelFst(form.getContactRelation().getDesc());
                    personasReq.setInfoTypeFst(form.getContactSourceType().name());
                    break;
                case 2:
                    personasReq.setContactNameSec(form.getContactName());
                    personasReq.setContactNbrSec(form.getContactMobile());
                    personasReq.setContactRelSec(form.getContactRelation().getDesc());
                    personasReq.setInfoTypeSec(form.getContactSourceType().name());
                    break;
                case 3:
                    personasReq.setContactNameThd(form.getContactName());
                    personasReq.setContactNbrThd(form.getContactMobile());
                    personasReq.setContactRelThd(form.getContactRelation().getDesc());
                    personasReq.setInfoTypeThd(form.getContactSourceType().name());
                    break;
                case 4:
                    personasReq.setContactNameFor(form.getContactName());
                    personasReq.setContactNbrFor(form.getContactMobile());
                    personasReq.setContactRelFor(form.getContactRelation().getDesc());
                    personasReq.setInfoTypeFor(form.getContactSourceType().name());
                    break;
            }
        }
        return personasReq;
    }

    // 日期格式
    static DateTimeFormatter yyyy_MM_dd = DateTimeFormat.forPattern("yyyy-MM-dd");

    /**
     * 日期转化
     *
     * @param dateStr 日期字符串
     * @return 转换后的日期
     */
    private static Date parseDate(String dateStr) {
        if (org.apache.commons.lang3.StringUtils.isBlank(dateStr)) {
            throw new IllegalArgumentException("日期转化，输入参数有误。dateStr:" + dateStr);
        }
        Date myDate;
        try {
            myDate = yyyy_MM_dd.parseDateTime(dateStr).toDate();
        } catch (UnsupportedOperationException | IllegalArgumentException ex) {
            log.warn("日期转化异常，dateStr:{}", dateStr);
            throw ex;
        }
        return myDate;
    }


    /**
     * 处理收入信息
     * 该方法将给定的收入信息进行处理，结合用户申请信息，更新收入信息数组并返回
     *
     * @param income              用户提供的收入信息，格式为JSON字符串。
     * @param thirdApplyInfoArray 第三方信息数据
     */
    private static void processIncome(String income, JSONArray thirdApplyInfoArray) {
        // 检查收入信息是否为空
        if (StringUtils.isBlank(income)) {
            return;
        }
        JSONObject incomeObject = buildInComeParam(income);
        fillThirdApplyInfo(thirdApplyInfoArray, incomeObject);
    }

    /**
     * 填充居住情况（房屋信息）到扩展字段中
     *
     * @param residenceStatus     居住情况（房屋信息）
     * @param thirdApplyInfoArray 扩展字段存储的json数组
     */
    private static void processResidenceStatus(String residenceStatus, JSONArray thirdApplyInfoArray) {
        if (StringUtils.isBlank(residenceStatus)) {
            return;
        }
        JSONObject jsonObject = buildResidenceStatusParam(residenceStatus);
        fillThirdApplyInfo(thirdApplyInfoArray, jsonObject);
    }

    /**
     * 填充地址信息
     *
     * @param address             地址
     * @param thirdApplyInfoArray 扩展信息json数组
     */
    private static void processAddress(String address, JSONArray thirdApplyInfoArray) {
        if (StringUtils.isBlank(address)) {
            return;
        }
        JSONObject addressParam = buildAddressParam(address);
        fillThirdApplyInfo(thirdApplyInfoArray, addressParam);
    }

    /**
     * 填充详细地址信息
     *
     * @param detailAddress       详细地址信息
     * @param thirdApplyInfoArray 扩展信息
     */
    private static void processDetailAddress(String detailAddress, JSONArray thirdApplyInfoArray) {
        if (StringUtils.isBlank(detailAddress)) {
            return;
        }
        JSONObject jsonObject = buildDetailAddressParam(detailAddress);
        fillThirdApplyInfo(thirdApplyInfoArray, jsonObject);
    }

    /**
     * 填充第三方信息json
     *
     * @param thirdApplyInfoArray 第三方信息json数组
     * @param jsonObject          待填充的json对象
     */
    private static void fillThirdApplyInfo(JSONArray thirdApplyInfoArray, JSONObject jsonObject) {
        if (!CollectionUtils.isEmpty(thirdApplyInfoArray)) {
            // 寻找并移除名称为"question1"的项
            JSONObject jsonObjectItem = (JSONObject) thirdApplyInfoArray.stream()
                    .filter(item -> jsonObject.get("name").equals(((JSONObject) item).get("name")))
                    .findFirst().orElse(null);
            if (jsonObjectItem != null) {
                thirdApplyInfoArray.remove(jsonObjectItem);
            }
        }
        thirdApplyInfoArray.add(jsonObject);
    }

    /**
     * 构建收入参数
     *
     * @param income 包含收入信息的键值对
     * @return 包含收入的json对象
     */
    private static JSONObject buildInComeParam(String income) {
        // 初始化结果映射，设置预定义的参数
        JSONObject result = new JSONObject();
        result.put("name", "question1");
        result.put("length", "30");
        result.put("answers", "1千以下,1-3千,3-5千,5千-1万,1-2万,2万及以上");
        result.put("title", "平均月收入");
        result.put("type", "radio");
        result.put("prompt", "请选择平均月收入");
        result.put("selectTitle", "选择您的税后收入范围");
        // 将追加好的收入值设置到结果映射中
        result.put("value", income);

        // 将结果映射转换成JSON数组字符串并返回
        return result;
    }

    /**
     * 构建居住情况
     *
     * @param residenceStatus 包含居住情况的键值对
     * @return 包含居住情况的json对象
     */
    private static JSONObject buildResidenceStatusParam(String residenceStatus) {
        // 初始化结果映射，设置预定义的参数
        JSONObject result = new JSONObject();
        result.put("name", "houseInfo");
        result.put("optional", true);
        result.put("answers", "自有住房，有房贷记录,自有住房，无房贷,其他");
        result.put("title", "房屋信息");
        result.put("type", "radio");
        result.put("prompt", "请选择房屋信息");
        result.put("selectTitle", "选择您的房屋信息");
        // 将追加好的收入值设置到结果映射中
        result.put("value", residenceStatus);
        return result;
    }

    /**
     * 构建地址参数json对象
     *
     * @param address 地址信息
     * @return json对象
     */
    private static JSONObject buildAddressParam(String address) {
        // 初始化结果映射，设置预定义的参数
        JSONObject result = new JSONObject();
        result.put("name", "address");
        result.put("optional", true);
        result.put("selectTitle", "请选择省市区");
        result.put("title", "居住地址");
        result.put("type", "cascade");
        result.put("prompt", "请选择省市区");
        // 将追加好的收入值设置到结果映射中
        result.put("value", address);
        return result;
    }

    /**
     * 构建详细地址参数json对象
     *
     * @param detailAddress 详细地址信息
     * @return json对象
     */
    private static JSONObject buildDetailAddressParam(String detailAddress) {
        // 初始化结果映射，设置预定义的参数
        JSONObject result = new JSONObject();
        result.put("name", "detailedAddress");
        result.put("optional", true);
        result.put("editable", true);
        result.put("length", 100);
        result.put("title", "详细地址");
        result.put("type", "linesInput");
        result.put("prompt", "详细到小区楼栋");
        // 将追加好的收入值设置到结果映射中
        result.put("value", detailAddress);
        return result;
    }

}
