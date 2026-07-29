package cn.sunline.cls.own.service.api.common;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 查询分页请求基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/12/14
 */
@Getter
@Setter
public class PageReqInfo extends ReqInfo {
    
    private static final long serialVersionUID = -9173157956493070359L;
    /**
     * 当前页
     */
    @JsonProperty
    @ApiModelProperty(value = "当前页")
    private Integer pageNo = 1;
    /**
     * 每页条数
     */
    @JsonProperty
    @ApiModelProperty(value = "每页条数")
    private Integer pageSize = 10;
}
