package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2025/5/29 17:27
 */
public class RepayIncomeLoanVo {
    /**
     * 业务流水号
     */
    private String bizSerial;


    /**
     * 还款入账明细
     */
    private List<RepayIncomeOrderVo> repayIncomeOrderList;




}
