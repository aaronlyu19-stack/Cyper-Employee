package cn.caijiajia.hbloandeal.bo.largeloan;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.*;

/**
 * @author liMingLiang
 * @date 2018/7/24
 * @description
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LargeLoanChannelInfo {
    /**
     * 资金方
     */
    String bank;
    /**
     * assetId
     */
    String assetId;
    /**
     * 审核状态
     */
    private String creditStatus;
    /**
     * TT账户类型，当前只可枚举TT和TT_CASH
     */
    private BusinessTypeEnum accountType;
    /**
     * 业务类型
     */
    private BizTypeCode bizType;
    /**
     * 可用额度，大额贷产品的准确额度信息
     */
    private Integer availableLimit;
    /**
     * 授信额度
     */
    private Integer creditLimit;

    /**
     * 大额贷首页卡片类型
     */
    private String cardType;
}
