package cn.caijiajia.customercenter.operation.service.viewPage;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.service.impl.CustomerContactServiceImpl;
import cn.caijiajia.customercenter.operation.service.maskRule.DataMaskUtils;
import cn.caijiajia.customeroperation.common.enums.ViewTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerMainInfoViewResp;
import cn.caijiajia.customeroperation.common.resp.view.CustomerContactViewVo;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 功能描述:联系人信息视图页面
 * 展示客户的联系人详细信息
 *
 * @author 刘豪
 * @date 2024/12/01
 */
@Slf4j
@Component
public class ContactViewPage extends AbstractCustomerViewPage {

    @Resource
    private CustomerContactServiceImpl customerContactService;

    @Override
    public void buildViewData(CustomerMainInfoViewResp viewInfo, CustomerInfoDto customerInfoDto) {
        if (!isValidBasicInfo(customerInfoDto)) {
            return;
        }

        List<CustomerContactInfo> contacts = customerContactService.findContactList(customerInfoDto.getUid(), null, true);
        if (contacts == null || contacts.isEmpty()) {
            return;
        }

        List<CustomerContactViewVo> contactViewVos = contacts.stream()
                .map(this::buildContactViewVo)
                .collect(Collectors.toList());

        viewInfo.setContactInfo(contactViewVos);

    }

    /**
     * 构建联系人视图对象
     *
     * @param contactInfo 联系人信息
     * @return 联系人视图VO
     */
    private CustomerContactViewVo buildContactViewVo(CustomerContactInfo contactInfo) {
        CustomerContactViewVo viewVo = BeanUtil.copyProperties(contactInfo, CustomerContactViewVo.class);

        // 联系人姓名脱敏
        viewVo.setContactName(DataMaskUtils.maskName(contactInfo.getContactName()));

        // 联系人号码脱敏
        viewVo.setContactMobile(DataMaskUtils.maskPhone(contactInfo.getContactMobile()));

        // 联系人关系转换为中文描述
        if (contactInfo.getContactRelation() != null) {
            viewVo.setContactRelation(getRelationDesc(contactInfo.getContactRelation()));
        }

        // 是否当前渠道最新转换为"是"/"否"
        viewVo.setIsValid(booleanToChinese(contactInfo.getIsValid()));

        // 解析 remark 字段并填充 source 和 bizSerial
        if (contactInfo.getContactInfoRemark() != null) {
            fillSourceInfo(contactInfo, viewVo);
        }

        return viewVo;
    }


    private static void fillSourceInfo(CustomerContactInfo contactInfo, CustomerContactViewVo viewVo) {
        try {
            // 假设 contactInfoRemark 是 JSON 格式的字符串
            Map<String, Object> remarkMap = JSON.parseObject(contactInfo.getContactInfoRemark(), Map.class);
            viewVo.setContactSource((String) remarkMap.get("source"));
            viewVo.setContactSourceBizSerialNo((String) remarkMap.get("bizSerial"));
        } catch (Exception e) {
            log.warn("Failed to parse contactInfoRemark: {}", contactInfo.getContactInfoRemark(), e);
        }
    }


    private String getRelationDesc(String code) {
        return ContactRelationEnum.covertUserRelation(code) != null ? ContactRelationEnum.covertUserRelation(code).getDesc() : code;
    }

    @Override
    public String getViewType() {
        return ViewTypeEnum.CONTACT.getCode();
    }

}
