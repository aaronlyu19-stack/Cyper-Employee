package cn.caijiajia.hbloandeal.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.req
 * @BelongsProject: hbloandeal
 * @Description：跳转外部绑卡请求req
 * @date 2/20/23 2:14 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OutSideBindCardPageReq {

    /**
     * 用户id
     */
    private String uid;

    /**
     * 资方id
     */
    private String assetId;

    /**
     * 资方bank
     */
    private String assetBank;

    /**
     * 借款生命周期流水号
     */
    private String loanLifeToken;

}
