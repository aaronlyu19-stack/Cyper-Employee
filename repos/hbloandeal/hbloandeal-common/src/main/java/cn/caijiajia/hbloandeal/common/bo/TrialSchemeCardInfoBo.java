package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.lend.resp.CardInfoResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/9/22 3:20 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrialSchemeCardInfoBo {

    private List<CardInfoResp.CardInfo> lendCardList;

    private List<CardInfoResp.CardInfo> repayCardList;
}
