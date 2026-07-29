package cn.caijiajia.accountingoperation.service;

import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * date 2020/1/6
 * time 下午3:35
 *
 * @author lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GrayRouteOrderInfo {
    // 订单编号，实际没有使用，方便查问题
    private String orderNo;
    // 资方列表，bank
    private List<String> repaymentBankList;
    // 资方-资方id列表，bank-assetId  eg:ZYCFC-ZYCFC_DL
    private List<String> bankAssertIdList;
    // 起息日
    private Date firstInterestDate;
}
