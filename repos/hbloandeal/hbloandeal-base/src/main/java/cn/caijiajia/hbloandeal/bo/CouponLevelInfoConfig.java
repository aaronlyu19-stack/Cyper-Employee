package cn.caijiajia.hbloandeal.bo;


import lombok.*;

import java.util.List;


/**
 * @author 郭永康
 * @date 2021-06-21
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponLevelInfoConfig {

    private CouponLevelInfo tryLend;

    private List<CouponLevelInfo> scene1;

    private List<CouponLevelInfo> scene2;


    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CouponLevelInfo{

        private Integer level;

        private String couponType;

        private String message;

        private String buttonName;
    }



}
