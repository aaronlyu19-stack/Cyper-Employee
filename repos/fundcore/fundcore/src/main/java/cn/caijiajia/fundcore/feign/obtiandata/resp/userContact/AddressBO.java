package cn.caijiajia.fundcore.feign.obtiandata.resp.userContact;

import lombok.*;

@Getter @Setter
public class AddressBO {
    private String street;
    private String city;
    private String state;
    private String zip;
    private String country;
    private String countryCode;
    private String desp;
}
