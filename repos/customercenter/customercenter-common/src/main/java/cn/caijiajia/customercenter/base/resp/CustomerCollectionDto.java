package cn.caijiajia.customercenter.base.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 号码服务查询返回dto
 *
 * @author 黄士民
 * @date 2024/6/18 13:58
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCollectionDto {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    private String uid;

    /**
     * 号码
     */
    @ApiModelProperty("号码")
    private String phone;

    /**
     * 号码类型
     */
    @ApiModelProperty("号码类型")
    private String phoneType;

    /**
     * 来源场景
     */
    @ApiModelProperty("来源场景")
    private String sourceScene;

    /**
     * 来源应用
     */
    @ApiModelProperty("来源应用")
    private String sourceSystem;

    /**
     * 关系
     */
    @ApiModelProperty("关系")
    private String useRelation;

    /**
     * 号码使用者姓名
     */
    @ApiModelProperty("号码使用者姓名")
    private String useName;

    /**
     * 扩展信息
     */
    @ApiModelProperty("扩展信息")
    private String extendInfo;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createdAt;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private String updatedAt;
}
