package cn.caijiajia.channelcore.integration.http.feign.etunnel;

import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 调用etunnel应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/9
 */
@Slf4j
@Component("apiEtunnelDelegator")
public class EtunnelDelegator {

    @Autowired
    private EtunnelFeignClient etunnelFeignClient;

    /**
     * 获取手机号解码数据
     * 本方法通过调用ETunnel服务的Feign客户端来获取解码后的数据列表
     * 主要用于处理访问风险节点的数据解码需求，提供对特定数据标识和类型的解码能力
     *
     * @param identifiers 数据标识符，用于指定需要解码的数据
     * @param idType      数据类型，定义了identifiers参数中数据的类型
     * @param r_e         风险评估结果，用于调整或决定解码过程的实施方式
     * @return 返回一个字符串映射列表，包含解码后的数据信息
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_ETUNNEL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public List<Map<String, String>> getMobileDecodeData(String identifiers, String idType, String r_e) {
        return etunnelFeignClient.getDecodeData(identifiers, idType, r_e);
    }
}
