package cn.caijiajia.fundcore.feign.obtiandata.resp.userContact;

import lombok.*;

@Getter @Setter
public class SocialProfileBO {
    private String platform;
    private String urlString;
    private String userIdentifier;
    private String username;
}
