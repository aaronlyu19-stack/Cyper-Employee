package cn.caijiajia.repayfront.domain.bo;

import cn.sunline.feignclient.model.tnq.LoanTermItemFeign;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/6/20 21:52
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanTermBo extends LoanTermItemFeign {

    //分期所属资方
    public String assetId;

    //分期所属资金包
    public String assetBank;

    //分期所属资金Key
    public String assetKey;

    //分期逾期天数（正数表示逾期）
    public Integer exceedDays;

    public String businessType;
    //转换后分期状态
    public String lendStatus;

    //分期还款状态
    public String payFlag;
    /**
     * 渠道
     */
    public String channel;
    /**
     * 渠道组
     */
    public String channelGroup;

}
