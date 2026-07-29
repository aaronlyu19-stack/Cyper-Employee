package cn.sunline.cls.param.surface;

import cn.sunline.cls.param.infrastructure.shared.model.PcmPrmNodeNotice;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
* 描述
* @ClassName RefreshSurface 
* @date 2019年9月9日 下午1:57:54 
* @author chify
*/
public interface RefreshSurface {

	/** 
	 * refreshParam: 刷新参数 <br/>  
	 * @author chify 
	 * @since JDK 1.8
	 */
	public void refreshParam(String[] artifactIds);

	/** 
	 * queryTmPrmNodeNoticelist: 查询数据列表 <br/>  
	 * @author chify 
	 * @since JDK 1.8
	 */
	FetchResponse<?> queryTmPrmNodeNoticelist(FetchRequest request);

	/** 
	 * addTmPrmNodeNotice: 新增 <br/>  
	 * @author chify
	 * @param tmPrmNodeNotice 
	 * @since JDK 1.8
	 */
	void addTmPrmNodeNotice(PcmPrmNodeNotice tmPrmNodeNotice);

	/** 
	 * findTmPrmNodeNoticeByartifactId: 按artifactId查找 <br/>  
	 * @author chify
	 * @param artifactId
	 * @return 
	 * @since JDK 1.8
	 */
	PcmPrmNodeNotice findTmPrmNodeNoticeByartifactId(String artifactId);

	/** 
	 * updTmPrmNodeNotice: 更新 <br/>  
	 * @author chify
	 * @param tmPrmNodeNotice 
	 * @since JDK 1.8
	 */
	void updTmPrmNodeNotice(PcmPrmNodeNotice tmPrmNodeNotice);

	/** 
	 * delTmPrmNodeNoticeByArtifactIds: 批量删除<br/>  
	 * @author chify
	 * @param artifactIds 
	 * @since JDK 1.8
	 */
	void delTmPrmNodeNoticeByArtifactIds(String[] artifactIds);
}
