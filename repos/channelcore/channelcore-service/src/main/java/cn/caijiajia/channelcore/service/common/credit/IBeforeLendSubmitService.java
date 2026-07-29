package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.channelcore.service.Lend;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;

public interface IBeforeLendSubmitService extends Lend {

    String getCreditChannel();

    /**
     * 贷中补件
     *
     * @param lendParams
     */
    Boolean beforeLendSubmit(LendParams lendParams);


}
