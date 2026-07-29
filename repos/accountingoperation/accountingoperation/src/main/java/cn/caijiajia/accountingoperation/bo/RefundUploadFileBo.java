package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpFirstReasonType;
import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpSecondReasonType;
import cn.caijiajia.accountingoperation.excel.ExClolumn;
import cn.caijiajia.accountingoperation.excel.ExData;
import cn.caijiajia.accountingoperation.excel.ExSheet;
import cn.caijiajia.accountingoperation.util.MathUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author : wangzhicheng
 * @create 2023/1/9 12:00 PM
 */
@Getter
@Setter
@ExSheet
public class RefundUploadFileBo implements ExData {

    @ExClolumn(index = 0)
    @ApiModelProperty("订单号")
    private String orderNo;

    @ExClolumn(index = 1)
    @ApiModelProperty("退款分类")
    private String refundFirstReason;

    @ExClolumn(index = 2)
    @ApiModelProperty("退款原因")
    private String refundSecondReason;

    @ExClolumn(index = 3)
    @ApiModelProperty("退款金额")
    private String refundAmount;

    private int rowIndex;
    private String errorMsg;

    public RefundChargeUpFirstReasonType convertRefundChargeUpFirstReasonType(){
        Optional<RefundChargeUpFirstReasonType> optional = Arrays.stream(RefundChargeUpFirstReasonType.values())
                .filter(it -> refundFirstReason.equals(it.getDesc())).findFirst();
        return optional.orElse(null);
    }

    public RefundChargeUpSecondReasonType convertRefundChargeUpSecondReasonType(){
        Optional<RefundChargeUpSecondReasonType> optional = Arrays.stream(RefundChargeUpSecondReasonType.values())
                .filter(it -> refundSecondReason.equals(it.getDesc())).findFirst();
        return optional.orElse(null);
    }

    public int convertRefundAmount(){
        return MathUtils.yuanStr2FenIntegerV2(refundAmount);
    }

    @Override
    public void setRowIndex(int index) {
        this.rowIndex = index;
    }

    @Override
    public void setErrorMsg(String msg) {
        this.errorMsg = msg;
    }
}
