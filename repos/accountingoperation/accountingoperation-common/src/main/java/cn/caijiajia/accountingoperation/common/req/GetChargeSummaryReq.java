package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/11/20
 * Time:下午4:51
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetChargeSummaryReq {
    /*
     * 开始日期（转账、挂、销账都是用这个日期）
     * */
    private String dateStart;
    /*
     * 结束日期（转账、挂、销账都是用这个日期）
     * */
    private String dateEnd;
    /*
     * 挂账类型
     * */
    private String chargeUpType;
    /*
     * 还款渠道
     * */
    private String channel;
}
