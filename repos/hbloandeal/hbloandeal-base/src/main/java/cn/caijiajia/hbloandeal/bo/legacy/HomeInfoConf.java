package cn.caijiajia.hbloandeal.bo.legacy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午3:29 2018/3/28
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeInfoConf {

    /** 还呗授信用户配置信息 */
    private ConfKey hbAccepted;

    /** 还呗拒绝用户没有TT */
    private ConfKey hbDeniedNoTT;

    /** 还呗拒绝用户有TT */
    private ConfKey hbDeniedHaveTT;

    /** 还呗审核中的用户 */
    private ConfKey hbUnKnow;

    /** 还呗未审完用户 */
    private ConfKey hbNotFinishAudit;

    @Data
    public static class ConfKey {

        /** Banner配置的key */
        private String bannerKey;

        /** 货架配置的key */
        private String shelfKey;
    }
}
