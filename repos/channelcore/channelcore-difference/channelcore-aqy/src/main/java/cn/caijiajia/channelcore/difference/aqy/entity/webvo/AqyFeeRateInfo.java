package cn.caijiajia.channelcore.difference.aqy.entity.webvo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * @description: 费率信息
 * @author: xiajiyun
 * @createDate: 2023-02-15 4:18 下午
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AqyFeeRateInfo implements Serializable {

    private static final long serialVersionUID = -7707733827615215595L;

    /**
     * 期数
     */
    private Integer stage;

    /**
     * 年化费率 0.2399/0.3599
     */
    private float annualFeeRate;
}
