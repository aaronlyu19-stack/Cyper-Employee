package cn.caijiajia.repayengine.domain.base;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import io.swagger.annotations.ApiModel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 还款申请记录查询领域定义，承载订单、还款类型、还款状态、还款方式和请求来源等筛选条件。
 *
 * @author liMingLiang
 * @date 2019-04-10
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ApiModel(description = "还款申请记录查询请求定义")
public class QueryRepayApplyDef extends BaseArchiveQueryDef {

    /**
     * 还款类型
     */
    @Deprecated
    private RepayType repayType;

    /**
     * 还款类型,如果传此参数，则repayType入参不在使用。无此参数repayType有效
     */
    private List<RepayCategory> repayCategoryList;

    /**
     * 还款状态
     */
    private RepayStatus repayStatus;

    /**
     * 订单号
     */
    private String stageOrderNo;
    /**
     * 订单号列表
     */
    private List<String> stageOrderNoList;

    private List<RepayWay> repayWayList;

    private List<RepayStatus> repayStatusList;

    private Long lastId;

    private List<String> unRequestSourceList;

    private List<String> requestSourceList;
}
