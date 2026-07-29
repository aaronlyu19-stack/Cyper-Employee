package cn.caijiajia.payment.bo.paging;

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
    /**
     * 时间开始
     */
    private Date timeStart;
    /**
     * 时间结束
     */
    private Date timeEnd;
}
