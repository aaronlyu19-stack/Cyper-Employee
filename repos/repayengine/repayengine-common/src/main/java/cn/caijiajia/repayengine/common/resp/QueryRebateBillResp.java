package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.resp.base.BasePagingResp;
import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/03/01 17:19
 */
@Getter
@Setter
@Builder
public class QueryRebateBillResp extends BasePagingResp{

    List<RebateBillVo> rebateBillVoList;
}
