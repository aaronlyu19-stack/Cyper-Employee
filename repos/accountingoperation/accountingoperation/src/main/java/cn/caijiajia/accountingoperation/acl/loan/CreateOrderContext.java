package cn.caijiajia.accountingoperation.acl.loan;

import cn.caijiajia.loan.common.req.order.OrderInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author wuyichao
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderContext {

    @NotNull
    private StageOrder stageOrder;

    @NotEmpty
    private String creationSerial;

    @NotEmpty
    private String bank;

    @NotEmpty
    private String assetId;

    private Date firstInterestDate;

    private String cardId;

    /**
     * 分期明细，目前只用于资方=haier
     */
    private OrderInfo orderInfo;

    private Integer rebuildOrderId;
}
