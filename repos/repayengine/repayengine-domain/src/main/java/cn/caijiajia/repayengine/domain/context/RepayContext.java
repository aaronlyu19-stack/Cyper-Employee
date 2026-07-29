package cn.caijiajia.repayengine.domain.context;

import cn.caijiajia.repayengine.domain.bizflow.ProcessNode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * @desc：TODO
 * @date：2019-08-02 14:12
 * @author：lujie
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RepayContext {
    /**
     * 用户UID
     */
    private String uid;

    /**
     * 主唯一流水号，需保证唯一
     */
    private String bizSerial;
    /**
     * 子唯一流水号（如有），需保证唯一
     */
    private String subBizSerial;
    /**
     * 当前正在处理的节点信息
     */
    private ProcessNode node;
    /**
     * 开发描述信息，会随时改变，不可用于代码逻辑
     */
    private String message;

    /**
     * 轻重资产还款异步主流程bizflow的bizKey，在子流程中唤醒父流程。
     * 打包还款入账子流程最后节点使用，唤醒异步主流程，降低主动还款时效。
     */
    private String parentBizKey;
}
