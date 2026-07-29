package cn.sunline.cls.param.surface;

import cn.sunline.cls.param.def.BlockCode;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;


/**
 * 锁定码服务接口
 * @author yangwenl
 *
 */
public interface BlockCodeSurface {
	
	/**
	 * 根据锁定码查询
	 * @param
	 * @param
	 * @return
	 */
	FetchResponse<?> queryblockCodeList(FetchRequest request,BlockCode bBlockCode) throws Exception;

	/**
	 * 新增锁定码
	 * @param bBlockCode
	 * 
	 */
	void addBlockCode(BlockCode bBlockCode);
	

	/**
	 * <p>
	 *  提交修改参数
	 * </p>
	 * @param bBlockCode
	 * @throws Exception
	 */
	void updBlockCode(BlockCode bBlockCode) throws Exception;

	/**
	 *  删除参数
	 * @param blockCode
	 * @throws Exception
	 */
	void delBlockCode(String [] blockCode)throws Exception;

	/**
	 * 根据锁定码查询
	 * @param blockcode
	 * @param
	 * @return
	 */
	BlockCode findBlockCode(String blockcode);
	/**
	 * 复制参数
	 */
	void copyBlockCode(BlockCode blockCode);
}
