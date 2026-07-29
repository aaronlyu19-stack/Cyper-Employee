package cn.caijiajia.fundcore.feign.obtiandata.resp.account;

import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter @Setter
public class AccountResp {
    private String accountNo;
    private String auditMobile;
    private Integer availableLimit;
    private String businessType;
    private List<JSONObject> feeRateInfoList;
    private Integer limit;
    private String mobile;
    private String uid;
    private String blockCode;
    private Integer tempLimit;
    private String customerNo;
    private Date createdAt;
    private String name;
    private String identificationNo;
    private Integer usedLimit;
    private String channel;
    private Date expiredAt;
    private Integer remainAvailableLimit;
}
