package cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend;

import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialBgwResult {

    /**
     * 资方提供的应还分期明细
     */
    private List<StagePlanRepayComponent> stagePlanInfoList;

}
