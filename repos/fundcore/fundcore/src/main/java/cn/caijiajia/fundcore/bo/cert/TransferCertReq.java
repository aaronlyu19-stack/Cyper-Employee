package cn.caijiajia.fundcore.bo.cert;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @desc ：自动拉取凭证
 * @auth ：majc
 * @date ：2024/12/17
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransferCertReq {


    /**
     * 资方
     */
    private String bank;

    /**
     * 业务日期
     */
    private String bizDate;

    /**
     * 凭证类型
     */
    private String certType;

    /**
     * 直接拉取，不需要幂等，默认 0 是直接拉取
     */
    private String directMatch;
}
