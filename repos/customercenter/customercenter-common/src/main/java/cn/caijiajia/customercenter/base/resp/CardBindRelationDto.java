package cn.caijiajia.customercenter.base.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 卡映射关系信息
 *
 * @author 黄昊
 * @date 2024/5/14 3:03 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardBindRelationDto {

    /**
     * 主键id
     */
    private Long id;
    /**
     * 银行卡id
     */
    private String cardId;
    /**
     * 绑定渠道
     */
    private String bindChannel;
    /**
     * 绑定资方
     */
    private String assetBank;
    /**
     * 绑定资方对应资金包
     */
    private String assetProductId;
    /**
     * 是否是默认卡
     */
    private Boolean defaultCard;
    /**
     * 是否有效
     */
    private Boolean valid;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改时间
     */
    private Date updatedAt;

}
