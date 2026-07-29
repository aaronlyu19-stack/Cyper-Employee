package cn.caijiajia.fundcore.bo.condition;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 查询CreditInfo的条件汇总
 *
 * Created by huangshimin on 2024/1/24.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditInfoCondition {

    private Integer id;

    private String uid;

    private List<String> uidList;

    private String bank;

    private String assetId;

    private String certNo;

    private String creditNo;

    private String creditStatus;

    private List<String> creditStatusIn;

    private List<String> creditStatusNotIn;

    private Integer creditLimit;

    private Integer creditAvailableLimit;

    private Integer creditAvailableLimitLessThan;

    private String rsv1;

    private List<String> rsv1In;

    private String rsv2;

    private List<String> rsv2In;

    private String rsv3;

    private List<String> rsv3In;

    private Date creditAt;

    private List<Date> creditAtBetween;

    private String shareGroup;


}
