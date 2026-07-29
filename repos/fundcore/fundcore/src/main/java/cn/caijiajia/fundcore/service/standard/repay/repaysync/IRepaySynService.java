package cn.caijiajia.fundcore.service.standard.repay.repaysync;


import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

import java.util.Optional;

/**
 * 还款信息同步接口
 *
 * @author huchen
 * @date 2025/11/10
 */
public interface IRepaySynService {

    /**
     * 前置校验
     *
     * @param repayTransBo repayTransBo
     * @return {@link Optional }<{@link ProcessResult }>
     */
    Optional<ProcessResult> preCheck(RepayTransBo repayTransBo);

    /**
     * 获取bank
     *
     * @return {@link String }
     */
    String getBank();


}
