package cn.caijiajia.repayfront.service;

import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckWrapper;
import cn.caijiajia.repayfront.domain.dto.RepayToolCheckInput;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/25
 */
public interface IRepayToolService {

    /**
     * 还款工具检查
     */
    List<RepayToolCheckWrapper> repayToolCheck(RepayToolCheckInput input);
}
