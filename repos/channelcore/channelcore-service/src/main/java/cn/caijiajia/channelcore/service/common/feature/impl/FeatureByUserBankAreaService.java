package cn.caijiajia.channelcore.service.common.feature.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserBankAreaWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserBankArea;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.service.common.feature.IFeatureBySceneService;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
/**
 * <strong>用户所选择资金所在地列表</strong>
 * @author shaowei.duan
 *
 */
@Service
public class FeatureByUserBankAreaService implements IFeatureBySceneService {
	protected final Logger log = LoggerFactory.getLogger(getClass());
	@Autowired
	private UserBankAreaWrapMapper userBankAreaWrapMapper;
	@Autowired
	private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private Configs configs;
    
	@Override
	public String getScene() {
		return SceneCodeEnum.USER_BANK_AREA.name();
	}

	@Override
	public JSONObject getFeature(String uid, String channel, String key) {
		Set<String> areas = new HashSet<>();
		List<UserBankArea> bankAreaList = userBankAreaWrapMapper
				.findAllOrderIdByUid(uid);
		for(int i = 0 ; (bankAreaList != null && i < bankAreaList.size()); 
				areas.add(bankAreaList.get(i).getBankArea()) , i++);
		//////
		List<UserApply> uaList = userApplyWrapMapper.findByUid(uid);
		for (UserApply userApply : uaList) {
			List<String> defaultAreas = configs.getChannelDefaultAreasMap().get(userApply.getChannel());
			if (null == defaultAreas || defaultAreas.isEmpty()) continue ;
			areas.addAll(defaultAreas);
		}
		JSONArray jsonArray = new JSONArray();
		jsonArray.addAll(areas);
		JSONObject jsonObject=new JSONObject();
		jsonObject.put("queryLendLocation_api",jsonArray);
		return jsonObject;
	}

}
