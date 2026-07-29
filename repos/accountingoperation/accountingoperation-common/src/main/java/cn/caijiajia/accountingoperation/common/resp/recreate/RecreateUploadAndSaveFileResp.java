package cn.caijiajia.accountingoperation.common.resp.recreate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @author yuyizhao
 */
@Setter
@Getter
public class RecreateUploadAndSaveFileResp {
    /*** 批次 ***/
    @ApiModelProperty("批次")
    private String batchNo;
    /*** 总笔数 ***/
    @ApiModelProperty("总笔数")
    private int totalCount = 0;
    /*** 总金额 ***/
    @ApiModelProperty("总金额")
    private int totalAmount = 0;
    /*** 失败的笔数 ***/
    @ApiModelProperty("失败的笔数")
    private int failCount = 0;
    /*** 成功笔数 ***/
    @ApiModelProperty("成功笔数")
    private int successCount = 0;
    /*** 失败的订单 ***/
    @ApiModelProperty("失败的订单")
    private List<RecreateUploadItemResp> failItems = Lists.newArrayList();
    /*** 成功的订单 ***/
    @ApiModelProperty("成功的订单")
    private List<RecreateUploadItemResp> successItems = Lists.newArrayList();

    public void addFail(RecreateUploadItemResp fail) {
        failItems.add(fail);
        failCount = failCount + 1;
        addCount(fail);
    }

    public void addSuccess(RecreateUploadItemResp success) {
        successItems.add(success);
        successCount = successCount + 1;
        addCount(success);

    }

    private void addCount(RecreateUploadItemResp itemResp) {
        totalCount = totalCount + 1;
        totalAmount = totalAmount + null2Zero(itemResp.getDockingTotalPrinciple());
    }

    private int null2Zero(Integer value) {
        return value == null ? 0 : value;
    }
}
