package cn.caijiajia.fundcore.feign.obtiandata.resp.mobile;

import lombok.Getter;
import lombok.Setter;

/**
 * @author machi
 */
@Getter
@Setter
public class MobileInfoResp {

    private String province;
    private String city;
    private String areaCode;
    private String prefix;
    private String postcode;
    private String mobileType;
    private String operatorType;
    private String phoneHeader;
    private String operator;
}
