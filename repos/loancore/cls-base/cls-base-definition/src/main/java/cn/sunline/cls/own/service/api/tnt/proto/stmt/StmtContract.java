package cn.sunline.cls.own.service.api.tnt.proto.stmt;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 账期账户
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/12/18
 */
@Getter
@Setter
@ApiModel(value = "账期账户")
public class StmtContract implements Serializable {

    private static final long serialVersionUID = 322300952141168385L;
    /**
     * 出账日
     */
    @ApiModelProperty(value = "出账日")
    @JsonProperty
    private Integer stmtDay;
    /**
     * 还款日
     */
    @ApiModelProperty(value = "还款日")
    @JsonProperty
    private Integer pmtDay;
    /**
     * 账期集合
     */
    @ApiModelProperty(value = "账期集合")
    @JsonProperty
    private List<StmtList> stmtList;
}
