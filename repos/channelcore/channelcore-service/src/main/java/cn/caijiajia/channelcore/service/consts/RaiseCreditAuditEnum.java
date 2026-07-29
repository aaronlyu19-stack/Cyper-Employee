package cn.caijiajia.channelcore.service.consts;

/**
 * Created by Harry on 2018/3/21.
 */
public enum RaiseCreditAuditEnum {
    // 自有审核通过，channel通过
	// 重资产、轻资产都通过
    AA,
    // 自有审核通过，channel拒绝
    // 重资产通过，轻资产拒绝
    AD, 
    // 自有审核拒绝，channel通过
    // 重资产拒绝，轻资产通过
    DA,
    // 自有审核拒绝，channel拒绝
    // 重资产、轻资产都拒绝
    DD
}
