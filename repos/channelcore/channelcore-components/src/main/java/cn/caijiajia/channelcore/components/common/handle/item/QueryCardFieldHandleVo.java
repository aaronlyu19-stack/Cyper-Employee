package cn.caijiajia.channelcore.components.common.handle.item;

import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 银行卡列表查询字段映射
 *
 * @author wangtaotao
 */
@Getter
@Setter
public class QueryCardFieldHandleVo {

    /**
     * 绑定银行卡列表
     */
    private List<QueryCardResponse.CardResponse> bankCardList;

    private String idNo;

    private String bankCode;
}
