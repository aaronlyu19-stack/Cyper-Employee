package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import cn.caijiajia.channelcore.difference.skzx.constants.credit.RelationShip;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * 360数科智信授信联系人信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxLinkmanInfo implements Serializable {

    private static final long serialVersionUID = -495278524008554306L;
    /**
     * 紧急联系人A关系
     * @see RelationShip
     */
    @NotBlank(message = "紧急联系人A关系不能为空")
    private String relationshipA;
    /**
     * 紧急联系人A姓名
     */
    @NotBlank(message = "紧急联系人A姓名不能为空")
    private String nameA;
    /**
     * 紧急联系人A号码
     */
    @NotBlank(message = "紧急联系人A号码不能为空")
    private String phoneA;
    /**
     * 紧急联系人B关系
     * @see RelationShip
     */
    @NotBlank(message = "紧急联系人B关系不能为空")
    private String relationshipB;
    /**
     * 紧急联系人B姓名
     */
    @NotBlank(message = "紧急联系人B姓名不能为空")
    private String nameB;
    /**
     * 紧急联系人B号码
     */
    @NotBlank(message = "紧急联系人B号码不能为空")
    private String phoneB;

}
