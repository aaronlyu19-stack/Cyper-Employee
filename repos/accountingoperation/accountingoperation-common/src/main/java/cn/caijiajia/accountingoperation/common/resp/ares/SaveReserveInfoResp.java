package cn.caijiajia.accountingoperation.common.resp.ares;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 保存预约信息响应
 *
 * @author: wuqingwu
 * @create: 2025/10/11 15:22
 */
@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class SaveReserveInfoResp extends BaseResp{

    @ApiModelProperty("预约号列表")
    private List<String> reserveNos;
}
