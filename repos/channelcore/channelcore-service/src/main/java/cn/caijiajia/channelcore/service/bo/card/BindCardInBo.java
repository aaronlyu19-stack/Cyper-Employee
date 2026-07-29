package cn.caijiajia.channelcore.service.bo.card;

import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BindCardInBo {

    private String serial;
    private String uid;
    private String cuid;
    private String cardNo;
    private String name;
    private String mobile;
    private String channel;
    private String cardType;
    /* 信用卡额度，单位为分，储蓄卡不需要传 */
    private Integer creditLimit;
    private String certificateNo;
    private String certificateType;

    private String bankCode;
    private String bankName;
    private String bankAddress;

    private String assetBank;
    private String scene;
    private List<String> repaymentList;

    //业务类型
    private String businessType;
    //轻资产资产包id
    private String assetId;
    //代扣协议号
    private String agreementNo;
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 第三方订单号
     */
    private String thirdOrderNo;
    /**
     * 第三方还款流水号
     */
    private String repaySerial;

    private String loanLifeToken;
}
