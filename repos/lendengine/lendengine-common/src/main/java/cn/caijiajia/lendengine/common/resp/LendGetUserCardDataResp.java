package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.UserCardBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/6/8 14:28
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendGetUserCardDataResp extends LendengineBaseResp {

    /**
     * 信用卡列表
     */
    private List<UserCardBo> creditCardList;
    /**
     * 借记卡列表
     */
    private List<UserCardBo> debitCardList;
}
