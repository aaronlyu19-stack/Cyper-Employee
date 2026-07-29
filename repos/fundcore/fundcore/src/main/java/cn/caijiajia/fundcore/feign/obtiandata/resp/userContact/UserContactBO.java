package cn.caijiajia.fundcore.feign.obtiandata.resp.userContact;

import lombok.*;

import java.util.List;

@Getter @Setter
public class UserContactBO {
    private String uid;
    private String type;
    private String code;
    private String name;
    private String mobile;
    private String recordID;
    private String userIcon;
    private String creationDate;
    private String modificationDate;
    private List<EmailBO> emails;
    private List<AddressBO> addresses;
    private List<SocialProfileBO> socialProfiles;
    private String birthday;
    private String note;
    private List<String> websites;
    private List<RelatedPersonBO> relatedPersons;
    private List<DateBO> dates;

}
