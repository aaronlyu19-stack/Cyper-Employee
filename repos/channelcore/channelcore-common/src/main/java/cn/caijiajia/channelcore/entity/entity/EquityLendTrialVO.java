package cn.caijiajia.channelcore.entity.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 渠道权益试算结果
 */
@Getter
@Setter
@Accessors(chain = true)
public class EquityLendTrialVO {


    /**
     * 借款试算结果
     */
    private LendTrialVO lendTrialInfo;

    /**
     * 权益内容
     */
    private EquityInfoVO equityInfo;


    /**
     * 借款token
     */
    private String lendToken;
}
