package cn.caijiajia.fundcore.feign.customercenter;

import cn.caijiajia.customercenter.base.enums.CustomerInfoType;
import cn.caijiajia.customercenter.base.req.customer.CustomerQueryReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.ObtainDeviceService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoreCollectionUtils;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.common.resp.UserOccupationInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 新客户中心统一调用API入口类
 *
 * @author 黄士民
 * @date 2024/9/5 16:21
 */
@Slf4j
@Service
public class FundCoreCustomerInfoService {

    @Autowired
    private CustomerFeignClient customerFeignClient;

    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Autowired
    private ObtainDeviceService obtainDeviceService;

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;


    private static final Set<CustomerInfoType> customerInfoTypeSet = Sets.newHashSet(CustomerInfoType.MAIN_INFO,
            CustomerInfoType.CONTACT_INFO, CustomerInfoType.EDUCATION_INFO, CustomerInfoType.WORK_INFO);

    /**
     * 根据uid获取客户信息
     * @param uid 用户uid
     * @return 用户信息
     */
    public cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp getUserApplyInfoByUid(String uid) {
        return getUserApplyInfo(uid, null, null);
    }

    /**
     * 读取客户中心客户信息
     *
     * @param uid
     * @param mobile
     * @param idCard
     * @return
     */
    public cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp getUserApplyInfo(String uid, String mobile, String idCard) {
        UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder()
                .uid(uid)
                .mobile(mobile)
                .idCard(idCard)
                .build();
        try {
            List<UserApplyInfoResp> userApplyInfo = customerFeignClientProxy.getUserApplyInfo(userApplyInfoReq);
            UserApplyInfoResp customerResp = MoreCollectionUtils.getFirst(userApplyInfo);

            if (customerResp != null) {
                // 先序列化，再反序列化，因bo类型不同
                cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp userApplyInfoResp = new cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp();
                BeanUtils.copyProperties(customerResp, userApplyInfoResp);

                List<JSONObject> thirdApplyInfo = new ArrayList<>();
                // 收入信息
                thirdApplyInfo.add(queryCustomerIncome(userApplyInfoResp));
                // 联系人信息
                thirdApplyInfo.add(queryCustomerRelation(userApplyInfoResp));
                userApplyInfoResp.setThirdApplyInfo(JSONObject.toJSONString(thirdApplyInfo));

                setOtherParam(userApplyInfoResp);
                return userApplyInfoResp;
            }
        } catch (Exception e) {
            log.warn("新客户中心灰度异常 = {}", uid, e);
        }

        return null;
    }

    /**
     * 获取用户ip cjjId等参数
     *
     * @param userApplyInfoResp
     */
    private void setOtherParam(cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp userApplyInfoResp) {
        try {
            DeviceInfoDetailBo userLatestDeviceInfo = obtainDeviceService.getUserLatestDeviceInfo(userApplyInfoResp.getUid());
            // 补充ip，和cjjId
            if (userLatestDeviceInfo != null) {
                userApplyInfoResp.setIp(userLatestDeviceInfo.getClientIp());
                userApplyInfoResp.setCjjId(userLatestDeviceInfo.getCjjId());
            }

            CustomerCardInfoBo cardVo = fundCoreCustomerCardService.getCardInfoFindOne(userApplyInfoResp.getUid());
            Optional.ofNullable(cardVo).ifPresent(vo -> userApplyInfoResp.setDebitCardNo(vo.getCardNo()));

        } catch (Exception e) {
            log.warn("获取用户ip属性异常 = {}", userApplyInfoResp.getUid(), e);
        }
    }

    /**
     * 获取客户联系人关系
     * {
     * "contactRelation": "家人",
     * "isInput": false,
     * "contactCode": 1040947,
     * "contactName": "老公",
     * "contactMobil": "189***50",
     * "key": "emergencyContact1"
     * }
     *
     * @param applyInfoResp
     * @return
     */
    private JSONObject queryCustomerRelation(cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp applyInfoResp) {
        JSONObject contactObject = new JSONObject();
        JSONArray contactList = new JSONArray();

        if (StringUtils.isNotBlank(applyInfoResp.getThirdApplyInfo())) {
            try {
                Object parse = JSONObject.parse(applyInfoResp.getThirdApplyInfo());
                // 有可能是数组或者json，做下判断
                if (parse instanceof JSONArray) {
                    List<JSONObject> thirdApplyInfo = JSONObject.parseArray(applyInfoResp.getThirdApplyInfo(), JSONObject.class);
                    Optional<JSONObject> contactListOptional = thirdApplyInfo.stream().filter(third -> third.containsKey("contactList")).findFirst();
                    if (contactListOptional.isPresent()) {
                        contactList = contactListOptional.get().getJSONArray("contactList");
                    }
                } else if (parse instanceof JSONObject) {
                    JSONObject thirdApplyJson = JSONObject.parseObject(applyInfoResp.getThirdApplyInfo());
                    if (thirdApplyJson.containsKey("contactList")) {
                        contactList = thirdApplyJson.getJSONArray("contactList");
                    }
                }

                contactHandler(contactList, applyInfoResp);

            } catch (Exception e) {
                log.warn("客户中心转换联系人关系异常, uid = {}", applyInfoResp.getUid(), e);
            }
        } else {
            // 紧急联系人
            JSONObject contact1 = new JSONObject();
            contact1.put("contactRelation", applyInfoResp.getCloseRelation());
            contact1.put("contactName", applyInfoResp.getCloseName());
            contact1.put("contactMobil", applyInfoResp.getCloseMobile());
            contactList.add(contact1.toJSONString());

            // 一般联系人
            JSONObject contact2 = new JSONObject();
            contact2.put("contactRelation", applyInfoResp.getCommonRelation());
            contact2.put("contactName", applyInfoResp.getCommonName());
            contact2.put("contactMobil", applyInfoResp.getCommonMobile());
            contactList.add(contact2.toJSONString());
        }

        contactObject.put("contactList", contactList);

        return contactObject;
    }

    private void contactHandler(JSONArray contactList, cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp applyInfoResp) {
        // 新逻辑填充外层联系人关系，后续资方无需读取thirdApplyInfo字段
        contactList.forEach(contact -> {
            JSONObject contractMap = JSON.parseObject((String) contact);

            if (StringUtils.equals(contractMap.getString("contactName"), applyInfoResp.getCloseName())) {
                applyInfoResp.setCloseRelation(contractMap.getString("contactRelation"));
            }

            if (StringUtils.equals(contractMap.getString("contactName"), applyInfoResp.getCommonName())) {
                applyInfoResp.setCommonRelation(contractMap.getString("contactRelation"));
            }
        });
    }


    /**
     * 需转换
     * {
     * "answers": "1千以下,1-3千,3-5千,5千-1万,1-2万,2万及以上",
     * "length": 30,
     * "name": "question1",
     * "optional": false,
     * "selectTitle": "请选择平均月收入",
     * "title": "平均月收入",
     * "type": "radio",
     * "prompt": "请选择您的税后月收入范围",
     * "value": "5千-1万"
     * }
     *
     * @param userApplyInfoResp
     * @return
     */
    public JSONObject queryCustomerIncome(cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp userApplyInfoResp) {
        JSONObject incomeInfo = new JSONObject();

        try {
            // 如果返回收入上下限为空，调用新客户中心获取
            if (userApplyInfoResp.getIncomeLowerLimit() == null || userApplyInfoResp.getIncomeUpperLimit() == null) {
                CustomerMainDto customerMainDto = queryCustomerMainInfo(userApplyInfoResp.getUid());
                Optional.ofNullable(customerMainDto).ifPresent(mainDto -> {
                    userApplyInfoResp.setIncomeLowerLimit(customerMainDto.getIncomeLowerLimit());
                    userApplyInfoResp.setIncomeUpperLimit(customerMainDto.getIncomeUpperLimit());
                });
            }

            Integer incomeLowerLimit = Optional.ofNullable(userApplyInfoResp.getIncomeLowerLimit()).orElse(0);
            Integer incomeUpperLimit = Optional.ofNullable(userApplyInfoResp.getIncomeUpperLimit()).orElse(0);
            incomeInfo.put("answers", "1千以下,1-3千,3-5千,5千-1万,1-2万,2万及以上");
            incomeInfo.put("length", 30);
            incomeInfo.put("name", "question1");
            incomeInfo.put("optional", false);
            incomeInfo.put("selectTitle", "请选择平均月收入");
            incomeInfo.put("title", "平均月收入");
            incomeInfo.put("type", "radio");
            incomeInfo.put("prompt", "请选择您的税后月收入范围");
            String incomeRange = covertIncome(incomeLowerLimit, incomeUpperLimit);
            incomeInfo.put("value", incomeRange);

            userApplyInfoResp.setIncome(Long.valueOf(incomeLowerLimit));
            userApplyInfoResp.setIncomeRange(incomeRange);
        } catch (Exception e) {
            log.warn("客户中心转换收入异常, uid = {}", userApplyInfoResp.getUid(), e);
        }

        return incomeInfo;
    }

    /**
     * 转换收入上下限
     *
     * @param incomeLowerLimit
     * @param incomeUpperLimit
     * @return
     */
    private String covertIncome(Integer incomeLowerLimit, Integer incomeUpperLimit) {

        if (incomeLowerLimit == 20000 && incomeUpperLimit == 0) {
            return "2万以上";
        }

        if (incomeLowerLimit == 10000 && incomeUpperLimit == 20000) {
            return "1-2万";
        }

        if (incomeLowerLimit == 5000 && incomeUpperLimit == 10000) {
            return "5千-1万";
        }

        if (incomeLowerLimit == 3000 && incomeUpperLimit == 5000) {
            return "3-5千";
        }

        if (incomeLowerLimit == 1000 && incomeUpperLimit == 3000) {
            return "1-3千";
        }

        if (incomeLowerLimit == 0 && incomeUpperLimit == 1000) {
            return "1千以下";
        }

        return null;
    }


    /**
     * 查询客户职业信息
     * <p>
     * 工作信息的枚举定义有变更，需要绑定配置
     * customer_occupation_info
     *
     * @param uid
     * @return
     */
    public UserOccupationInfoResp getUserOccupationInfo(String uid) {
        try {
            return customerFeignClientProxy.getUserOccupationInfo(uid);
        } catch (Exception e) {
            log.warn("获取用户职业信息异常 = {}", uid, e);
            return null;
        }
    }


    /**
     * 获取客户主信息
     *
     * @param uid
     * @return
     */
    public CustomerMainDto queryCustomerMainInfo(String uid) {
        try {
            ResponseData<CustomerMainDto> customerMainDtoResponseData = customerFeignClient.queryMainInfo(uid);

            if (customerMainDtoResponseData.isSuccess()) {
                return customerMainDtoResponseData.getData();
            }
        } catch (Exception e) {
            log.warn("获取客户主信息异常 = {}", uid, e);
        }
        return null;
    }

    /**
     * 查询客户所有信息
     * <p>
     * MAIN_INFO("客户主要信息"),
     * CHANNEL_INFO("客户渠道信息"),
     * CONTACT_INFO("客户联系人信息"),
     * WORK_INFO("客户工作信息"),
     * EDUCATION_INFO("客户学历信息");
     *
     * @param uid
     * @return
     */
    public CustomerInfoDto queryAllCustomerInfo(String uid) {
        CustomerQueryReq customerQueryReq = new CustomerQueryReq();
        customerQueryReq.setUid(uid);
        customerQueryReq.setCustomerInfoTypeSet(customerInfoTypeSet);
        ResponseData<CustomerInfoDto> customerInfoDtoResponseData = customerFeignClient.queryInfo(customerQueryReq);
        if (customerInfoDtoResponseData.isSuccess()) {
            return customerInfoDtoResponseData.getData();
        }
        return null;
    }


}
