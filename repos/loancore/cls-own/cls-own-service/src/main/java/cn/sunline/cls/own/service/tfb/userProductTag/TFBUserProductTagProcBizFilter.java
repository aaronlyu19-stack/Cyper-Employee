package cn.sunline.cls.own.service.tfb.userProductTag;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.manager.UserProductTagManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsUserProductTag;
import cn.sunline.cls.own.service.api.tfb.proto.TFBUserProductTagReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBUserProductTagResp;
import cn.sunline.cls.own.service.api.tfb.proto.UserProductTag;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

public class TFBUserProductTagProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFBUserProductTagReq, TFBUserProductTagResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private UserProductTagManager tagService;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFBUserProductTagReq, TFBUserProductTagResp> context) {
		logger.debug("开始执行客户产品标签更新接口");
		
		TFBUserProductTagReq req = context.getReqInfo();
		
		List<UserProductTag> tagList = req.getUserProductTagList();
		if(tagList.size()==0) {
			throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "接口数据为空");
		}
		
		
		List<ClsUserProductTag> newtagList = new ArrayList<ClsUserProductTag>();
		for(int i=0;i<tagList.size();i++) {
			ClsUserProductTag tag  = tagService.findTag(tagList.get(i).getUid(), tagList.get(i).getProductGroupCd());
			if(tag==null) {
				tag = new  ClsUserProductTag();
				tag.setUid(tagList.get(i).getUid());
				tag.setProductGroupCd(tagList.get(i).getProductGroupCd());
				tag.setBusinessType(tagList.get(i).getBusinessType());
			}
			tag.setProductCd(tagList.get(i).getProductCd());
			newtagList.add(tag);
		}
		tagService.saveTags(newtagList);
		
		return ExecuteStatus.CONTINUE;
	}

}
