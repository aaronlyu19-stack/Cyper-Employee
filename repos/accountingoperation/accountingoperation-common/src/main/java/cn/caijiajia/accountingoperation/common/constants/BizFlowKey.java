package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * bizflow流程bizkey
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/8
 */
@Getter
@AllArgsConstructor
public enum  BizFlowKey {

    /**
     * 预约线下还款主流程
     */
    OFFLINE_RESERVE_REPAY_PROCESS("offline_reserve_repay_process"),
    OFFLINE_RESERVE_REPAY_PROCESS_V15("PF-custaccountoffline_reserve_repay_process_migrate"),
    ;

    private String bizKey;
}
