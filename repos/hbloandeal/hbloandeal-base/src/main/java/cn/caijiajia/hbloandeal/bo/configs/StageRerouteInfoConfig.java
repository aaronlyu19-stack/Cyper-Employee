package cn.caijiajia.hbloandeal.bo.configs;

import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;

/**
 * @ClassName StageRerouteInfoConfig
 * @Description 期数二次路由的结果信息
 * @Author wangzhenbin
 * @Date 2019/4/3 1:39 PM
 * @Version 1.0
 **/
@Setter
@Getter
@ApiModel("期数二次路由的结果信息")
public class StageRerouteInfoConfig {

    private String optional = "机会有限，试一试";

    private String noSupport = "暂不支持";
}
