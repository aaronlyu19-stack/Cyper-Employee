package cn.caijiajia.repayfront.domain.bo;

import lombok.*;

import java.util.Date;

/**
 * @description: 签约渠道信息
 * @author: wuqingwu
 * @create: 2024/10/09 16:06
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignContractInfo {


    private String cardNo;
    private String thirdPartyChannel;
    private Date signAt;
    private String contractNo;
}
