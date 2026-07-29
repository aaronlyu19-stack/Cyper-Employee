package cn.caijiajia.payment.service.repository.paychannelreconciliation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2019-08-13 16:34
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DataLoadBo {
    private List<PayChannelReconciliation> payChannelReconciliationList;
    private Date dealTime;
    private Date dateInsertTime;
    private Long lastId;
}
