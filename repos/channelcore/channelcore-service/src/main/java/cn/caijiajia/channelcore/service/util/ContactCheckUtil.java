package cn.caijiajia.channelcore.service.util;

import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.service.config.Configs;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 联系人信息校验
 */
@Service
public class ContactCheckUtil {

    @Resource
    private Configs configs;

    /**
     * 校验联系人手机号不能重复
     * @param contactMobiles 手机号
     */
    public void checkMoblieRepeat(List<String> contactMobiles){
        if(CollectionUtils.isNotEmpty(contactMobiles)){
            List<String> distinctMobileList = contactMobiles.stream().distinct().collect(Collectors.toList());
            if(contactMobiles.size() != distinctMobileList.size()){
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_MOBILE_REPEAT);
            }
        }
    }

    /**
     * 校验联系人姓名
     * @param contactName 联系人姓名
     */
    public void contactNameCheck(String contactName){
        if(StringUtils.isNotBlank(contactName)){
            if (contactName.length() > configs.getContactNameLength()){
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_NAME_TOO_LONG);
            }
            List<String> addressBookSensitiveList = configs.getAddressBookSensitiveList();
            addressBookSensitiveList.forEach(e -> {
                if(contactName.contains(e)){
                    throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_NAME_INVALID);
                }
            });
            List<String> contactsNotSupportNameList = configs.getContactsNotSupportNameList();
            contactsNotSupportNameList.forEach(e -> {
                if(contactName.contains(e)){
                    throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_NAME_INVALID);
                }
            });
        }
    }

    /**
     * 校验联系人手机号不能等于注册手机号
     * @param contactMobile 联系人手机号
     * @param registerMobile 注册手机号
     */
    public void checkMobileNotEqual(String contactMobile,String registerMobile){
        if(StringUtils.isNotBlank(contactMobile) && StringUtils.isNotBlank(registerMobile)){
            if(registerMobile.equals(contactMobile)){
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_MOBILE_EQUAL_TO_REGISTER);
            }
        }
    }
}
