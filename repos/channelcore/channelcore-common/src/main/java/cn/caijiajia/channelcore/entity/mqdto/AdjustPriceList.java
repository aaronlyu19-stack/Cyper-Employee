package cn.caijiajia.channelcore.entity.mqdto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description AdjustPriceList
 * @date 2022/1/18 上午11:30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdjustPriceList {

    private String productCd;

    private String channel;

    private String userLevel;

    private Double marketing;

    private String adjustReason;

    private String msgType;

    //通过历史定价接口获取当前费率和历史费率
    //费率前值
    private Double preFeeValue;

    //费率后值
    private Double postFeeValue;

}
