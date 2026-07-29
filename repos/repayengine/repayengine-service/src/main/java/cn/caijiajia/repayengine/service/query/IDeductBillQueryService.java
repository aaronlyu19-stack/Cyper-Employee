package cn.caijiajia.repayengine.service.query;

import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

/**
 * REQ-34526 RE大表治理：扣款单归档查询 Service。
 *
 * <p>返回 {@link DeductBillVo}，已在归档内部完成：
 * <ol>
 *   <li>基表冷热分发查询（HOT_ONLY / COLD_ONLY / MERGED）</li>
 *   <li>TDeductBill → DeductBillVo 映射 + extInfo 字段解构</li>
 *   <li>RECORD_SUCCESS + 重资产 + repayDetailList 为空时，批量查 loancore 补充还款明细</li>
 *   <li>stageOrderNoList / stagePlanNoList 富化（按 repaymentBillNo 反查 RepaymentBill 聚合）</li>
 * </ol>
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
public interface IDeductBillQueryService {

    /**
     * 按查询条件分页查询扣款单。
     *
     * @param def 查询条件，包含 uid、时间范围、归档策略、分页参数等
     * @return 分页结果，含富化后的 {@link DeductBillVo} 列表及总条数
     */
    PagingResult<DeductBillVo> findByDef(QueryDeductBillDef def);

    /**
     * 按查询条件分页查询扣款单，使用指定归档配置路由冷热数据源。
     *
     * @param def 查询条件，包含 uid、时间范围、归档策略、分页参数等
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 分页结果，含富化后的 {@link DeductBillVo} 列表及总条数
     */
    PagingResult<DeductBillVo> findByDef(QueryDeductBillDef def, ArchiveQueryConfig archiveQueryConfig);
}
