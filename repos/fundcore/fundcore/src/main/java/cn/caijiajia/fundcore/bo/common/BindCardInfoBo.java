package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.card.common.constant.CardType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 绑卡日志需求参数类
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 10:06
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class BindCardInfoBo {

    /**
     * 申请流水号
     */
    private String transSerialNo;

    /**
     * 鉴权流水号
     */
    private String bizCode;

    /**
     * 绑卡银行
     */
    private String bank;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 卡类型
     */
    private CardType cardType;

    /**
     * 开户行
     */
    private String openBank;

    /**
     * 手机号
     */
    private String mobileNo;

    /**
     * 状态
     */
    private String status;

    /**
     * 原始状态
     */
    private String originStatus;

}
