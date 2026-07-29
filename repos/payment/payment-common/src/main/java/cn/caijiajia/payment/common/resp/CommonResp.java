package cn.caijiajia.payment.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "响应结果")
public class CommonResp<T> {

    @ApiModelProperty(value = "响应码")
    private String code;

    @ApiModelProperty(value = "响应结果描述")
    private String msg;

    /**
     * 数据处理状态
     * [{
     * "code": "SUCCESS",
     * "message": "准备成功"
     * }, {
     * "code": "UNKNOWN",
     * "message": "准备中"
     * }, {
     * "code": "FAILED",
     * "message": "准备失败"
     * }]
     */
    @ApiModelProperty(value = "数据处理状态", required = true, example = "[{\"code\":\"SUCCESS\",\"message\":\"准备成功\"},{\"code\":\"UNKNOWN\",\"message\":\"准备中\"},{\"code\":\"FAILED\",\"message\":\"准备失败\"}]")
    private String dataReadyStatus;

    @ApiModelProperty(value = "分页信息")
    private PageInfoResp pageInfoResp;

    @ApiModelProperty(value = "业务数据")
    private List<T> dataList;


    /**
     * 简易的成功响应体
     *
     * @return 响应信息
     */
    public static CommonResp<String> simpleSuccess() {
        return new CommonResp<>("0", "success", null, null, null);
    }

}
