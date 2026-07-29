package cn.caijiajia.channelcore.entity.entity;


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
public class EquityItemInfoVO {

    /**
     * 权益项编码
     */
    private String equityItemCode;

    /**
     * 权益项名称
     */
    private String equityItemName;

    /**
     * 权益项价格
     */
    private Long equityItemPrice;

    /**
     * 权益项销售价格
     */
    private Long equityItemSalesPrice;

    /**
     * 权益项类型
     */
    private String equityItemType;

    /**
     * 权益项描述
     */
    private String equityItemDescription;

    /**
     * 权益项图标
     */
    private String equityItemLogoUrl;

}
