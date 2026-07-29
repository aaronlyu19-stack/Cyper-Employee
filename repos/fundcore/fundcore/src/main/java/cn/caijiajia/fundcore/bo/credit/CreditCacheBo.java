package cn.caijiajia.fundcore.bo.credit;


import com.alibaba.fastjson.JSONObject;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditCacheBo {
    private String uid;
    private Integer creditLimitAmt;
    private Integer creditAvailableAmt;
    private String creditStartDate;
    private String creditEndDate;
    private String creditStatus;
    private String accountStatus;
    private String bankAccountNo;
    private Date creditAt;
    private String creditEndAt;
    private BigDecimal fundInterestRate;
    private String userType;
    private String creditFailMsg;
    private JSONObject extParams;

    /**
     * 准备设置到缓存的开始时间
     */
    private Date setCacheTime;

}