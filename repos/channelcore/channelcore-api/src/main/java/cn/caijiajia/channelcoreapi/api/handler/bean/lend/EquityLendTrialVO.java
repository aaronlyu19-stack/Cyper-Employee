package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.LendTrialVO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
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
     * 权益token
     */
    private String lendToken;
}
