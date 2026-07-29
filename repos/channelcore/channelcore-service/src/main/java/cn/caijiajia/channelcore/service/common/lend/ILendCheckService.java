package cn.caijiajia.channelcore.service.common.lend;

import cn.caijiajia.channelcore.service.Lend;
import cn.caijiajia.channelcore.service.bo.lend.LendCheckOutBo;

public interface ILendCheckService extends Lend {
    LendCheckOutBo lendCheckV2(String uid , String channel , String busType , String leafNodeChannel);
}
