package cn.caijiajia.lendengine.service.route.bo;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * sync constants from loanproduct on 20180607
 *
 * @Auther: houjun
 * @Date: 2018/6/7 16:08
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SeamlessRouteInput {

    private String uid;

    /**
     * 借款金额，一键贷参数
     */
    private Integer lendAmount;

    /**
     * 借款期数，一键贷参数
     */
    private Integer stage;

    /**
     * 借款渠道
     */
    private String lendSource;

    private BizTypeCode bizType;

    private Boolean ttNoCredit;

    private String cardBank;

    private boolean secRouter;

    /**
     * 是否为预借款
     */
    private Boolean preLoan;

    private Boolean firstLend;

    private Map<String, Object> routeFacts;

    /**
     * 用于缓存计算时设置true，其他请勿设置
     */
    private boolean forCache;

    /**
     * 大字段内容
     */
    private Map<String, Object> extField;

    /**
     * 前台传入的loanLifeToken， 透传给路由
     */
    private String bizSerial;

    /**
     * 透传给路由
     */
    private String product;
}
