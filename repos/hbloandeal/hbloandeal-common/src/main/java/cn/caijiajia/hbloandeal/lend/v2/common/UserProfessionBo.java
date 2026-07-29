package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.hbloandeal.common.bo.UserProfessionVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * UserProfessionBo - 上海银行职业选择
 *
 * @author: huang_jiangling
 * @date: 2019/12/7
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfessionBo {

    @ApiModelProperty("上海银行职业列表")
    private List<UserProfessionVo> userProfessionList;

    @ApiModelProperty("公告")
    private String userProfessionNotice;

    @ApiModelProperty("标题")
    private String userProfessionKey;
}
