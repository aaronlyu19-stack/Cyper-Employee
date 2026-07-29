package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * Created by xuhualong on 2017/3/30.
 */
@Data
@ApiModel("通讯录人信息")
public class UserContactReq {
    private String uid;
    private String type;
    private String code;
    @ApiModelProperty("通讯录姓名")
    private String name;
    @ApiModelProperty("通讯录号码")
    private String mobile;
    private String recordID;
    private String userIcon;
    private String creationDate;
    private String modificationDate;
    private List<EmailReq> emails;
    private List<AddressReq> addresses;
    private List<SocialProfileReq> socialProfiles;
    private String birthday;
    private String note;
    private List<String> websites;
    private List<RelatedPersonBO> relatedPersons;
    private List<DateBO> dates;
}

@Data
class EmailReq {
    private String address;
    private String label;
}

@Data
class AddressReq {
    private String street;
    private String city;
    private String state;
    private String zip;
    private String country;
    private String countryCode;
    private String desp;
}

@Data
class SocialProfileReq {
    //平台名称，系统提供，同一平台，android，iOS对应的值也许不同，比如微博可以是SinaWeibo或者weibo
    private String platform;
    private String urlString;
    private String userIdentifier;
    private String username;
}

@Data
class RelatedPersonBO {
    private String name;
    private String desp;
}

@Data
class DateBO {
    private String date;
    private String desp;
}
