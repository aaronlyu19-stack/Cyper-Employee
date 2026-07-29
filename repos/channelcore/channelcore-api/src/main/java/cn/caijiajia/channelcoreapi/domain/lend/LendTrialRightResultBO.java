package cn.caijiajia.channelcoreapi.domain.lend;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;


/**
 * 借款试算结果业务对象
 *
 * @author liuchenglong
 * @date 2025-02-20 10:06
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendTrialRightResultBO extends LendTrialResultBO {

    /**
     * 权益内容
     */
    private RightsInfoBO rightsInfo;
}
