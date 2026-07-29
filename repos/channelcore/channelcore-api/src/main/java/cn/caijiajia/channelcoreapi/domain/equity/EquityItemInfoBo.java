package cn.caijiajia.channelcoreapi.domain.equity;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 权益内容详情
 *
 * @author XIAYU
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EquityItemInfoBo {

    /**
     *  权益内容编码
     */
    private String equityItemCode;

    /**
     *  权益内容名称
     */
    private String equityItemName;

    /**
     *  权益内容价格
     */
    private Long equityItemPrice;

    /**
     *  权益内容销售价格
     */
    private Long equityItemSalesPrice;

    /**
     *  权益内容类型
     */
    private String equityItemType;

    /**
     *  权益内容描述
     */
    private String equityItemDescription;

    /**
     *  权益内容logo
     */
    private String equityItemLogoUrl;

}
