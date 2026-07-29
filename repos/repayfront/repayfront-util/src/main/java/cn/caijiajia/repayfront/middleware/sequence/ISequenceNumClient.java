package cn.caijiajia.repayfront.middleware.sequence;

/**
 * 序列号服务
 *
 * @author liMingLiang
 * @date 2020/2/26
 */
public interface ISequenceNumClient {
    /**
     * 审核策略序号
     *
     * @return 组装好的序列号
     */
    String auditPolicy();

    String auditRecord();
}
