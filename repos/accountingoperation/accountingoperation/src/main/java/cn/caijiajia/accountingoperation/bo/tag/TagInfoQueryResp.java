package cn.caijiajia.accountingoperation.bo.tag;

import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/18 20:14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "查询标签信息结果")
public class TagInfoQueryResp {
    PagingResult<AssetLabelDTO> assetLabelList;
    private Long totalAmount;
    private Long totalBackTag;

}
