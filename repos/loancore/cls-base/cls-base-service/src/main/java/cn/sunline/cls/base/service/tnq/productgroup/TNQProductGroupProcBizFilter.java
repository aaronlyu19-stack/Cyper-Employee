package cn.sunline.cls.base.service.tnq.productgroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.service.api.comm.param.proto.ProductInfo;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductGroupReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductGroupResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 产品组查询接口
 * Part2 组装返回报文
 * @author chenpengyu 13526652680
 * 2017年4月18日 下午7:32:22
 */
public class TNQProductGroupProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNQProductGroupReq, TNQProductGroupResp>> {
	
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNQProductGroupReq, TNQProductGroupResp> context) {
		ProductGroup productGroup = context.getLoanInfo().getProductGroup();
		
		TNQProductGroupResp resp = context.getRespInfo();
		resp.setProductGroupCd(productGroup.productGroupCd);
		resp.setProductGroupName(productGroup.productGroupName);
		resp.setDescription(productGroup.description);
		
		Map<String, String> productMap = productGroup.productMap;
		if(productMap != null) {
			List<ProductInfo> infoList = new ArrayList<ProductInfo>();
			
			for (Map.Entry<String, String> entry : productMap.entrySet()) {
				ProductInfo info = new ProductInfo();
				
				Product pd = null;
				try{
					pd = unifiedParameterFacility.retrieveParameterObject(entry.getKey(), Product.class);
				}catch(Exception e){
					throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc()+",找不到贷款产品");
				}
				if(null!=pd) {
					if(pd.productStatus == Indicator.N) continue;//产品状态为不可用，不放入返回报文
					info.setProductCd(pd.productCd);
					info.setProductName(pd.productName);
					info.setDescription(pd.description);
					infoList.add(info);
				}
				
				
			}
			
			resp.setProductList(infoList);
		}
		
		context.setRespInfo(resp);
		
		return ExecuteStatus.CONTINUE;
	}

}
