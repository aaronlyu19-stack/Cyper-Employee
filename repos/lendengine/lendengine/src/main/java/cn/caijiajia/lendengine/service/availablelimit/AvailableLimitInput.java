package cn.caijiajia.lendengine.service.availablelimit;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2018/6/3 15:22
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailableLimitInput {

    private String uid;
    private String bizSerial;
    private BizTypeCode bizType;
    private String assetBank;
    private String assetProductId;
    private String accountType;

    //非轻资产需要设为false
    /**
     * true时表示为BT额度+TT额度（TT额度转化为BT额度）
     * false时表示仅为BT额度
     */
    @Deprecated
    private Boolean addUpLimit;

    /**
     * 借款渠道
     */
    private String lendSource;

    private Integer availableLimit;

}
