package cn.caijiajia.fundcore.bo.job;

import cn.caijiajia.fundcore.enums.ContractSyncModeEnum;
import lombok.Data;

import java.util.List;

/**
 * 协议号同步 Job 参数对象。
 *
 * @author 黄昊
 * @date 2026/4/13
 */
@Data
public class ContractSyncJobParamBo {

    /** 资金方编码，由 JobAspect 从 ThreadLocal 中获取 */
    private String bank;

    /** 执行模式：NORMAL-正常分页 / RETRY-补偿重试 / ORDER-指定订单 */
    private ContractSyncModeEnum mode;

    /** 单次 Job 最多处理的订单数，防止单次执行时间过长 */
    private int batchSize;

    /** 指定订单号列表，仅 ORDER 模式使用，分号分隔 */
    private List<String> orderNos;
}
