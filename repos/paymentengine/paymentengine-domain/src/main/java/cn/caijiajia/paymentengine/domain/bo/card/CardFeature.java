package cn.caijiajia.paymentengine.domain.bo.card;

import lombok.*;

import java.util.Date;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/08 11:30
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardFeature {
    private Long id;
    private String uid;
    private String cardId;
    private String featureKey;
    private String featureValue;
    private Integer featureLevel;
    private Map<String,Object> extInfo;
    private Integer edition;
    private Date createdAt;
    private Date updatedAt;
}
