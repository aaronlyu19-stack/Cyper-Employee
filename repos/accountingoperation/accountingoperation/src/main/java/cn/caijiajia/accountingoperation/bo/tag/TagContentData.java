package cn.caijiajia.accountingoperation.bo.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagSourceEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author yuyizhao
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TagContentData {
    /*** 受让金额 ***/
    private Integer buyBackAmount;
    /*** 对价比例 ***/
    private Integer considerationRatio;
    /*** 项目编号 ***/
    private String projectName;
    /*** 受让方 ***/
    private String soldTo;
    /*** 归属方 ***/
    private String ownedLabel;
    /*** 剩余未还本金 ***/
    private long leftPrincipal;
    /*** 剩余未还利息 ***/
    private long leftFee;
    /*** 剩余未还担保费 ***/
    private long leftWarrantyFee;
    /*** 剩余未还罚息 ***/
    private long leftInterest;
    /*** 剩余未还违约金 ***/
    private long leftLateFee;
    /*** 回购/受让金额 ***/
    private String transAmountObj;
    /*** 对价比例 ***/
    private String considerationRate;
    /**
     * 诉讼机构
     */
    private String litigationCompany;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 打标渠道
     */
    private TagSourceEnum tagSourceEnum;

}
