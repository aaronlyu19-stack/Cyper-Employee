package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportDataSourceEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 查询银行流水请求
 */
@Data
@ApiModel(value = "查询银行流水请求")
public class QueryAccountTransInfoReq {

    /**
     * 页码
     */
    @ApiModelProperty(value = "页码")
    private int pageNo;

    /**
     * 每页条数
     */
    @ApiModelProperty(value = "每页条数")
    private int pageSize;

    /**
     * 银行编号
     */
    @ApiModelProperty(value = "银行编号")
    private List<String> bankCodeList;

    /**
     * 银行账号
     */
    @ApiModelProperty(value = "银行账号id")
    private String bankCardNo;

    /**
     * 交易开始时间
     */
    @ApiModelProperty(value = "交易开始时间")
    @NotNull(message = "交易开始时间不能为空")
    private Date startAt;

    /**
     * 交易结束时间
     */
    @ApiModelProperty(value = "交易结束时间")
    @NotNull(message = "交易结束时间不能为空")
    private Date endAt;

    /**
     * 交易明细导入数据源
     */
    @ApiModelProperty(value = "交易结束时间")
    private AccountTransInfoImportDataSourceEnum accountTransInfoImportDataSourceEnum = AccountTransInfoImportDataSourceEnum.OFF_LINE;

}
