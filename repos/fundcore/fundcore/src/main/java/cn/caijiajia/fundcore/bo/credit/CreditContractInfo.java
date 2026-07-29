package cn.caijiajia.fundcore.bo.credit;

import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 卡签约信息
 *
 * @Author wangjingyuan
 * @Date 2020/11/26 10:29 上午
 * @Version 1.0
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditContractInfo {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 协议号
     */
    private String contractNo;

    /**
     * 身份证号
     */
    private String idNo;

    /**
     * 手机号
     */
    private String phoneNo;

    /**
     * 签约时间
     */
    private Date signDate;

    /**
     * 卡信息
     */
    private CustomerCardInfoBo cardVo;


    /**
     * 商户号
      */
    private String merchId;

    /**
     * 扣款服务费
     */
    private int fee;
}
