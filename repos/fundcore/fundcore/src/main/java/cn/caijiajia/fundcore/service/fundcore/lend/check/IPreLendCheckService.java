package cn.caijiajia.fundcore.service.fundcore.lend.check;

import cn.caijiajia.fundcore.bo.common.PreLendCheckBo;
import cn.caijiajia.fundcore.bo.common.PreLendCheckResult;

public interface IPreLendCheckService {
    PreLendCheckResult preLendCheckEnable(PreLendCheckBo preLendCheckBo);
}
