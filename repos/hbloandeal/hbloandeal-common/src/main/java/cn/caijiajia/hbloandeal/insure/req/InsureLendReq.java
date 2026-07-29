package cn.caijiajia.hbloandeal.insure.req;

import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsureLendReq {

    /** 选择的保险code集合 */
    private List<String> insureCodeList;

    /** 保险token */
    private String insureToken;

    /** 借款订单号 */
    private String orderNo;

    /** 交易记录ID */
    private String transLogId;

    /** 保险内容信息 */
    private List<InsureInfo> insureContentList;

    @Setter
    @Getter
    @NoArgsConstructor
    public static class InsureInfo {

        /** 保险金额 */
        private String amount;

        /** 保险名称 */
        private String insureName;
    }

}
