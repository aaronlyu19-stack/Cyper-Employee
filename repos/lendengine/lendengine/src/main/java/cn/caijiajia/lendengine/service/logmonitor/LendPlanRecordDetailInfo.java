package cn.caijiajia.lendengine.service.logmonitor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 借款方案详情记录
 *
 * @author gyk
 * @date 2022/12/1 4:23 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanRecordDetailInfo {

    //方案详情key
    private String lendplandetailkey;

    //还款方式
    private String repayway;

    //是否为推荐还款方式(1 是/0 不是)
    private String isrecommendrepayway;

    //还款方式推荐文案
    private String repaywayremark;

    //分期
    private String stage;

    //是否为推荐分期(1 是/0 不是)
    private String isrecommendstage;

    //分期推荐文案
    private String stageremark;

    //当前分期借款金额下限
    private String minlendamount;

    //当前分期借款金额上限
    private String maxlendamount;
}
