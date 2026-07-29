package cn.caijiajia.paymentengine.service.bo;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import lombok.*;

/**
 * @description: 无码绑卡
 * @author: wuqingwu
 * @create: 2022/08/08 18:08
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BindCardWithoutCodeBo {

    /**
     * uid
     */
    private String uid;

    /**
     * 所属渠道
     */
    private Function cardChannel;

    /**
     * 手机号
     */
    private String bankMobile;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 身份证号
     */
    private String certificateNo;

    /**
     * 银行卡类型
     */
    private CardType cardType;

    //以下为信用卡新增
    /**
     * 还款日期
     */
    private String repayDay;

    /**
     * 信用卡额度
     */
    private Integer cardLimit;

    /**
     * 绑卡流水号，tcc时绑卡有值
     */
    private String transSerial;
}
