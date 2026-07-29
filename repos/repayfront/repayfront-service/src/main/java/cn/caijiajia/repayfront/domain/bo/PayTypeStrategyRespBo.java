package cn.caijiajia.repayfront.domain.bo;

import lombok.*;

/**
 * @description: 支付方式展示策略出参对象
 * @author: wuqingwu
 * @create: 2023/06/07 14:44
 */

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayTypeStrategyRespBo {

    /**
     * 支付方式
     */
    private String payType;
    /**
     * logo地址
     */
    private String logoUrl;
    /**
     * 卡数量
     */
    private Integer cardNum;
    /**
     * 归组标识,xxx-推荐,xxx-其他
     */
    private String groupFlag;
    /**
     * 是否默认选中
     */
    private Boolean defaultChosen;
    /**
     * 协议编码
     */
    private String agreementCode;

    /**
     * 协议子编码
     */
    private String agreementSubCode;
    /**
     * 支付方式名称
     */
    private String payTypeName;
    /**
     * 是否支持展示
     */
    private Boolean supportShow;
    /**
     * 是否置灰展示
     */
    private Boolean grayShow;
    /**
     * 展示顺序号
     */
    private Integer payTypeSeqNo;
    /**
     * 是否折叠
     */
    private Boolean cover;
    /**
     * 推荐使用标识
     */
    private String recommended;
    /**
     * 支付方式下方提示文案
     */
    private String underTipsMsg;
    /**
     * 支付方式后方提示文案
     */
    private String afterTipsMsg;

    /**
     * 线下支付时对公账号主体
     */
    private String payee;
    /**
     * 线下支付时银行账户
     */
    private String bankNo;
    /**
     * 线下支付时银行支行
     */
    private String bankName;
}
