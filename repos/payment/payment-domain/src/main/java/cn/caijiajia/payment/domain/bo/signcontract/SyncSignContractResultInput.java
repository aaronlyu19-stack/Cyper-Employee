package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 同步签约状态
 *
 * @date 2021-09-29 15:24
 */
@Setter
@Getter
public class SyncSignContractResultInput {

    /**
     * 批次编号
     */
    private Long startId;

    /**
     * 待同步任务id
     */
    private List<Long> idList;

    /**
     * 交易渠道，不能为空
     */
    private ThirdPartyChannel thirdPartyChannel;

}
