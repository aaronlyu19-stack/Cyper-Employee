package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

/**
 * 一键绑卡埋点
 *
 * @author sjh
 * @date 2022/1/26 3:19 PM
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuickBindCardBehaviorBo {
    /**
     * 卡号
     **/
    private String cardNo;
    /**
     * 卡类型
     **/
    private String cardType;
    /**
     * 姓名
     **/
    private String userName;
    /**
     * 身份证
     **/
    private String certificateNo;
    /**
     * 手机号
     **/
    private String mobile;
    /**
     * 协议号
     **/
    private String contractNo;
    /**
     * 页面回调
     **/
    private String pageUrl;
    /**
     * 银行地址
     **/
    private String bankUrl;
    /**
     * 银行信息
     **/
    private String bankMsg;
    /**
     * 外部流水号
     **/
    private String outOrderNo;
    /**
     * 交易流水号
     **/
    private String transSerialNo;
}
