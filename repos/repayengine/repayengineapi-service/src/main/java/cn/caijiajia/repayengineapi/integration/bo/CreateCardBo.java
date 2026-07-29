package cn.caijiajia.repayengineapi.integration.bo;

import lombok.*;

/**
 * 创建卡
 * @description: 创建卡
 * @author: wuqingwu
 * @create: 2024/09/25 17:34
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCardBo {

    /**
     * 用户标识
     */
    private String uid;
    /**
     * 场景不能为空
     */
    private String scene;
    /**
     * 流水号
     */
    private String bizSerial;
    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 卡类型
     */
    private String cardType;
    /**
     * 证件号
     */
    private String certificateNo;
    /**
     * 证件类型
     */
    private Integer certificateType;
    /**
     * 用户姓名
     */
    private String name;
    /**
     * 卡绑定手机号
     */
    private String mobile;
    /**
     * 信用卡额度
     */
    private Integer creditLimit;
    /**
     *绑定渠道
     */
    private String bindChannel;
    /**
     * 信用卡还款日期
     */
    private String repaymentDay;

}
