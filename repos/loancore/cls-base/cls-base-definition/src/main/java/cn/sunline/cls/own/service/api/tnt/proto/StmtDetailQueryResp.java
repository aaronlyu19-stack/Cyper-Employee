package cn.sunline.cls.own.service.api.tnt.proto;

import cn.sunline.cls.own.service.api.tnt.proto.stmt.StmtList;
import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 账单明细查询响应体
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/12/14
 */
@Getter
@Setter
@ApiModel(value = "账单明细查询响应体")
public class StmtDetailQueryResp extends RespInfo {

    private static final long serialVersionUID = 4565018699480550005L;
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
