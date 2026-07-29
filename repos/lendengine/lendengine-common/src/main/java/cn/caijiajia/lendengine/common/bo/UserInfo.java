package cn.caijiajia.lendengine.common.bo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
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

    private String applicationNo;

    private String issueGroup;

    private String identAddress;

    private Date createdAt;

    private String facePhoto;

    private String closeName;

    private String commonName;

    private String province;

    private String city;

    private String countryTown;

    private String meridian;

    private String parallel;

    private String actionPhoto1;

    private String actionPhoto2;

    private String actionPhoto3;

    private String actionPhoto4;

    private String actionPhoto5;

    private String actionPhoto6;

    private Date updatedAt;

    private String photoPackage;

    private String channel;

    private String fundSource;

    private String auditRouter;

    private String thirdAuditResultMemo;

    private String companyName;

    private String thirdApplyInfo;

    private String thirdInfo;

    private String userGroup;

    private String auditStatus;

    private List<String> deviceList;

    private String devices;

    private String infoStep;

    private String applyStep;

    private String customerNo;

    private String thirdAuditResult;

    private String closeMobile;  //申请用户联系人1

    private String commonMobile; //申请用户联系人2

    private Date cardApplyDate; //身份证申请时间

    private Date cardDate; //身份证有效期

    private boolean isVirtual;  //是否虚拟机

    private int userContactCount; //通讯录个数

    private String deviceModel; //设备类型

    private int sensitiveUserContactCount;    //通讯录敏感词个数

    private int latest3MonthSameLBSApplyCount; //最近3个月同LBS的申请次数

    private int sameDeviceUserCount;        //同设备注册、登录的账号数

    private int sameDeviceBssiCount;            //同WiFi申请个数

    private String cardValidDate;

    private Date auditFinishAt;

    private String os;

    //同盾用的
    private String blackBox;
    //同盾用的
    private String ipAddress;
    //同盾用的p_o
    private String osType;

    private String lawId;

    private String wifi;

    private String product;

    private String auditMobile;
}
