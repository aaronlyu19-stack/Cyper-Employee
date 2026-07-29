
package cn.caijiajia.channelcoreapi.domain.equity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 已使用权益内容详情
 *
 * @author XIAYU
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EquityItemUsedInfoBo {

    /**
     * 权益项编号
     */
    private String equityItemCode;

    /**
     * 权益项名称
     */
    private String equityItemName;

    /**
     * 使用时间
     */
    private Date usedTime;

    /**
     * 使用金额
     */
    private Long payAmount;


}
