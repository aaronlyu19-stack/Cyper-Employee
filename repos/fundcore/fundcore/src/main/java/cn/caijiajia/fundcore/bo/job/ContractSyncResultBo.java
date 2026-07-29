package cn.caijiajia.fundcore.bo.job;

import lombok.Data;

/**
 * 协议号同步 Job 单次执行的累计统计。
 *
 * @author 黄昊
 * @date 2026/4/13
 */
@Data
public class ContractSyncResultBo {

    private int processed;
    private int success;
    private int fail;
    private long lastId;

    /** 根据同步结果累加成功/失败计数 */
    public void countResult(boolean ok) {
        if (ok) {
            success++;
        } else {
            fail++;
        }
    }
}
