package cn.caijiajia.payment.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LiLinZhi
 * @date 2018-05-11 下午2:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignContractNoBo {

    private String uid;

    private String name;

    private String mobile;

    private String certificateType;

    private String certificateNo;

    private String cardType;

    private String cardNo;

    private String bankName;

    private String bizCode;

    private String contractNo;

    private String status;

    private String message;

    private String thirdPartyChannel;

    private Byte channelFlag;

    /*
     * 银行代码
     * */
    private String bankCode;

    /*
     * 协议生成时间
     * */
    private String createdTime;
}
