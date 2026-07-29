package cn.caijiajia.channelcore.integration.http.feign.realrisk;

import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.realrisk.common.resp.UserBlockResp;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 调用realrisk应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/9
 */
@Slf4j
@Component("apiRealRiskDelegator")
public class RealRiskDelegator {

    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    /**
     * 获取用户管制信息
     *
     * @param uid 用户id
     * @return 管制信息
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_BLOCK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public UserBlockResp getUserBlockCodes(String uid) {
        return blockCodeFeignClient.getUserBlockCodes(uid);
    }
}
