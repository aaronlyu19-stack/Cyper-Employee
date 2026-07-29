package cn.caijiajia.channelcore.service.common.access;

import cn.caijiajia.channelcore.enums.AccessTargetBizFlowEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 用户管制码
 *
 * @author xiongyongquan
 */
@Service
public class UserControlCodeAccessFutureServiceImpl extends AbsAccessFutureCall{

	@Autowired
	private RiskAccountService riskAccountService;


	@Override
	public String getTargeKey() {
		return AccessTargetBizFlowEnum.ACC_RULE_NOT_USER_CONTROL_CODE.getTargetKey();
	}

	@Override
	public Boolean when(Map<String, Object> fact) {
		return true;
	}

	@Override
	public String then(Map<String, Object> fact) {
		String userControlCodeTag = ACCESS_TARGE_TRUE;
		Object uidObj = fact.get(ACCESS_RUN_ARGUMENT_UID);
		if (null==uidObj) {
			logger.warn(">>>>警告.参数不合法 直接返回 false");
			return ACCESS_TARGE_DEFAULT ;
		}
		String channel= HttpReqContextLocal.getChannel(),uid=uidObj.toString();
		try {
			logger.info("准入判断 该用户是否有管制码,uid={},channel={}", uid, channel);
			List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(uid);
			logger.info("准入判断 blockCodeBOList={}", blockCodeBOList == null ? "" : JSON.toJSONString(blockCodeBOList));
			if (CollectionUtils.isNotEmpty(blockCodeBOList)) {
				// 判断是否有管制码（如果中台验证不通过会抛出CjjClientException）
				logger.info("此用户被管制! uid:{}", uid);
				userControlCodeTag = ACCESS_TARGE_FALSE;
			}
		}catch (Exception e){
			logger.warn("调用管制码结果异常! uid:{}", uidObj, e);
			userControlCodeTag=ACCESS_TARGE_DEFAULT;
		}
		return userControlCodeTag;
	}

}
