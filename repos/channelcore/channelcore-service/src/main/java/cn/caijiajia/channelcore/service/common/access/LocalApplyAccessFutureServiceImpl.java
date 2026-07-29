package cn.caijiajia.channelcore.service.common.access;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.enums.AccessTargetBizFlowEnum;

@Service
public class LocalApplyAccessFutureServiceImpl extends AbsAccessFutureCall{

	@Autowired
	private UserApplyWrapMapper userApplyWrapMapper;
	
	@Override
	public String getTargeKey() {
		return AccessTargetBizFlowEnum.ACC_RULE_NOT_API_LOCAL_APPLY.getTargetKey();
	}

	@Override
	public Boolean when(Map<String, Object> fact) {
		return true;
	}

	@Override
	public String then(Map<String, Object> fact) {
		Object uidObj = fact.get(ACCESS_RUN_ARGUMENT_UID);
		if (null==uidObj) {
			logger.warn(">>>>警告.参数不合法 直接返回 false");
			return ACCESS_TARGE_DEFAULT ;
		} ;
		List<UserApply> userApply = userApplyWrapMapper
				.findByUid(uidObj.toString()) ;
		if (!userApply.isEmpty()) {
			logger.info("此用户已在channelcore系统进件过 uid:{}",uidObj);
		}
		return (userApply.isEmpty())?ACCESS_TARGE_TRUE:ACCESS_TARGE_FALSE;
	}

}
