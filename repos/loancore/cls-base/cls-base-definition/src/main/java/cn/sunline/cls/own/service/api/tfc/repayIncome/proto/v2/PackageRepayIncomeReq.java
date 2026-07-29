package cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2;

import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 打包还款入账请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
@ApiModel(value = "打包还款入账请求")
public class PackageRepayIncomeReq extends LockReqInfo {

    private static final long serialVersionUID = -486864689192538837L;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @NotBlank(message = "用户id不能为空")
    @JsonProperty
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 还款流水号
     */
    @ApiModelProperty("还款流水号")
    @NotBlank(message = "还款流水号不能为空")
    @JsonProperty
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String origExtBizOrderId;
    /**
     * 还款日期
     */
    @ApiModelProperty("还款日期")
    @NotNull(message = "还款日期不能为空")
    @JsonProperty
    private Date repayDate;
    /**
     * 订单还款相关配置
     */
    @ApiModelProperty("订单还款相关配置")
    @JsonProperty
    private Map<String, OrderConfigsBo> orderConfigsBoMap;
    /**
     * 还款入账请求
     */
    @ApiModelProperty("还款日期")
    @NotNull(message = "还款日期不能为空")
    @JsonProperty
    @Valid
    private List<PackageRepayIncome> repayIncomes;
    /**
     * 还款扩展信息
     */
    @ApiModelProperty("还款扩展信息")
    @JsonProperty
    private Map<String, String> repayExtraInfo;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getOrigExtBizOrderId() {
        return origExtBizOrderId;
    }

    public void setOrigExtBizOrderId(String origExtBizOrderId) {
        this.origExtBizOrderId = origExtBizOrderId;
    }

    public Date getRepayDate() {
        return repayDate;
    }

    public void setRepayDate(Date repayDate) {
        this.repayDate = repayDate;
    }

    public List<PackageRepayIncome> getRepayIncomes() {
        return repayIncomes;
    }

    public void setRepayIncomes(List<PackageRepayIncome> repayIncomes) {
        this.repayIncomes = repayIncomes;
    }

    public Map<String, OrderConfigsBo> getOrderConfigsBoMap() {
        return orderConfigsBoMap;
    }

    public void setOrderConfigsBoMap(Map<String, OrderConfigsBo> orderConfigsBoMap) {
        this.orderConfigsBoMap = orderConfigsBoMap;
    }

    public Map<String, String> getRepayExtraInfo() {
        return repayExtraInfo;
    }

    public void setRepayExtraInfo(Map<String, String> repayExtraInfo) {
        this.repayExtraInfo = repayExtraInfo;
    }
}
