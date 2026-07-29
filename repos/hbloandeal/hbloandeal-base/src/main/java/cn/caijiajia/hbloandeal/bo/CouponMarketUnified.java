package cn.caijiajia.hbloandeal.bo;


import lombok.*;



/**
 * @author 郭永康
 * @date 2021-06-21
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponMarketUnified {

    private String type;

    private boolean effective;

    private String valueStr;

    private Integer value;

    private String useConditions;
}
