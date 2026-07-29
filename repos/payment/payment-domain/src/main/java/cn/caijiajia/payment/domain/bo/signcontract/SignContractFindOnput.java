package cn.caijiajia.payment.domain.bo.signcontract;

import lombok.Getter;
import lombok.Setter;

/**
 * 同步签约状态
 *
 * @date 2021-09-29 15:24
 */
@Setter
@Getter
public class SignContractFindOnput {

    /**
     * 渠道方返回code
     */
    private String thirdPartyCode;

    /**
     * 渠道方返回描述
     */
    private String thirdPartyMessage;

    /**
     * 协议号，hb生成可为空
     */
    private String contractNo;

}
