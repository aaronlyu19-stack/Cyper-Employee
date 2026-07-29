package cn.caijiajia.paymentengine.domain.context;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.paymentengine.domain.bizflow.ProcessNode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/10/29 16:55
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Context {
    /**
     * 用户UID
     */
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 主唯一流水号，需保证唯一
     */
    private String bizSerial;
    /**
     * 当前正在处理的节点信息
     */
    private ProcessNode node;

    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String loanLifeToken;
}
