package cn.caijiajia.accountingoperation.bo.recreate;

import cn.caijiajia.accountingoperation.excel.ExClolumn;
import cn.caijiajia.accountingoperation.excel.ExData;
import cn.caijiajia.accountingoperation.excel.ExSheet;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author yuyizhao
 */
@ExSheet(dataStart = 1)
@Setter
@Getter
@EqualsAndHashCode(of = {"dockingOrderNo", "dockingBank", "dockingAssetId"})
public class RecreateUploadBo implements ExData {
    /*** 行索引 ***/
    private int rowIndex;

    /*** 错误消息 ***/
    private String errorMsg;

    /*** 资方订单号 ***/
    @ExClolumn(index = 0)
    @NotBlank(message = "资方订单号不能为空")
    private String dockingOrderNo;

    /*** 资方 ***/
    @ExClolumn(index = 1)
    @NotBlank(message = "资方不能为空")
    private String dockingBank;

    /*** 资金包 ***/
    @ExClolumn(index = 2)
    @NotBlank(message = "资金包不能为空")
    private String dockingAssetId;

    /**
     * 是否走bpm工单
     */
    private Boolean noneBPMflag;

    /**
     * 订单真实放款时间
     */
    private Date lendDate;

    /*** 订单信息 ***/
    private RecreateUploadOrderBo uploadOrderBo;

    private String batchNo;
    private String updatedBy;
}
