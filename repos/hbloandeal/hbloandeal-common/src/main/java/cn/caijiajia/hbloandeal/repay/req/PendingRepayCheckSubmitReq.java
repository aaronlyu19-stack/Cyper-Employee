package cn.caijiajia.hbloandeal.repay.req;

import cn.caijiajia.hbloandeal.common.bo.repay.BillByOrderBo;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayInfoBo;
import cn.caijiajia.repayfront.common.req.RepayToolCheckV2Req;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.req
 * @date:2020/8/26
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "我的待还页-还款校验请求")
public class PendingRepayCheckSubmitReq {

    private String uid;

    @ApiModelProperty("账单制信息，总待还无分期号，其他场景需要传入分期号")
    private List<RepayInfoBo> repaymentList;

    @ApiModelProperty("我的账单-页面类型：SEVEN_DAY/THIRTY_DAY/TOTAL/FAST/REPAY_DETAIL")
    private String repaymentType;

    @ApiModelProperty("业产品类型")
    private String productType;

    @ApiModelProperty("还享花账期信息")
    private List<String> billCycleList;

    @ApiModelProperty("是否线下还款")
    private Boolean displayReserve;

    @ApiModelProperty("还款来源")
    private String repayEntrance;

    /**
     * {@link cn.caijiajia.hbloandeal.common.constant.RepaySceneEnum}
     */
    @ApiModelProperty("还款场景")
    private String repayScene;


    @ApiModelProperty("还款token")
    private String repayToken;

    @ApiModelProperty("还款金额：灵活还款之类订单需要根据用户的该金额进行实际的还款处理")
    private Integer repayAmount;

    @ApiModelProperty("手输标识：灵活还款之类订单金额是否用户手填")
    private Boolean manualAmountFlag;

    /**
     * 系统加工数据
     */
    @ApiModelProperty("系统加工提交还款支付工具策略使用")
    private List<RepayToolCheckV2Req.StageOrderInfo> stageOrderInfoList;

    @ApiModelProperty("还享花账期by订单号的信息")
    private List<BillByOrderBo> billByOrderBoList;

    @ApiModelProperty("指定要展示的还款支付方式")
    private List<String> supportPayTypeList;

    /**
     * 从/repaychecksubmit接口中返回
     */
    @ApiModelProperty("试算子类型")
    private String trialSubType;

    @ApiModelProperty("还款流程流水号，前段生成，一路透传，代表一次还款申请操作")
    private String repayFlowID;
}
