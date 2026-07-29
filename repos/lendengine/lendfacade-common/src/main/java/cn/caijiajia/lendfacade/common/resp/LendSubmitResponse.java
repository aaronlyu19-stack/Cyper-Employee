package cn.caijiajia.lendfacade.common.resp;

import cn.caijiajia.lendfacade.common.bo.ExecutionItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @Auther: houjun
 * @Date: 2018/6/8 14:51
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "借款提交响应")
public class LendSubmitResponse extends LendFacadeBaseResp {

    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;
    /**
     * 放款方产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetProductId;

    //补件项
    @ApiModelProperty(value = "补件项")
    private List<ExecutionItem> executionItemList;

    /**
     * 网络代理
     */
    @ApiModelProperty(value = "补件项")
    private NetworkProxy networkProxy;

    @Data
    @ApiModel(value = "网络代理")
    public static class NetworkProxy {

        /**
         * 是否需要网络代理
         */
        @ApiModelProperty(value = "是否需要网络代理")
        private Boolean enabled;

        /**
         * 网络代理编码
         */
        @ApiModelProperty(value = "网络代理编码")
        private String proxyCode;

        /**
         * 编码描述信息
         */
        @ApiModelProperty(value = "编码描述信息")
        private String codeDesc;

    }
}
