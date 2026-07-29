package cn.caijiajia.repayengine.service.route.grayroute;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 配合灰度路由使用
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
