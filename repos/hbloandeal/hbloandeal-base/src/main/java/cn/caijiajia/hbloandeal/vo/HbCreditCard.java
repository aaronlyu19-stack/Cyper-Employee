package cn.caijiajia.hbloandeal.vo;

import lombok.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * 花呗信用卡信息类
 * 用于封装用户信用卡相关信息
 *
 * @author wangyang
 * @date 2017/12/26
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HbCreditCard {

    // 银行编码
    private String bankCode;

    // 银行Logo URL
    private String bankLogo;

    // 银行名称
    private String bankName;

    // 卡片ID
    private String cardId;

    // 渐变色结束颜色
    private String endColor;

    // 是否默认卡片 (1:是, 0:否)
    private Integer isDefault;

    // 还款日
    private String repaymentDay;

    // 卡号后四位
    private String shortCardNo;

    // 渐变色起始颜色
    private String startColor;

    // 卡片是否可用
    private boolean available;

    // 卡片状态信息
    private String msg;

    // 完整卡号（用于查询cardInfo表信息，不返回给客户端）
    private String cardNo;

    // 是否提醒还款
    private boolean remindRepay;

    // 身份证号码
    private String idNo;

    // 是否开启短信提醒
    private Boolean messageRemind;

    /**
     * 重写equals方法，通过银行名称和卡号后四位判断是否为同一张卡
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        HbCreditCard card = (HbCreditCard) o;

        return new EqualsBuilder()
                .append(bankName, card.bankName)
                .append(shortCardNo, card.shortCardNo)
                .isEquals();
    }

    /**
     * 重写hashCode方法，根据银行名称和卡号后四位生成哈希码
     */
    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(bankName)
                .append(shortCardNo)
                .toHashCode();
    }
}
