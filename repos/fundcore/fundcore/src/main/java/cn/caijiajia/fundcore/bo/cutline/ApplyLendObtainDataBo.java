package cn.caijiajia.fundcore.bo.cutline;

import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
/***
 * 借款申请体系取数bo
 */
public class ApplyLendObtainDataBo {
    private Date birthday;
    private String commonName;
    private String bucketName;
    private String bizType;
    private String city;
    private String nation;
    private String companyName;
    private String idCardNo;
    private String bankName;
    private String idCardFont;
    private String cardNo;
    private String idNo;
    private String idAddress;
    private List<String> livePhotos;
    private String province;
    private String osVersion;
    private String parallel;
    private String userMobile;
    private String academic;
    private String marriage;
    private String closeName;
    private String cardUserName;
    private String supernetBankNo;
    private String model;
    private String cardValidDate;
    private String email;
    private String area;
    private String address;
    private String os;
    private String sex;
    private String ip;
    private String cardType;
    private String commonMobile;
    private String cardValidDateBegin;
    private String custName;
    private UserApplyInfoResp userApplyInfoResp;
    private String bankPhone;
    private String cardValidDateEnd;
    private String idCardOrgan;
    private String meridian;
    private String name;
    private String imei;
    private String idCardBack;
    private Card card;
    private String closeMobile;

    @Getter
    @Setter
    public static class UserApplyInfoResp {
        private String academic;
        private String address;
        private String auditMobile;
        private Date birthday;
        private String bizType;
        private String bssi;
        private String cardValidDate;
        private String cardValidDateBegin;
        private String cardValidDateEnd;
        private String channel;
        private String city;
        private String cjjId;
        private String closeMobile;
        private String closeName;
        private String commonMobile;
        private String commonName;
        private String companyName;
        private String countryTown;
        private Date createdAt;
        private String debitCardNo;
        private String email;
        private String finallyBindCardType;
        private String fundSource;
        private String idCardBack;
        private String idCardFront;
        private String identAddress;
        private String identificationNo;
        private String ip;
        private String issueGroup;
        private String marriage;
        private String meridian;
        private String mobile;
        private String name;
        private String nation;
        private String parallel;
        private String product;
        private String province;
        private String sex;
        private String thirdApplyInfo;
        private String uid;
        private Date updatedAt;
    }

    @Getter
    @Setter
    public static class Card {

        private String bankName;
        private String baofuBankCode;
        private int bindStatus;
        private String cardBin;
        private String cardId;
        private String cardName;
        private String cardNo;
        private String cardType;
        private String certificateNo;
        private int certificateType;
        private Date createdAt;
        private String fromAppName;
        private List<String> functions;
        private String fundttBankCode;
        private int length;
        private String mobile;
        private String supernetBankCode;
        private String supernetBankNo;
        private String uid;
        private String uname;
        private String unipayBankCode;
        private Date updatedAt;
    }
}
