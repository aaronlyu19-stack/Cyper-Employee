package cn.caijiajia.customercenter.base.msg;

import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 绑卡/预绑卡 成功发消息消息体
 *
 * @author 黄昊
 * @date 2024/5/2 2:03 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BindAndPreBindCardMsg {

    /**
     * 卡类型
     */
    private CardTypeEnum cardType;
    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 信用卡限额
     */
    private Integer creditcardLimit;

    /**
     * 信用卡还款日
     */
    private String creditcardDueDate;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 证件类型
     */
    private Integer certificateType;

    /**
     * 证件号
     */
    private String certificateNo;

    /**
     * 数据来源
     */
    private String dataSource;
}
