package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.ImmutableMap;
import lombok.Data;

import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/5/19 14:11
 * @Description:
 */
@Data
public class LendGetUserLendDataReq extends LendBaseReq implements ILogExtend {
    /**
     * 是否首借
     */
    private Boolean firstLend;

    /**
     * 前端透传路由参数
     */
    private String lendExtChannelRoute;


    /**
     * 前台流程控制
     */
    private Boolean flowSwitch;

    /**
     * 借款请求的唯一流水号，对应前台loanLifeToken
     */
    private String bizSerial;

    @Override
    public Map<String, Object> logExtend() {
        return LendengineCommonUtils.assemblingLogExtend(this);
    }
}
