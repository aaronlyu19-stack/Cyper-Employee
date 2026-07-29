package cn.caijiajia.hbloandeal.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 协议签约 重签约req
 *
 * @author hh～～
 * @date 2022/6/30 1:56 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResignEntryHandleReq {
    /**
     * 用户id
     */
    private String uid;
    /**
     * 当前场景code
     */
    private String scene;

    /**
     * 放款资方银行 bank 借款时候才有，商务策略需要
     */
    private String assetBank;
    /**
     * 放款资方id 借款时候才有，商务策略需要
     */
    private String assetId;
    /**
     * 放款卡号 借款时候才有，商务策略需要
     */
    private String cardNo;
    /**
     * 当前卡所属银行 借款时候才有，商务策略需要
     */
    private String bankName;

    private String cardId;

    private String accountType;

}
