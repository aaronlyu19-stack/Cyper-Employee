package cn.caijiajia.lendengine.service.querycard;

import cn.caijiajia.lendengine.bo.CardDom;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardQueryOutput {

    /**
     * 借记卡列表
     */
    private List<CardDom> debitCards;

    /**
     * 贷记卡列表
     */
    private List<CardDom> creditCards;

}
