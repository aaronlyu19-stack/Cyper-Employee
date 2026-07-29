package cn.caijiajia.paymentengine.common.bo;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 卡绑定关系对象
 * @description: 卡绑定关系对象
 * @author: wuqingwu
 * @create: 2024/08/11 10:49
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardRelationBo {

    /**
     * 用户标识
     */
    private String uid;
    /**
     * 请求流水号
     */
    private String transSerial;
    /**
     * 场景
     */
    private SceneCodeEnum sceneCode;
    /**
     * 卡所属渠道
     */
    private Function systemNo;
    /**
     * 资方
     */
    private BankEnum assetBank;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 业务类型
     */
    private BusinessTypeEnum busiType;
    /**
     * 卡ID
     */
    private String cardId;
    /**
     * 是否设置为资方默认卡
     */
    private Boolean assetDefaultCard;

    /**
     * 是否设置为业务默认卡
     */
    private Boolean businessDefaultCard;
}
