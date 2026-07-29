package cn.caijiajia.hbloandeal.common.bo;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserInfo {
    private String uid;

    private String idCardFront;

    private String idCardBack;

    private String name;

    private String academic;

    private String email;

    private String marriage;

    private String address;

    private String identificationNo;

    private String creditCardNo;

    private String mobile;

    private String infoStatus;

    private Date birthday;

    private String issueGroup;

    private String identAddress;

    private Date createdAt;

    private String closeName;

    private String commonName;

    private String province;

    private String city;

    private String countryTown;

    private String meridian;

    private String parallel;

    private Date updatedAt;

    private String channel;

    private String fundSource;

    private String thirdAuditResultMemo;

    private String companyName;

    private String thirdApplyInfo;

    private String thirdInfo;

    private String auditStatus;

    private String closeMobile;  //申请用户联系人1

    private String commonMobile; //申请用户联系人2

    private String cardValidDate;

    private String os;

    //同盾用的
    private String blackBox;
    //同盾用的p_o
    private String osType;

    private String lawId;

    private String product;

    private String auditMobile;
}
