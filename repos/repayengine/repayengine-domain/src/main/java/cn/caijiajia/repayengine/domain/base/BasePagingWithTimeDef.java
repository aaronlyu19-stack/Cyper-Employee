package cn.caijiajia.repayengine.domain.base;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-04-14
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BasePagingWithTimeDef extends BasePagingDef {

    private Date timeStart;

    private Date timeEnd;

    private Order order;

    private String orderParam;

    public enum Order {
        /**
         * order
         */
        ASC,
        DESC
    }
}
