package cn.caijiajia.channelcore.service.common.account;

import java.util.List;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
/**
 * <strong>账户明细策略器</strong>
 * @author shaowei.duan
 */
public interface IAccountDetailStrategy {

	String getStrategyKey () ;
	
	List<? extends AbstractSerializable> strategyExe(String uid , String channel , List<String> leafNodeChannel) ;
}
