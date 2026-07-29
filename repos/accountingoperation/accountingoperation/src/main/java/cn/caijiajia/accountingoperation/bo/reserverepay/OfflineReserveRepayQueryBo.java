package cn.caijiajia.accountingoperation.bo.reserverepay;


import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 预约线下还款查询对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Builder
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class OfflineReserveRepayQueryBo {

    /**
     * 预约起始日期
     */
    protected Date reserveStartDate;
    /**
     * 预约结束日期
     */
    protected Date reserveEndDate;
    /**
     * 预约状态
     */
    protected List<String> reserveStatus;
    /**
     * 分页条数
     */
    protected Integer pageSize;
    /**
     * 页码
     */
    protected Integer pageNo;
}
