package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program: hbloandeal
 * @description: 我的待还页
 * @author: chenxinxin
 * @create: 2020-07-21 14:53
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "我的待还页请求")
public class MyPendingPageReq {

    @ApiModelProperty("我的账单-页面类型：SEVEN_DAY/THIRTY_DAY/TOTAL")
    private String repaymentType;

}

