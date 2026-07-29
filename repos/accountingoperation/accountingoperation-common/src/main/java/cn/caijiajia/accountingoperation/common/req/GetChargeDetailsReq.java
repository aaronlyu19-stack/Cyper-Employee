package cn.caijiajia.accountingoperation.common.req;

import cn.caijiajia.accountingoperation.common.constants.SearchModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Date:2018/11/20
 * Time:下午4:35
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetChargeDetailsReq {
    /*
     * 转账开始日期
     * */
    private String transDateStart;
    /*
     * 转账结束日期
     * */
    private String transDateEnd;
    /*
     * 挂账开始日期
     * */
    private String chargeUpDateStart;
    /*
     * 挂账结束日期
     * */
    private String chargeUpDateEnd;
    /*
     * 销账开始日期
     * */
    private String chargeOffDateStart;
    /*
     * 销账结束日期
     * */
    private String chargeOffDateEnd;
    /*
     * 状态
     * */
    private String status;
    /*
     * 转账金额
     * */
    private Integer transAmountFrom;
    private Integer transAmountTo;
    /*
     * 摘要
     * */
    private String abstr;
    /*
     * 银行流水号
     * */
    private String bankSerial;
    /*
     * 付方名称
     * */
    private String paymentName;
    /*
     * 付方账号
     * */
    private String paymentAccount;
    /*
     * 还款渠道
     * */
    private List<String> channel;
    /*
     * 页大小
     * */
    private Integer pageSize;
    /*
     * 当前页数
     * */
    private Integer currentPage;

    /**
     * 备注
     */
    private String remark;

    private String uid;

    private Integer minOverAmount;

    private Integer maxOverAmount;

    private String matchRemark;

    /**
     * 管控状态
     * 是:flowStatus-FREEZE,
     * 否:flowStatus-UN_FREEZE or null
     */
    private String flowStatus;

    /**
     * 入账uid
     */
    private String repayUid;

    /**
     * 销账工单号
     */
    private String chargeOffWorkNo;

    @ApiModelProperty("是否检查操作人")
    @NotNull
    private SearchModel searchModel = SearchModel.FUZZY;
}
