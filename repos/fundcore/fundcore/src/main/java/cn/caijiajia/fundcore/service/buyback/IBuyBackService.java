package cn.caijiajia.fundcore.service.buyback;

import cn.caijiajia.fundcore.bo.common.BuybackResult;
import cn.caijiajia.fundcore.bo.fundcorebo.BuybackBo;

public interface IBuyBackService {

    BuybackResult buybackApply(BuybackBo buybackBo);
}
