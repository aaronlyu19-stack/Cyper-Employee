package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.ImmutableMap;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/6/8 14:11
 * @Description:
 */
@Data
public class LendGetUserCardDataReq extends LendBaseReq implements ILogExtend {
    /**
     * 放款方
     */
    private String assetBank;
    /**
     * 放款方产品
     */
    private String assetProductId;
    /**
     * 借款金额
     */
    @Deprecated
    private Integer lendAmount;
    /**
     * 分期
     */
    @Deprecated
    private Integer stage;

    /**
     * 借款账户类型(BT,TT_CREDITED,TT_NO_CREDIT)
     * 借款获取用户数据返回值中获取
     */
    @Deprecated
    private String lendAccountType;

    /**
     * 新流程标示
     */
    private String token;

    /**
     * 借款loanLifeToken
     */
    private String bizSerial;

    @Override
    public Map<String, Object> logExtend() {
        return LendengineCommonUtils.assemblingLogExtend(this);
    }


}
