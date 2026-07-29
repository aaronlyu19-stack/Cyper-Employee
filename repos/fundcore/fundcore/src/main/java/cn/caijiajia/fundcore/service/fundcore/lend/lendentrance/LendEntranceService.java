package cn.caijiajia.fundcore.service.fundcore.lend.lendentrance;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

/**
 * @author 胡彪
 * @date 2020-03-06
 */
public interface LendEntranceService {
    void handle(LendTransBo lendTransBo);
}
