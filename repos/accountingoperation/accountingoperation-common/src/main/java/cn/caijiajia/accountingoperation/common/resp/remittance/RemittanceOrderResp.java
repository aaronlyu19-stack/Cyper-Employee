package cn.caijiajia.accountingoperation.common.resp.remittance;

import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderBo;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/8/20
 * time 下午2:27
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("退汇订单信息响应参数")
public class RemittanceOrderResp {

    List<RemittanceOrderBo> remittanceOrderBos;

    /**
     * 退汇处理方式
     */
    private String dealWithType;

    /**
     * 本金总金额
     */
    private Integer principalAmount;

    /**
     * 冲销总金额
     */
    private Integer reverseAmount;

    /*
     * 总共条数
     * */
    private Integer totalSize;
    /*
     * 异常条数
     * */
    private Integer totalErrorSize;

}
