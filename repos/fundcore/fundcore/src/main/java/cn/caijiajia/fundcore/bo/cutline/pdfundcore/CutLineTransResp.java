package cn.caijiajia.fundcore.bo.cutline.pdfundcore;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Created by huangshimin on 2023-05-18.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "结果返回")
public class CutLineTransResp {

    /**
     * 成功：SUCCESS
     * <p>
     * 失败：FAILED
     * <p>
     * 处理中：UNKNOWN
     * <p>
     * 未找到数据：NOT_FOUND
     */
    @ApiModelProperty("申请状态")
    private String status;

    @ApiModelProperty("描述")
    private String message;

    @ApiModelProperty("资方返回code")
    private String respCode;

    @ApiModelProperty("交易日期")
    private Date transDate;

    @ApiModelProperty("交易编号")
    private String transSerialNo;

    @ApiModelProperty("存储返回其他信息")
    private JSONObject respJson;
}
