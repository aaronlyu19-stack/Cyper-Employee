package cn.caijiajia.lendengine.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @description 放款时效监控消息
 * @create 2018-11-23 下午4:34
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendIntervalMsg {

    public String uid;

    /**
     * 订单号
     * */
    public String orderNo;

    /**
     * 放款方
     * */
    public String assetBank;

    /**
     * 放款方产品
     * */
    public String assetProductId;

    /**
     * 借款金额
     * */
    public Integer lendAmount;

    /**
     * 分期
     * */
    public Integer stage;

    /**
     * 时效（单位ms）
     * */
    public long interval;

    /**
     * 借款来源（取值参⻅见:LendSourceCode）
     * */
    public String lendSource;

    /**
     * 业务类型 （取值参⻅见BizTypeCode）
     * */
    public String bizType;

    /**
     * 借款结果 （成功/失败/⻛风控拒绝）
     * */
    public String lendResult;

    /**
     * 借款结果说明 （失败/⻛风控拒绝原因）
     * */
    public String lendResultDesc;

    /**
     * 监控纬度
     *  byOrder 订单
     *  byAssetBank 资方
     **/
    public String type;
}
