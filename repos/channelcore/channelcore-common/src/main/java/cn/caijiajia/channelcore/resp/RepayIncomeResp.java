package cn.caijiajia.channelcore.resp;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 根节点
 *
 * @author xiayu*/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayIncomeResp extends BaseResp{

    /**
     * 业务流水号
     */
    private String bizSerial;


    /**
     * 还款入账明细
     */
    private List<RepayIncomeOrderVo> repayIncomeOrderList;

}

