package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockLendOrderListReq {
    /**放款方*/
    private String assetBank;

    /**借款渠道来源*/
    private String lendSource;

    /**订单号*/
    private String orderNo;

    /**异常借款资料创建起始日期*/
    private String createBegin;

    /**异常借款资料创建起止日期*/
    private String CreateEnd;

    /**查询页码*/
    private int page;

    /**页码资料数*/
    private int pageSize;

    /**异常借款处理类型*/
    private String handleType;
}
