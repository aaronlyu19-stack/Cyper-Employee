package cn.caijiajia.customercenter.customer.producer;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.CustomerEventType;
import cn.caijiajia.customercenter.base.enums.CustomerRealnameStatus;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.req.customer.*;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.resp.CustomerEventDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerContactDto;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import lombok.experimental.UtilityClass;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.Date;

/**
 * 客户事件构建器
 *
 * @author 付晓飞
 * @date 2025/1/8 16:13
 */
@UtilityClass
public class CustomerEventBuilder {

    /**
     * 创建客户事件
     *
     * @param req      客户创建请求
     * @param customer 原数据
     * @return 客户创建事件
     */
    public CustomerEventDto createCustomerEvent(CustomerCreateReq req, CustomerMainInfo customer) {
        CustomerEventDto eventDto = new CustomerEventDto();
        BeanUtils.copyProperties(req, eventDto);
        if (customer != null) {
            eventDto.setCustomerNo(customer.getCustomerNo());
            eventDto.setEventType(CustomerEventType.REAPPLY);
        } else {
            eventDto.setEventType(CustomerEventType.CREATE);
        }
        eventDto.setEventTime(new Date());
        eventDto.setEventSerial(req.getBizSerial());
        if (req.getAcademic() != null) {
            // 学历信息处理
            eventDto.setAcademic(req.getAcademic().getDesc());
        }
        if (req.getDegree() != null) {
            // 学位信息处理
            eventDto.setDegree(req.getDegree().getDesc());
        }
        if (req.getCertificateType() != null) {
            // 证件类型信息处理
            eventDto.setCertificateType(req.getCertificateType().getDesc());
        }
        eventDto.setApplyDetailAddress(req.getAddress());
        return eventDto;
    }

    /**
     * 更新客户事件
     *
     * @param req 客户更新请求
     * @return 客户更新事件
     */
    public CustomerEventDto updateCustomerEvent(CustomerUpdateReq req) {
        CustomerEventDto eventDto = new CustomerEventDto();
        BeanUtils.copyProperties(req, eventDto);
        eventDto.setEventType(CustomerEventType.CHANGE_INFO);
        eventDto.setEventTime(new Date());
        eventDto.setEventSerial(req.getBizSerial());
        if (req.getAcademic() != null) {
            // 学历信息处理
            eventDto.setAcademic(req.getAcademic().getDesc());
        }
        if (req.getDegree() != null) {
            // 学位信息处理
            eventDto.setDegree(req.getDegree().getDesc());
        }
        if (CollectionUtils.isNotEmpty(req.getAddressForms())) {
            // 地址信息处理
            req.getAddressForms().forEach(addressForm -> {
                if (addressForm.getAddressType() == CustomerAddressType.APPLY_LBS_ADDRESS
                        || addressForm.getAddressType() == CustomerAddressType.SUPPLEMENT_LBS_ADDRESS) {
                    eventDto.setApplyDetailAddress(addressForm.getAddress());
                } else if (addressForm.getAddressType() == CustomerAddressType.RESIDENCE_ADDRESS) {
                    eventDto.setResidenceDetailAddress(addressForm.getAddress());
                } else if (addressForm.getAddressType() == CustomerAddressType.LEND_RESIDENCE_ADDRESS) {
                    eventDto.setLendResidenceDetailAddress(addressForm.getAddress());
                }
            });
        }
        return eventDto;
    }

    /**
     * 实名认证事件
     *
     * @param req 客户实名认证请求
     * @return 客户实名认证事件
     */
    public CustomerEventDto realNameEvent(CustomerRealNameReq req) {
        CustomerEventDto eventDto = new CustomerEventDto();
        BeanUtils.copyProperties(req, eventDto);
        eventDto.setEventSerial(req.getBizSerial());
        if (req.getRealnameStatus() == CustomerRealnameStatus.REALNAME) {
            eventDto.setEventType(CustomerEventType.REALNAME);
            eventDto.setEventTime(req.getRealnameTime());
            return eventDto;
        }
        if (req.getRealnameStatus() == CustomerRealnameStatus.REALNAME_REJECTED) {
            eventDto.setEventType(CustomerEventType.REALNAME_REJECTED);
            eventDto.setEventTime(new Date());
            return eventDto;
        }
        return null;
    }

    /**
     * 证件信息变更事件
     *
     * @param req 客户证件信息变更请求
     * @return 客户证件信息变更事件
     */
    public CustomerEventDto certificateUpdateEvent(CustomerCertificateUpdateReq req) {
        CustomerEventDto eventDto = new CustomerEventDto();
        BeanUtils.copyProperties(req, eventDto);
        eventDto.setEventType(CustomerEventType.CHANGE_CERTIFICATE);
        eventDto.setEventTime(new Date());
        eventDto.setEventSerial(req.getBizSerial());
        if (req.getCertificateType() != null) {
            // 证件类型信息处理
            eventDto.setCertificateType(req.getCertificateType().getDesc());
        }
        return eventDto;
    }

    /**
     * 客户状态变更事件
     *
     * @param req            客户状态变更请求
     * @param customerStatus 客户状态
     * @return 客户状态变更事件
     */
    public CustomerEventDto statusUpdateEvent(CustomerStatusReq req, CustomerStatusEnum customerStatus) {
        CustomerEventDto eventDto = new CustomerEventDto();
        BeanUtils.copyProperties(req, eventDto);
        eventDto.setEventTime(new Date());
        eventDto.setEventSerial(req.getBizSerial());
        if (customerStatus == CustomerStatusEnum.CLOSED) {
            eventDto.setEventType(CustomerEventType.CLOSE);
            return eventDto;
        }
        if (customerStatus == CustomerStatusEnum.BLOCKED) {
            eventDto.setEventType(CustomerEventType.BLOCKED);
            return eventDto;
        }
        if (customerStatus == CustomerStatusEnum.ACTIVE) {
            eventDto.setEventType(CustomerEventType.ACTIVE);
            return eventDto;
        }
        return null;
    }

    /**
     * 客户联系人信息变更事件
     *
     * @param req 客户联系人信息变更请求
     * @return 客户联系人信息变更事件
     */
    public CustomerEventDto contactCreateEvent(CustomerContactCreateReq req) {
        CustomerEventDto eventDto = new CustomerEventDto();
        BeanUtils.copyProperties(req, eventDto);
        eventDto.setEventTime(new Date());
        eventDto.setEventSerial(req.getBizSerial());
        eventDto.setCustomerContactDtoList(new ArrayList<>());
        req.getContactList().forEach(contactInfo -> {
            CustomerContactDto contactDto = new CustomerContactDto();
            BeanUtils.copyProperties(contactInfo, contactDto);
            contactDto.setContactSourceType(contactInfo.getContactSourceType() == null ? null : contactInfo.getContactSourceType().name());
            eventDto.getCustomerContactDtoList().add(contactDto);
        });
        eventDto.setEventType(CustomerEventType.CHANGE_CONTACT);
        return eventDto;
    }

    /**
     * 手机号变更事件
     *
     * @param req 客户手机号变更请求
     * @return 客户手机号变更事件
     */
    public CustomerEventDto changeMobileEvent(CustomerUpdateReq req) {
        return CustomerEventDto.builder()
                .uid(req.getUid())
                .mobile(req.getMobile())
                .eventTime(new Date())
                .eventType(CustomerEventType.CHANGE_MOBILE)
                .eventSerial(req.getBizSerial()).build();
    }

}
