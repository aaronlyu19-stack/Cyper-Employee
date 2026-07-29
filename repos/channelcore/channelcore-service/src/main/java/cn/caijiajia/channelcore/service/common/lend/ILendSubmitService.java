package cn.caijiajia.channelcore.service.common.lend;

import cn.caijiajia.channelcore.service.Lend;
import cn.caijiajia.channelcore.service.bo.lend.LendSubmitInBo;

public interface ILendSubmitService extends Lend {

    String lendSubmit(LendSubmitInBo lendSubmitReq);


}
